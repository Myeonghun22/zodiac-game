package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_stage_progress")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class UserStageProgress extends BaseEntity {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private UserAccount user;

    @Column(name = "current_stage_id")
    private Long currentStageId;

    @Column(name = "max_cleared_stage_id")
    private Long maxClearedStageId;

    @Column(name = "chapter_reward_claimed_json", columnDefinition = "TEXT")
    private String chapterRewardClaimedJson;

    @Column(name = "last_battle_at")
    private LocalDateTime lastBattleAt;

    public void clearStage(Long stageId) {
        this.currentStageId = stageId + 1;
        if (this.maxClearedStageId == null || stageId > this.maxClearedStageId) {
            this.maxClearedStageId = stageId;
        }
        this.lastBattleAt = LocalDateTime.now();
    }
}
