package aidailynews.backend.rss;

import aidailynews.backend.config.RssProperties;
import aidailynews.backend.config.RssProperties.FeedSource;
import java.io.StringReader;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

@Component
public class RssCollector {

    private static final Logger log = LoggerFactory.getLogger(RssCollector.class);

    private final RestClient restClient;
    private final RssProperties rssProperties;

    public RssCollector(RestClient restClient, RssProperties rssProperties) {
        this.restClient = restClient;
        this.rssProperties = rssProperties;
    }

    public List<RssArticle> collect() {
        List<RssArticle> collectedArticles = new ArrayList<>();
        if (rssProperties.feeds() == null || rssProperties.feeds().isEmpty()) {
            return collectedArticles;
        }
        for (FeedSource feedSource : rssProperties.feeds()) {
            if (feedSource == null || feedSource.url() == null || feedSource.url().isBlank()) {
                continue;
            }
            if (!feedSource.isRss()) {
                log.debug("Skipping non-RSS source: {}", feedSource.name());
                continue;
            }
            collectedArticles.addAll(fetchFeed(feedSource));
        }
        return collectedArticles;
    }

    private List<RssArticle> fetchFeed(FeedSource feedSource) {
        try {
            String xml = restClient.get()
                    .uri(feedSource.url())
                    .retrieve()
                    .body(String.class);

            if (xml == null || xml.isBlank()) {
                return List.of();
            }

             String normalizedXml = normalizeXml(xml);
             if (normalizedXml == null || normalizedXml.isBlank()) {
                 log.warn("Skipping empty or invalid XML payload from {} ({})", feedSource.name(), feedSource.url());
                 return List.of();
             }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            Document document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(normalizedXml)));
            document.getDocumentElement().normalize();

            if ("feed".equalsIgnoreCase(document.getDocumentElement().getLocalName())
                    || "feed".equalsIgnoreCase(document.getDocumentElement().getNodeName())) {
                return parseAtomEntries(document);
            }
            return parseRssItems(document);
        } catch (Exception exception) {
            log.warn("Failed to collect feed from {} ({})", feedSource.name(), feedSource.url(), exception);
            return List.of();
        }
    }

    private String normalizeXml(String xml) {
        String trimmed = xml.stripLeading();
        int startIndex = trimmed.indexOf('<');
        if (startIndex < 0) {
            return null;
        }
        return trimmed.substring(startIndex);
    }

    private List<RssArticle> parseRssItems(Document document) {
        NodeList items = document.getElementsByTagName("item");
        List<RssArticle> articles = new ArrayList<>();
        for (int index = 0; index < items.getLength(); index++) {
            Node node = items.item(index);
            if (node instanceof Element item) {
                String title = childText(item, "title");
                String url = childText(item, "link");
                if (url == null || url.isBlank()) {
                    continue;
                }

                articles.add(new RssArticle(
                        defaultText(title, "Untitled"),
                        url.trim(),
                        firstNonBlank(childText(item, "description"), childText(item, "content")),
                        parseDate(firstNonBlank(childText(item, "pubDate"), childText(item, "dc:date")))
                ));
            }
        }
        return articles;
    }

    private List<RssArticle> parseAtomEntries(Document document) {
        NodeList entries = document.getElementsByTagNameNS("*", "entry");
        List<RssArticle> articles = new ArrayList<>();
        for (int index = 0; index < entries.getLength(); index++) {
            Node node = entries.item(index);
            if (node instanceof Element entry) {
                String title = childTextByLocalName(entry, "title");
                String url = atomLink(entry);
                if (url == null || url.isBlank()) {
                    continue;
                }

                articles.add(new RssArticle(
                        defaultText(title, "Untitled"),
                        url.trim(),
                        firstNonBlank(childTextByLocalName(entry, "summary"), childTextByLocalName(entry, "content")),
                        parseDate(firstNonBlank(childTextByLocalName(entry, "published"), childTextByLocalName(entry, "updated")))
                ));
            }
        }
        return articles;
    }

    private String atomLink(Element entry) {
        NodeList links = entry.getElementsByTagNameNS("*", "link");
        for (int index = 0; index < links.getLength(); index++) {
            Node node = links.item(index);
            if (!(node instanceof Element link)) {
                continue;
            }

            String rel = link.getAttribute("rel");
            String href = link.getAttribute("href");
            if ((rel == null || rel.isBlank() || "alternate".equalsIgnoreCase(rel))
                    && href != null && !href.isBlank()) {
                return href;
            }
        }
        return null;
    }

    private String childText(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() == 0) {
            return null;
        }
        Node node = nodes.item(0);
        return node == null ? null : node.getTextContent();
    }

    private String childTextByLocalName(Element parent, String localName) {
        NodeList nodes = parent.getElementsByTagNameNS("*", localName);
        if (nodes.getLength() == 0) {
            return null;
        }
        Node node = nodes.item(0);
        return node == null ? null : node.getTextContent();
    }

    private OffsetDateTime parseDate(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return null;
        }

        try {
            return ZonedDateTime.parse(rawValue, DateTimeFormatter.RFC_1123_DATE_TIME).toOffsetDateTime();
        } catch (DateTimeParseException ignored) {
        }

        try {
            return OffsetDateTime.parse(rawValue);
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    private String firstNonBlank(String first, String second) {
        if (first != null && !first.isBlank()) {
            return first;
        }
        return second;
    }

    private String defaultText(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }
}
