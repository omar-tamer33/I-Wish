/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.requests;

/**
 *
 * @author shima
 */
import java.io.Serializable;

public class VideoRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int userId;
    private final long giftId;

    public VideoRequest(int userId, long giftId) {
        this.userId = userId;
        this.giftId = giftId;
    }

    public int getUserId() { return userId; }
    public long getGiftId() { return giftId; }
}
