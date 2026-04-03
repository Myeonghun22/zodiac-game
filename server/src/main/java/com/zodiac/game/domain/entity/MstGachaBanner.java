package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "mst_gacha_banner")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class MstGachaBanner extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "banner_id")
    private Long bannerId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "banner_type", nullable = false, length = 20)
    private String bannerType;

    @Column(name = "start_at", nullable = false)
    private LocalDateTime startAt;

    @Column(name = "end_at", nullable = false)
    private LocalDateTime endAt;

    @Column(name = "pity_count", nullable = false)
    @Builder.Default
    private Integer pityCount = 0;

    @Column(name = "pickup_character_id")
    private Long pickupCharacterId;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    public boolean isAvailable() {
        LocalDateTime now = LocalDateTime.now();
        return isActive && now.isAfter(startAt) && now.isBefore(endAt);
    }
}
