package dto.requests;

import java.io.Serializable;

public class ProfileRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private int userId;

    public ProfileRequest() {
    }

    public ProfileRequest(int userId) {
        this.userId = userId;
    }

    public int getUserId() {
        return userId;
    }
}