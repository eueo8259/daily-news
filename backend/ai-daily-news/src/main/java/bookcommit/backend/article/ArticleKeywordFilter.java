package bookcommit.backend.article;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class ArticleKeywordFilter {

    private static final List<String> INCLUDE_KEYWORDS = List.of("ai", "llm", "gpt", "모델", "인공지능");
    private static final List<String> EXCLUDE_KEYWORDS = List.of("주식", "투자", "기업 실적", "시장 분석", "funding", "valuation");

    public boolean passes(Article article) {
        String content = normalize(article.getTitle(), article.getSummary());
        return containsAny(content, INCLUDE_KEYWORDS) && !containsAny(content, EXCLUDE_KEYWORDS);
    }

    private boolean containsAny(String content, List<String> keywords) {
        return keywords.stream().anyMatch(content::contains);
    }

    private String normalize(String... values) {
        StringBuilder builder = new StringBuilder();
        for (String value : values) {
            if (value == null || value.isBlank()) {
                continue;
            }
            builder.append(value.toLowerCase(Locale.ROOT)).append(' ');
        }
        return builder.toString();
    }
}
