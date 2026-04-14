package aidailynews.backend.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.official-sources")
public record OfficialSourceProperties(
        List<Source> sources
) {
    public record Source(
            String name,
            String url
    ) {
    }
}
