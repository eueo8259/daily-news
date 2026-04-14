package aidailynews.backend.config;

import static org.assertj.core.api.Assertions.assertThat;

import aidailynews.backend.config.OfficialSourceProperties.Source;
import java.util.List;
import org.junit.jupiter.api.Test;

class OfficialSourcePropertiesTest {

    @Test
    void keepsStructuredOfficialSourceConfiguration() {
        Source source = new Source(
                "OpenAI Research",
                "https://openai.com/ko-KR/news/research/"
        );

        OfficialSourceProperties properties = new OfficialSourceProperties(List.of(source));

        assertThat(properties.sources()).hasSize(1);
        assertThat(properties.sources().get(0).name()).isEqualTo("OpenAI Research");
        assertThat(properties.sources().get(0).url()).isEqualTo("https://openai.com/ko-KR/news/research/");
    }
}
