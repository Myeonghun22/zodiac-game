package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "mst_stage")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class MstStage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stage_id")
    private Long stageId;

    @Column(name = "chapter_no", nullable = false)
    private Integer chapterNo;

    @Column(name = "stage_no", nullable = false)
    private Integer stageNo;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "recommended_power", nullable = false)
    @Builder.Default
    private Long recommendedPower = 0L;

    @Column(name = "enemy_group_id")
    private Long enemyGroupId;

    @Column(name = "boss_monster_id")
    private Long bossMonsterId;

    @Column(name = "idle_gold_per_min", nullable = false)
    @Builder.Default
    private Integer idleGoldPerMin = 0;

    @Column(name = "idle_exp_per_min", nullable = false)
    @Builder.Default
    private Integer idleExpPerMin = 0;

    @Column(name = "idle_item_drop_group_id")
    private Long idleItemDropGroupId;

    @Column(name = "clear_reward_group_id")
    private Long clearRewardGroupId;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
