package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_character",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "character_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class UserCharacter extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_character_id")
    private Long userCharacterId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_id", nullable = false)
    private MstCharacter character;

    @Column(name = "level", nullable = false)
    @Builder.Default
    private Integer level = 1;

    @Column(name = "exp", nullable = false)
    @Builder.Default
    private Long exp = 0L;

    @Column(name = "promotion", nullable = false)
    @Builder.Default
    private Integer promotion = 0;

    @Column(name = "transcendence", nullable = false)
    @Builder.Default
    private Integer transcendence = 0;

    @Column(name = "awakening", nullable = false)
    @Builder.Default
    private Integer awakening = 0;

    @Column(name = "skill_level_bonus", nullable = false)
    @Builder.Default
    private Integer skillLevelBonus = 0;

    @Column(name = "is_locked", nullable = false)
    @Builder.Default
    private Boolean isLocked = false;

    @Column(name = "acquired_at", nullable = false)
    @Builder.Default
    private LocalDateTime acquiredAt = LocalDateTime.now();

    public void levelUp(int addLevel, long usedExp) {
        this.level += addLevel;
        this.exp += usedExp;
    }

    public void promote() {
        this.promotion += 1;
    }

    public void addTranscendence() {
        this.transcendence += 1;
    }
}
