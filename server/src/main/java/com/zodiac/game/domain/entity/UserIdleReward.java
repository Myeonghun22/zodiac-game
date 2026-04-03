package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "user_idle_reward")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class UserIdleReward extends BaseEntity {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private UserAccount user;

    @Column(name = "base_stage_id")
    private Long baseStageId;

    @Column(name = "last_claim_at", nullable = false)
    @Builder.Default
    private LocalDateTime lastClaimAt = LocalDateTime.now();

    @Column(name = "accumulated_minutes", nullable = false)
    @Builder.Default
    private Integer accumulatedMinutes = 0;

    @Column(name = "bonus_rate", nullable = false)
    @Builder.Default
    private BigDecimal bonusRate = BigDecimal.ONE;

    @Column(name = "max_idle_minutes", nullable = false)
    @Builder.Default
    private Integer maxIdleMinutes = 480;

    public int calculateAccumulatedMinutes() {
        long elapsed = ChronoUnit.MINUTES.between(lastClaimAt, LocalDateTime.now());
        return (int) Math.min(elapsed, maxIdleMinutes);
    }

    public void claim() {
        this.accumulatedMinutes = 0;
        this.lastClaimAt = LocalDateTime.now();
    }

    public void updateBaseStage(Long stageId) {
        this.baseStageId = stageId;
    }
}
