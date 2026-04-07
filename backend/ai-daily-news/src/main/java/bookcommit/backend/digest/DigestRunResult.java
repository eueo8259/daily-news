package bookcommit.backend.digest;

public record DigestRunResult(
        int collectedCount,
        int savedCount,
        int filteredCount,
        int selectedCount,
        boolean discordSent
) {
}
