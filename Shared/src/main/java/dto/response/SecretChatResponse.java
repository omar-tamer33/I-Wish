
package dto.response;

import com.iwish.shared.dto.ConversationDTO;
import com.iwish.shared.dto.SecretChatMessageDTO;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class SecretChatResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean success;
    private String message;

    private List<ConversationDTO> conversations;
    private List<SecretChatMessageDTO> messages;

    public SecretChatResponse() {
        conversations = new ArrayList<>();
        messages = new ArrayList<>();
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<ConversationDTO> getConversations() {
        return conversations;
    }

    public void setConversations(List<ConversationDTO> conversations) {
        this.conversations = conversations;
    }

    public List<SecretChatMessageDTO> getMessages() {
        return messages;
    }

    public void setMessages(List<SecretChatMessageDTO> messages) {
        this.messages = messages;
    }
}
