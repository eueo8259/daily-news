package aidailynews.backend.rss;

import aidailynews.backend.config.RssProperties.FeedSource;
import java.net.URI;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OfficialHtmlCollector {

    private static final Logger log = LoggerFactory.getLogger(OfficialHtmlCollector.class);

    private static final Pattern ANCHOR_PATTERN = Pattern.compile(
            "(?is)<a\\b[^>]*href\\s*=\\s*[\"']([^\"'#]+)[\"'][^>]*>(.*?)</a>"
    );
    private static final Pattern DATETIME_PATTERN = Pattern.compile("(?is)datetime\\s*=\\s*[\"']([^\"']+)[\"']");
    private static final Pattern PUBLISHED_JSON_PATTERN = Pattern.compile("(?is)\"publishedAt\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern TIME_CONTENT_PATTERN = Pattern.compile("(?is)<time\\b[^>]*>(.*?)</time>");
    private static final Pattern TAG_PATTERN = Pattern.compile("(?is)<[^>]+>");
    private static final Pattern MONTH_PATTERN = Pattern.compile("(?i)\\b(?:jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec)\\b");
    private static final Pattern YEAR_PATTERN = Pattern.compile("\\b20\\d{2}\\b");
    private static final Set<String> GENERIC_TITLES = Set.of(
            "read more",
            "learn more",
            "openai",
            "anthropic",
            "news",
            "research",
            "overview",
            "pricing",
            "all"
    );

    private final RestClient restClient;

    public OfficialHtmlCollector(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<RssArticle> collect(FeedSource feedSource) {
        try {
            URI baseUri = URI.create(feedSource.url());
            if (!isSupportedOfficialSource(baseUri)) {
                log.debug("Skipping unsupported official HTML source: {}", feedSource.url());
                return List.of();
            }

            String html = restClient.get()
                    .uri(feedSource.url())
                    .retrieve()
                    .body(String.class);

            if (html == null || html.isBlank()) {
                return List.of();
            }

            if (isOpenAiBlogSource(baseUri)) {
                return collectArticles(feedSource, html, baseUri, resolveOpenAiSourceKind(feedSource));
            }
            if (isAnthropicBlogSource(baseUri)) {
                return collectArticles(feedSource, html, baseUri, resolveAnthropicSourceKind(feedSource));
            }

            log.debug("Skipping unsupported official HTML source: {}", feedSource.url());
            return List.of();
        } catch (Exception exception) {
            log.warn("Failed to collect official HTML source from {} ({})", feedSource.name(), feedSource.url(), exception);
            return List.of();
        }
    }

    private List<RssArticle> collectArticles(FeedSource feedSource, String html, URI baseUri, SourceKind sourceKind) {
        Matcher matcher = ANCHOR_PATTERN.matcher(html);
        Map<String, RssArticle> uniqueArticles = new LinkedHashMap<>();
        String sourceUrl = feedSource.url();

        while (matcher.find()) {
            String resolvedUrl = resolveUrl(baseUri, matcher.group(1));
            if (resolvedUrl == null || resolvedUrl.isBlank()) {
                continue;
            }
            if (sourceUrl != null && resolvedUrl.equals(sourceUrl)) {
                continue;
            }

            URI articleUri;
            try {
                articleUri = URI.create(resolvedUrl);
            } catch (IllegalArgumentException exception) {
                continue;
            }

            if (!isSupportedArticleUrl(articleUri, sourceKind)) {
                continue;
            }

            int from = Math.max(0, matcher.start() - 500);
            int to = Math.min(html.length(), matcher.end() + 500);
            String nearby = html.substring(from, to);
            if (!looksLikeArticleContext(nearby)) {
                continue;
            }

            String title = cleanText(matcher.group(2));
            if (!isMeaningfulTitle(title)) {
                continue;
            }

            OffsetDateTime publishedAt = extractPublishedAt(nearby);
            uniqueArticles.putIfAbsent(
                    resolvedUrl,
                    new RssArticle(feedSource.name(), title, resolvedUrl, null, publishedAt)
            );
        }

        return new ArrayList<>(uniqueArticles.values());
    }

    private String resolveUrl(URI baseUri, String rawHref) {
        if (rawHref == null || rawHref.isBlank()) {
            return null;
        }

        try {
            return baseUri.resolve(rawHref.trim()).toString();
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private boolean isSupportedArticleUrl(URI uri, SourceKind sourceKind) {
        String host = uri.getHost();
        String path = uri.getPath();
        if (host == null || path == null || path.isBlank()) {
            return false;
        }

        return switch (sourceKind) {
            case OPENAI_RESEARCH, OPENAI_NEWS -> host.endsWith("openai.com")
                    && isOpenAiArticlePath(path);
            case ANTHROPIC_RESEARCH -> host.endsWith("anthropic.com")
                    && isAnthropicResearchPath(path);
            case ANTHROPIC_NEWS -> host.endsWith("anthropic.com")
                    && isAnthropicNewsPath(path);
        };
    }

    private boolean isOpenAiArticlePath(String path) {
        if (path.endsWith(".png")) {
            return false;
        }

        return path.startsWith("/index/") && hasArticleSlug(path);
    }

    private boolean isAnthropicResearchPath(String path) {
        if (path.endsWith(".png")) {
            return false;
        }

        return path.startsWith("/research/")
                && !path.startsWith("/research/team/")
                && hasArticleSlug(path);
    }

    private boolean isAnthropicNewsPath(String path) {
        if (path.endsWith(".png")) {
            return false;
        }

        return path.startsWith("/news/") && hasArticleSlug(path);
    }

    private boolean hasArticleSlug(String path) {
        String normalized = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        int lastSlash = normalized.lastIndexOf('/');
        if (lastSlash < 0 || lastSlash == normalized.length() - 1) {
            return false;
        }

        String lastSegment = normalized.substring(lastSlash + 1);
        return lastSegment.length() >= 6 && lastSegment.contains("-");
    }

    private OffsetDateTime extractPublishedAt(String nearby) {
        OffsetDateTime publishedAt = findFirstDate(nearby, DATETIME_PATTERN);
        if (publishedAt != null) {
            return publishedAt;
        }

        publishedAt = findFirstDate(nearby, PUBLISHED_JSON_PATTERN);
        if (publishedAt != null) {
            return publishedAt;
        }

        return findTimeContentDate(nearby);
    }

    private OffsetDateTime findFirstDate(String text, Pattern pattern) {
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            OffsetDateTime parsed = parseDate(matcher.group(1));
            if (parsed != null) {
                return parsed;
            }
        }
        return null;
    }

    private OffsetDateTime findTimeContentDate(String text) {
        Matcher matcher = TIME_CONTENT_PATTERN.matcher(text);
        while (matcher.find()) {
            OffsetDateTime parsed = parseDate(cleanText(matcher.group(1)));
            if (parsed != null) {
                return parsed;
            }
        }
        return null;
    }

    private OffsetDateTime parseDate(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return null;
        }

        String normalized = rawValue.trim();

        try {
            return OffsetDateTime.parse(normalized);
        } catch (DateTimeParseException ignored) {
        }

        try {
            return LocalDate.parse(normalized).atStartOfDay().atOffset(ZoneOffset.UTC);
        } catch (DateTimeParseException ignored) {
        }

        try {
            return OffsetDateTime.parse(normalized, DateTimeFormatter.RFC_1123_DATE_TIME);
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    private String cleanText(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return "";
        }

        String withoutTags = TAG_PATTERN.matcher(rawText).replaceAll(" ");
        return withoutTags
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&nbsp;", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private boolean isMeaningfulTitle(String title) {
        if (title == null || title.isBlank()) {
            return false;
        }

        String normalized = title.toLowerCase(Locale.ROOT).trim();
        return normalized.length() >= 8 && !GENERIC_TITLES.contains(normalized);
    }

    private boolean looksLikeArticleContext(String nearby) {
        return DATETIME_PATTERN.matcher(nearby).find()
                || PUBLISHED_JSON_PATTERN.matcher(nearby).find()
                || (MONTH_PATTERN.matcher(nearby).find() && YEAR_PATTERN.matcher(nearby).find());
    }

    private boolean isSupportedOfficialSource(URI uri) {
        return isOpenAiBlogSource(uri) || isAnthropicBlogSource(uri);
    }

    private boolean isOpenAiBlogSource(URI uri) {
        return uri.getHost() != null
                && uri.getHost().endsWith("openai.com");
    }

    private boolean isAnthropicBlogSource(URI uri) {
        return uri.getHost() != null
                && uri.getHost().endsWith("anthropic.com");
    }

    private SourceKind resolveOpenAiSourceKind(FeedSource feedSource) {
        String sourceName = feedSource.name() == null ? "" : feedSource.name().toLowerCase(Locale.ROOT);
        if (sourceName.contains("research")) {
            return SourceKind.OPENAI_RESEARCH;
        }
        return SourceKind.OPENAI_NEWS;
    }

    private SourceKind resolveAnthropicSourceKind(FeedSource feedSource) {
        String sourceName = feedSource.name() == null ? "" : feedSource.name().toLowerCase(Locale.ROOT);
        if (sourceName.contains("research")) {
            return SourceKind.ANTHROPIC_RESEARCH;
        }
        return SourceKind.ANTHROPIC_NEWS;
    }

    private enum SourceKind {
        OPENAI_RESEARCH,
        OPENAI_NEWS,
        ANTHROPIC_RESEARCH,
        ANTHROPIC_NEWS
    }
}
