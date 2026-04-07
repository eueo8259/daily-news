package aidailynews.backend.article;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class ArticleKeywordFilter {

    private static final List<String> INCLUDE_KEYWORDS = List.of(
            "ai", "llm", "gpt", "agent", "agents", "agentic", "copilot", "claude",
            "coding assistant", "code generation", "codegen", "prompt", "tool calling",
            "function calling", "eval", "evals", "sdk", "api", "workflow", "developer",
            "engineering", "automation", "model", "reasoning"
    );

    private static final List<String> EXCLUDE_KEYWORDS = List.of(
            "stock", "stocks", "share price", "shares", "invest", "investment", "investor",
            "funding", "fundraise", "fundraising", "valuation", "earnings", "revenue",
            "quarterly results", "financial results", "market analysis", "m&a", "acquisition",
            "ipo", "private equity"
    );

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
