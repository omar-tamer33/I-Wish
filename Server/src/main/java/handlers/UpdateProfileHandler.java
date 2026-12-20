
package handlers;

import dto.requests.UpdateProfileRequest;
import dto.response.UpdateProfileResponse;
import services.UpdateProfileService;

public class UpdateProfileHandler {

    private final UpdateProfileService updateProfileService =
            new UpdateProfileService();

    public UpdateProfileResponse handleUpdateProfile(
            UpdateProfileRequest request) {

        return updateProfileService.updateProfile(request);
    }
}
