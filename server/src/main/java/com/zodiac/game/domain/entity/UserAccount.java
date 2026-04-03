package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_account")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class UserAccount extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "login_type", nullable = false, length = 20)
    private String loginType;

    @Column(name = "login_key", nullable = false, length = 200)
    private String loginKey;

    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "NORMAL";

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    public void updateLastLogin() {
        this.lastLoginAt = LocalDateTime.now();
    }

    public boolean isNormal() {
        return "NORMAL".equals(this.status);
    }
}
