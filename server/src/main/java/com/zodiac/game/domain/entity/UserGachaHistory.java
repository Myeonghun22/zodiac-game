package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_gacha_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class UserGachaHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "gacha_history_id")
    private Long gachaHistoryId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "banner_id", nullable = false)
    private Long bannerId;

    @Column(name = "pull_type", nullable = false, length = 20)
    private String pullType;

    @Column(name = "reward_type", nullable = false, length = 20)
    private String rewardType;

    @Column(name = "reward_target_id", nullable = false)
    private Long rewardTargetId;

    @Column(name = "rarity", nullable = false, length = 20)
    private String rarity;

    @Column(name = "pity_before_count", nullable = false)
    @Builder.Default
    private Integer pityBeforeCount = 0;

    @Column(name = "pity_after_count", nullable = false)
    @Builder.Default
    private Integer pityAfterCount = 0;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
