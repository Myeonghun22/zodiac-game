package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_profile")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class UserProfile extends BaseEntity {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private UserAccount user;

    @Column(name = "nickname", nullable = false, length = 50)
    private String nickname;

    @Column(name = "level", nullable = false)
    @Builder.Default
    private Integer level = 1;

    @Column(name = "exp", nullable = false)
    @Builder.Default
    private Long exp = 0L;

    @Column(name = "main_team_power", nullable = false)
    @Builder.Default
    private Long mainTeamPower = 0L;

    @Column(name = "current_stage_id")
    private Long currentStageId;

    @Column(name = "cleared_stage_id")
    private Long clearedStageId;

    @Column(name = "portrait_id")
    private Long portraitId;

    @Column(name = "frame_id")
    private Long frameId;

    public void addExp(long amount) {
        this.exp += amount;
    }

    public void updateMainTeamPower(long power) {
        this.mainTeamPower = power;
    }
}
