package aidailynews.backend.infrastructure.collection;

import aidailynews.backend.config.OfficialSourceProperties;
import aidailynews.backend.config.OfficialSourceProperties.Source;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class OfficialSourceCollector {

    private final OfficialSourceProperties officialSourceProperties;
    private final OfficialHtmlCollector officialHtmlCollector;

    public OfficialSourceCollector(
            OfficialSourceProperties officialSourceProperties,
            OfficialHtmlCollector officialHtmlCollector
    ) {
        this.officialSourceProperties = officialSourceProperties;
        this.officialHtmlCollector = officialHtmlCollector;
    }

    public List<CollectedArticle> collect() {
        List<CollectedArticle> collectedArticles = new ArrayList<>();
        if (officialSourceProperties.sources() == null || officialSourceProperties.sources().isEmpty()) {
            return collectedArticles;
        }

        for (Source source : officialSourceProperties.sources()) {
            if (source == null || source.url() == null || source.url().isBlank()) {
                continue;
            }
            collectedArticles.addAll(officialHtmlCollector.collect(source));
        }

        return collectedArticles;
    }
}
