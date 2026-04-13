package aidailynews.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class AiDailyNewsBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiDailyNewsBackendApplication.class, args);
    }
}
