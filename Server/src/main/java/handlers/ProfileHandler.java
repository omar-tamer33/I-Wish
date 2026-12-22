package handlers;

import dto.requests.ProfileRequest;
import dto.response.ProfileResponse;
import services.ProfileService;

public class ProfileHandler {

    private final ProfileService profileService =
            new ProfileService();

    public ProfileResponse handleGetProfile(ProfileRequest request) {

        return profileService.getProfile(request);
    }
}