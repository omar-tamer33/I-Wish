
package dto.response;

import java.io.Serializable;

public class UpdateProfileResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean success;
    private String message;

    public UpdateProfileResponse() {
    }

    public UpdateProfileResponse(
            boolean success,
            String message) {

        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}
