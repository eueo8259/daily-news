package aidailynews.backend;

import static org.assertj.core.api.Assertions.assertThat;

import aidailynews.backend.api.DigestController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest
class AiDailyNewsBackendApplicationTests {

    @Autowired
    private DigestController digestController;

    @Test
    void contextLoads() {
        assertThat(digestController).isNotNull();
    }
}
