
package dto.requests;

import enums.ConversationType;
import java.io.Serializable;

public class SecretChatRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Action {
        GET_CONVERSATIONS,
        GET_MESSAGES,
        SEND_MESSAGE,
        JOIN_AFTER_CONTRIBUTION
    }

    private Action action;
    private ConversationType conversationType;
    private String conversationId;
    private Long giftId;
    private Integer otherUserId;
    private String message;
    private String sessionToken;

    public SecretChatRequest() {
    }

    public SecretChatRequest(Action action) {
        this.action = action;
    }

    public Action getAction() {
        return action;
    }

    public void setAction(Action action) {
        this.action = action;
    }

    public ConversationType getConversationType() {
        return conversationType;
    }

    public void setConversationType(ConversationType conversationType) {
        this.conversationType = conversationType;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public Long getGiftId() {
        return giftId;
    }

    public void setGiftId(Long giftId) {
        this.giftId = giftId;
    }

    public Integer getOtherUserId() {
        return otherUserId;
    }

    public void setOtherUserId(Integer otherUserId) {
        this.otherUserId = otherUserId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getSessionToken() {
    return sessionToken;
}

public void setSessionToken(String sessionToken) {
    this.sessionToken = sessionToken;
}
}
