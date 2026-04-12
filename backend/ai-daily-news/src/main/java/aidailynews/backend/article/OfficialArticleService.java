package aidailynews.backend.article;

import aidailynews.backend.rss.RssArticle;
import aidailynews.backend.rss.RssCollector;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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

    private final RssCollector rssCollector;

    public OfficialArticleService(RssCollector rssCollector) {
        this.rssCollector = rssCollector;
    }

    public List<OfficialArticle> fetchArticles() {
        Map<String, OfficialArticle> deduplicated = new LinkedHashMap<>();

        for (RssArticle article : rssCollector.collect()) {
            if (article.url() == null || article.url().isBlank()) {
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
                            article.publishedAt()
                    )
            );
        }

        return deduplicated.values().stream()
                .sorted(Comparator
                        .comparing(OfficialArticle::publishedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(OfficialArticle::title))
                .toList();
    }

    private String sanitizeSourceName(String sourceName) {
        if (sourceName == null || sourceName.isBlank()) {
            return "Official docs";
        }
        return sourceName.trim();
    }

    private String inferProvider(RssArticle article) {
        String sourceName = article.sourceName() == null ? "" : article.sourceName().toLowerCase();
        String url = article.url() == null ? "" : article.url().toLowerCase();

        if (sourceName.contains("anthropic") || url.contains("anthropic")) {
            return "Anthropic";
        }
        return "OpenAI";
    }

    private String inferContentType(RssArticle article) {
        String sourceName = article.sourceName() == null ? "" : article.sourceName().toLowerCase();
        String url = article.url() == null ? "" : article.url().toLowerCase();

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

    public record OfficialArticle(
            String provider,
            String contentType,
            String source,
            String title,
            String url,
            String summary,
            java.time.OffsetDateTime publishedAt
    ) {
    }
}
