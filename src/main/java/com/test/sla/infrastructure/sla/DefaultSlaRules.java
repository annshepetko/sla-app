package com.test.sla.infrastructure.sla;

import com.test.sla.domain.service.SlaRules;
import com.test.sla.domain.model.Tier;
import org.springframework.stereotype.Service;
import java.time.Duration;

/**
 * Encapsulates the SLA time rules grid for Tier vs Severity.
 */
@Service
public class DefaultSlaRules implements SlaRules {

    /**
     * Determines the required hours based on severity and tier.
     * Table of requirements:
     * | Severity | ENTERPRISE | PRO  | FREE |
     * | -------- | ---------- | ---- | ---- |
     * | 1        | 4h         | 8h   | 24h  |
     * | 2        | 8h         | 16h  | 48h  |
     * | 3        | 24h        | 48h  | 72h  |
     * | 4        | 72h        | 96h  | 120h |
     * | 5        | 120h       | 168h | 240h |
     */
    @Override
    public Duration getSlaDuration(int severity, Tier tier) {
        return switch (severity) {
            case 1 -> switch (tier) {
                case ENTERPRISE -> Duration.ofHours(4);
                case PRO -> Duration.ofHours(8);
                case FREE -> Duration.ofHours(24);
            };
            case 2 -> switch (tier) {
                case ENTERPRISE -> Duration.ofHours(8);
                case PRO -> Duration.ofHours(16);
                case FREE -> Duration.ofHours(48);
            };
            case 3 -> switch (tier) {
                case ENTERPRISE -> Duration.ofHours(24);
                case PRO -> Duration.ofHours(48);
                case FREE -> Duration.ofHours(72);
            };
            case 4 -> switch (tier) {
                case ENTERPRISE -> Duration.ofHours(72);
                case PRO -> Duration.ofHours(96);
                case FREE -> Duration.ofHours(120);
            };
            case 5 -> switch (tier) {
                case ENTERPRISE -> Duration.ofHours(120);
                case PRO -> Duration.ofHours(168);
                case FREE -> Duration.ofHours(240);
            };
            default -> throw new IllegalArgumentException("Unknown severity: " + severity);
        };
    }
}
