package aidailynews.backend.application.article;

import aidailynews.backend.domain.article.OfficialArticle;
import aidailynews.backend.infrastructure.collection.CollectedArticle;
import aidailynews.backend.infrastructure.collection.OfficialSourceCollector;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class OfficialArticleService {

    private static final int MAX_SUMMARY_LENGTH = 3900;
    private static final Pattern LEADING_META_PATTERN = Pattern.compile(
            "^(?:Announcements|Product|Policy|Science|Research|Economic Research|Interpretability|Alignment|Safety|Company)\\s+[A-Z][a-z]{2}\\s+\\d{1,2},\\s+\\d{4}\\s+"
    );
    private static final Pattern TRAILING_META_PATTERN = Pattern.compile(
            "\\s+(?:Research|Product|Safety|Company|Policy|Publication)\\s+[A-Z][a-z]{2}\\s+\\d{1,2},\\s+\\d{4}$"
    );
    private static final Pattern ENGLISH_DATE_PATTERN = Pattern.compile(
            "\\b(?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)\\s+\\d{1,2},\\s+\\d{4}\\b",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern KOREAN_DATE_PATTERN = Pattern.compile(
            "(\\d{4})년\\s*(\\d{1,2})월\\s*(\\d{1,2})일"
    );
    private static final DateTimeFormatter ENGLISH_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.ENGLISH);
    private final OfficialSourceCollector officialSourceCollector;
    private final Clock clock;

    public OfficialArticleService(OfficialSourceCollector officialSourceCollector, Clock clock) {
        this.officialSourceCollector = officialSourceCollector;
        this.clock = clock;
    }

    public List<OfficialArticle> fetchArticles() {
        Map<String, OfficialArticle> deduplicated = new LinkedHashMap<>();
        OffsetDateTime threshold = OffsetDateTime.now(clock).minusMonths(6);

        for (CollectedArticle article : officialSourceCollector.collect()) {
            if (article.url() == null || article.url().isBlank()) {
                continue;
            }

            OffsetDateTime publishedAt = resolvePublishedAt(article);
            if (publishedAt == null || publishedAt.isBefore(threshold)) {
                continue;
            }

            deduplicated.putIfAbsent(
                    article.url().trim(),
                    new OfficialArticle(
                            inferProvider(article),
                            inferContentType(article),
                            sanitizeSourceName(article.sourceName()),
                            sanitizeTitle(article.title()),
                            article.url().trim(),
                            sanitizeSummary(article.summary()),
                            publishedAt
                    )
            );
        }

        return deduplicated.values().stream()
                .sorted(Comparator
                        .comparing(OfficialArticle::publishedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(OfficialArticle::title))
                .toList();
    }

    private OffsetDateTime resolvePublishedAt(CollectedArticle article) {
        if (article.publishedAt() != null) {
            return article.publishedAt();
        }
        return inferPublishedAtFromTitle(article.title());
    }

    private OffsetDateTime inferPublishedAtFromTitle(String title) {
        if (title == null || title.isBlank()) {
            return null;
        }

        Matcher englishMatcher = ENGLISH_DATE_PATTERN.matcher(title);
        if (englishMatcher.find()) {
            try {
                LocalDate date = LocalDate.parse(englishMatcher.group(), ENGLISH_DATE_FORMATTER);
                return date.atStartOfDay().atOffset(ZoneOffset.UTC);
            } catch (DateTimeParseException ignored) {
            }
        }

        Matcher koreanMatcher = KOREAN_DATE_PATTERN.matcher(title);
        if (koreanMatcher.find()) {
            try {
                LocalDate date = LocalDate.of(
                        Integer.parseInt(koreanMatcher.group(1)),
                        Integer.parseInt(koreanMatcher.group(2)),
                        Integer.parseInt(koreanMatcher.group(3))
                );
                return date.atStartOfDay().atOffset(ZoneOffset.UTC);
            } catch (RuntimeException ignored) {
            }
        }

        return null;
    }

    private String sanitizeSourceName(String sourceName) {
        if (sourceName == null || sourceName.isBlank()) {
            return "Official article";
        }
        return sourceName.trim();
    }

    private String inferProvider(CollectedArticle article) {
        String sourceName = article.sourceName() == null ? "" : article.sourceName().toLowerCase(Locale.ROOT);
        String url = article.url() == null ? "" : article.url().toLowerCase(Locale.ROOT);

        if (sourceName.contains("anthropic") || url.contains("anthropic")) {
            return "Anthropic";
        }
        return "OpenAI";
    }

    private String inferContentType(CollectedArticle article) {
        String sourceName = article.sourceName() == null ? "" : article.sourceName().toLowerCase(Locale.ROOT);
        String url = article.url() == null ? "" : article.url().toLowerCase(Locale.ROOT);

        if (sourceName.contains("research") || url.contains("/research/")) {
            return "Research";
        }
        if (sourceName.contains("news") || url.contains("/news/") || url.contains("/index/")) {
            return "News";
        }
        return "News";
    }

    private String sanitizeTitle(String title) {
        if (title == null || title.isBlank()) {
            return "Untitled";
        }

        String normalized = title.trim().replaceAll("\\s+", " ");
        normalized = LEADING_META_PATTERN.matcher(normalized).replaceFirst("");
        normalized = TRAILING_META_PATTERN.matcher(normalized).replaceFirst("");

        return normalized.isBlank() ? "Untitled" : normalized;
    }

    private String sanitizeSummary(String summary) {
        if (summary == null || summary.isBlank()) {
            return "No summary available.";
        }

        String normalized = summary
                .replaceAll("<[^>]+>", " ")
                .replaceAll("\\s+", " ")
                .trim();

        if (normalized.length() <= MAX_SUMMARY_LENGTH) {
            return normalized;
        }

        return normalized.substring(0, MAX_SUMMARY_LENGTH);
    }
}
