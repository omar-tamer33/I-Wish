/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.response;

/**
 *
 * @author shima
 */


import enums.NotificationType;
import java.io.Serializable;
import java.math.BigDecimal;

public class NotificationDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private NotificationType type;
    private Long friendRequestId;
    private boolean pending;
    private String actorName;
    private String actorEmail;
    private String actorAvatarUrl;
    private Long wishlistItemId;
    private String giftName;
    private String giftImageUrl;
    private int progress;
    private BigDecimal fundedAmount;
    private String currency;
    private String contributors;
    private String videoUrl;
    private boolean unread;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public NotificationType getType() { return type; }
    public void setType(NotificationType type) { this.type = type; }
    public Long getFriendRequestId() { return friendRequestId; }
    public void setFriendRequestId(Long friendRequestId) { this.friendRequestId = friendRequestId; }
    public boolean isPending() { return pending; }
    public void setPending(boolean pending) { this.pending = pending; }
    public String getActorName() { return actorName; }
    public void setActorName(String actorName) { this.actorName = actorName; }
    public String getActorEmail() { return actorEmail; }
    public void setActorEmail(String actorEmail) { this.actorEmail = actorEmail; }
    public String getActorAvatarUrl() { return actorAvatarUrl; }
    public void setActorAvatarUrl(String actorAvatarUrl) { this.actorAvatarUrl = actorAvatarUrl; }
    public Long getWishlistItemId() { return wishlistItemId; }
    public void setWishlistItemId(Long wishlistItemId) { this.wishlistItemId = wishlistItemId; }
    public String getGiftName() { return giftName; }
    public void setGiftName(String giftName) { this.giftName = giftName; }
    public String getGiftImageUrl() { return giftImageUrl; }
    public void setGiftImageUrl(String giftImageUrl) { this.giftImageUrl = giftImageUrl; }
    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }
    public BigDecimal getFundedAmount() { return fundedAmount; }
    public void setFundedAmount(BigDecimal fundedAmount) { this.fundedAmount = fundedAmount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getContributors() { return contributors; }
    public void setContributors(String contributors) { this.contributors = contributors; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
    public boolean isUnread() { return unread; }
    public void setUnread(boolean unread) { this.unread = unread; }
}
