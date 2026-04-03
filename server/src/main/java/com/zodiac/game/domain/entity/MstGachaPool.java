package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "mst_gacha_pool")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class MstGachaPool {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pool_id")
    private Long poolId;

    @Column(name = "banner_id", nullable = false)
    private Long bannerId;

    @Column(name = "reward_type", nullable = false, length = 20)
    private String rewardType;

    @Column(name = "reward_target_id", nullable = false)
    private Long rewardTargetId;

    @Column(name = "rarity", nullable = false, length = 20)
    private String rarity;

    @Column(name = "weight_value", nullable = false)
    @Builder.Default
    private Integer weightValue = 1;

    @Column(name = "is_pickup", nullable = false)
    @Builder.Default
    private Boolean isPickup = false;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
