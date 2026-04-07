package aidailynews.backend.discord;

import aidailynews.backend.article.Article;
import aidailynews.backend.config.DiscordProperties;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DiscordNotifier {

    private final RestClient restClient;
    private final DiscordProperties discordProperties;

    public DiscordNotifier(RestClient restClient, DiscordProperties discordProperties) {
        this.restClient = restClient;
        this.discordProperties = discordProperties;
    }

    public boolean notifySelectedArticles(List<Article> articles) {
        if (articles.isEmpty()) {
            return false;
        }

        String webhookUrl = discordProperties.webhookUrl();
        if (webhookUrl == null || webhookUrl.isBlank() || webhookUrl.contains("replace-me")) {
            return false;
        }

        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("content", formatMessage(articles));
        restClient.post()
                .uri(webhookUrl)
                .body(payload)
                .retrieve()
                .toBodilessEntity();
        return true;
    }

    private String formatMessage(List<Article> articles) {
        StringBuilder builder = new StringBuilder("[AI Article Picks - ").append(LocalDate.now()).append("]\n\n");
        for (int index = 0; index < articles.size(); index++) {
            Article article = articles.get(index);
            builder.append(index + 1)
                    .append(". ")
                    .append(article.getTitle())
                    .append("\n")
                    .append(article.getUrl())
                    .append("\n\n");
        }
        return builder.toString().trim();
    }
}
