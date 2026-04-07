package aidailynews.backend.scheduler;

import aidailynews.backend.config.DigestProperties;
import aidailynews.backend.digest.DailyDigestService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DigestScheduler {

    private final DailyDigestService dailyDigestService;
    private final DigestProperties digestProperties;

    public DigestScheduler(DailyDigestService dailyDigestService, DigestProperties digestProperties) {
        this.dailyDigestService = dailyDigestService;
        this.digestProperties = digestProperties;
    }

    @Scheduled(cron = "${app.digest.cron}", zone = "${app.digest.zone}")
    public void runDaily() {
        dailyDigestService.run();
    }

    public String cron() {
        return digestProperties.cron();
    }
}
