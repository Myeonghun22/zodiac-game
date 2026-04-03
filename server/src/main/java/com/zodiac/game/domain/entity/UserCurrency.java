package com.zodiac.game.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_currency")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class UserCurrency extends BaseEntity {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private UserAccount user;

    @Column(name = "gold_amount", nullable = false)
    @Builder.Default
    private Long goldAmount = 0L;

    @Column(name = "gem_amount", nullable = false)
    @Builder.Default
    private Long gemAmount = 0L;

    @Column(name = "growth_stone_amount", nullable = false)
    @Builder.Default
    private Long growthStoneAmount = 0L;

    @Column(name = "promotion_stone_amount", nullable = false)
    @Builder.Default
    private Long promotionStoneAmount = 0L;

    @Column(name = "normal_ticket_amount", nullable = false)
    @Builder.Default
    private Long normalTicketAmount = 0L;

    @Column(name = "premium_ticket_amount", nullable = false)
    @Builder.Default
    private Long premiumTicketAmount = 0L;

    public void addGold(long amount) {
        this.goldAmount += amount;
    }

    public boolean spendGold(long amount) {
        if (this.goldAmount < amount) return false;
        this.goldAmount -= amount;
        return true;
    }

    public void addGems(long amount) {
        this.gemAmount += amount;
    }

    public boolean spendGems(long amount) {
        if (this.gemAmount < amount) return false;
        this.gemAmount -= amount;
        return true;
    }

    public void addGrowthStone(long amount) {
        this.growthStoneAmount += amount;
    }

    public boolean spendGrowthStone(long amount) {
        if (this.growthStoneAmount < amount) return false;
        this.growthStoneAmount -= amount;
        return true;
    }

    public boolean spendNormalTicket(long amount) {
        if (this.normalTicketAmount < amount) return false;
        this.normalTicketAmount -= amount;
        return true;
    }

    public boolean spendPremiumTicket(long amount) {
        if (this.premiumTicketAmount < amount) return false;
        this.premiumTicketAmount -= amount;
        return true;
    }
}
