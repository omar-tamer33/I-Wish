package com.iwish.shared.dto;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author shima
 */


import java.io.Serializable;
import java.math.BigDecimal;

public class ContributionItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long wishlistItemId;
    private final int ownerId;
    private final String ownerName, giftName, imageUrl, currency;
    private final BigDecimal targetPrice, fundedAmount;
    private final boolean completed;

    public ContributionItemDTO(long wishlistItemId, int ownerId, String ownerName, String giftName,
            String imageUrl, BigDecimal targetPrice, BigDecimal fundedAmount, String currency, boolean completed) {
        this.wishlistItemId = wishlistItemId; this.ownerId = ownerId; this.ownerName = ownerName;
        this.giftName = giftName; this.imageUrl = imageUrl; this.targetPrice = targetPrice;
        this.fundedAmount = fundedAmount; this.currency = currency; this.completed = completed;
    }

    public long getWishlistItemId() { return wishlistItemId; }
    public int getOwnerId() { return ownerId; }
    public String getOwnerName() { return ownerName; }
    public String getGiftName() { return giftName; }
    public String getImageUrl() { return imageUrl; }
    public BigDecimal getTargetPrice() { return targetPrice; }
    public BigDecimal getFundedAmount() { return fundedAmount; }
    public String getCurrency() { return currency; }
    public boolean isCompleted() { return completed; }

    /** What is still missing, never below zero. */
    public BigDecimal getRemaining() {
        BigDecimal r = targetPrice.subtract(fundedAmount);
        return r.signum() < 0 ? BigDecimal.ZERO : r;
    }
}