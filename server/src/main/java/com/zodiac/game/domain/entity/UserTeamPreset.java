package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_team_preset",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "preset_no"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class UserTeamPreset extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "team_preset_id")
    private Long teamPresetId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "preset_no", nullable = false)
    private Integer presetNo;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "slot_1_user_character_id")
    private Long slot1UserCharacterId;

    @Column(name = "slot_2_user_character_id")
    private Long slot2UserCharacterId;

    @Column(name = "slot_3_user_character_id")
    private Long slot3UserCharacterId;

    @Column(name = "slot_4_user_character_id")
    private Long slot4UserCharacterId;

    @Column(name = "slot_5_user_character_id")
    private Long slot5UserCharacterId;

    @Column(name = "is_main", nullable = false)
    @Builder.Default
    private Boolean isMain = false;

    public void updateSlots(Long s1, Long s2, Long s3, Long s4, Long s5) {
        this.slot1UserCharacterId = s1;
        this.slot2UserCharacterId = s2;
        this.slot3UserCharacterId = s3;
        this.slot4UserCharacterId = s4;
        this.slot5UserCharacterId = s5;
    }
}
