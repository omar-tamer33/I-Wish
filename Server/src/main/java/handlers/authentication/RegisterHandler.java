
package handlers.authentication;

import dto.requests.RegisterRequest;
import dto.response.RegisterResponse;
import services.RegisterService;

public class RegisterHandler {

    private final RegisterService registerService =
            new RegisterService();

    public RegisterResponse handleRegister(RegisterRequest request) {

        return registerService.register(request);
    }
}
