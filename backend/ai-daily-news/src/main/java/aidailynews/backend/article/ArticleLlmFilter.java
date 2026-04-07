package aidailynews.backend.article;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class ArticleLlmFilter {

    private static final List<String> POSITIVE_HINTS = List.of(
            "developer", "engineering", "code", "coding", "api", "sdk", "cli",
            "agent", "agents", "agentic", "assistant", "automation", "workflow",
            "openai", "anthropic", "prompt", "llm", "gpt", "claude", "model",
            "tool use", "tool calling", "function calling", "eval", "evals",
            "benchmark", "harness", "framework", "integration", "deployment",
            "editor", "terminal", "review", "testing"
    );

    private static final List<String> NEGATIVE_HINTS = List.of(
            "stock", "stocks", "investment", "investor", "funding", "valuation",
            "earnings", "revenue", "quarterly", "market", "acquisition", "ipo"
    );

    public boolean isUsefulForDevelopers(Article article) {
        String text = ((article.getTitle() == null ? "" : article.getTitle()) + " "
                + (article.getSummary() == null ? "" : article.getSummary())).toLowerCase(Locale.ROOT);

        if (NEGATIVE_HINTS.stream().anyMatch(text::contains)) {
            return false;
        }

        return POSITIVE_HINTS.stream().anyMatch(text::contains);
    }
}
