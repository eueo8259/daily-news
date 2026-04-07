package bookcommit.backend.article;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class ArticleLlmFilter {

    private static final List<String> POSITIVE_HINTS = List.of(
            "developer", "engineering", "code", "api", "agent", "automation",
            "openai", "prompt", "llm", "gpt", "model", "sdk", "framework",
            "개발", "코드", "엔지니어", "프롬프트", "모델"
    );

    public boolean isUsefulForDevelopers(Article article) {
        String text = ((article.getTitle() == null ? "" : article.getTitle()) + " "
                + (article.getSummary() == null ? "" : article.getSummary())).toLowerCase(Locale.ROOT);

        if (text.contains("stock") || text.contains("investment")) {
            return false;
        }

        return POSITIVE_HINTS.stream().anyMatch(text::contains);
    }
}
