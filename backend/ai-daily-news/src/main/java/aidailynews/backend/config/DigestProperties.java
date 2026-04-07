package aidailynews.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.digest")
public record DigestProperties(
        String cron,
        String zone
) {
}
