
package handlers.authentication;

import dto.requests.LoginRequest;
import dto.response.LoginResponse;
import services.LoginService;


public class LoginHandler {
 
     private final LoginService loginService = new LoginService();

    public LoginResponse handleLogin(LoginRequest request) {

        return loginService.login(request);
    }
    
    
}
