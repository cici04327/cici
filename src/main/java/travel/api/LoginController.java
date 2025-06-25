package travel.api;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import travel.domain.PostMsg;
import travel.domain.User;
import travel.service.InvitationException;
import travel.service.LoginService;
@RestController
public class LoginController {
    private final LoginService loginService;
    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }
    PostMsg postMsg = new PostMsg();

    @PostMapping("/travel_together/register")
    public PostMsg register(@RequestBody User user) {
        try {
            loginService.register(user);
        } catch (InvitationException e) {
            postMsg.setCode(e.getCode());
            postMsg.setMsg(e.getMessage());
        }
        return postMsg;
    }

    @PutMapping("/travel_together/login")
    public PostMsg login(@RequestBody User user, HttpServletRequest request) {
        var session = request.getSession();
        try {
            loginService.login(user);
        } catch (InvitationException e) {
            String username = user.getUsername();
            String password = user.getPassword();
            session.setAttribute("username", username);
            session.setAttribute("password", password);
            postMsg.setCode(e.getCode());
            postMsg.setMsg(e.getMessage());
        }
        return postMsg;
    }
    @DeleteMapping("/travel_together/login")
    public PostMsg logout(HttpServletRequest request) {
        var session = request.getSession();
        session.removeAttribute("username");
        postMsg.setCode(200);
        postMsg.setMsg("退出成功");
        return postMsg;
    }

}
