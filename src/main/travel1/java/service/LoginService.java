package service;

import com.fasterxml.jackson.databind.ObjectMapper;
import data.UserRepository;
import entity.PostMsg;
import entity.User;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
@Component
public class LoginService {

    UserRepository ur =new UserRepository();
    PostMsg postMsg = new PostMsg();

    public void addUser(User user){
        String username = user.getUsername();
        String password = user.getPassword();
        if(username != null && password != null) {
            if(username.isEmpty() || password.isEmpty()){
                throw new InvitationException(400,"注册失败，用户名或密码不能为空");
            }
            for(User u: ur.getUsers()){
                if(u.getUsername().equals(user.getUsername())){
                    throw new InvitationException(400,"用户名重复");
                }
            }
            ur.saveUser(user);
            throw new InvitationException(200,"注册成功");
        }

    }
    public void reserchUser(User user, HttpSession session){
        String username = user.getUsername();
        String password = user.getPassword();
        if(username != null && password != null) {
            for(User u: ur.getUsers()){
                if(u.getUsername().equals(username)&&u.getPassword().equals(password)){
                    session.setAttribute("username", username);
                    session.setAttribute("password", password);
                    throw new InvitationException(200,"登录成功");
                }
                if(ur.getUsers().size()-1==ur.getUsers().indexOf(u)){
                    if(!u.getUsername().equals(username)||!u.getPassword().equals(password)){
                        throw new InvitationException(400,"登录失败，用户名或密码错误");
                    }
                }
            }
        }
        if(username == null || password == null){
            throw new InvitationException(400,"登录失败，用户名或密码不能为空");
        }
    }
    public void displayMsg(HttpServletResponse resp, int code, String msg) throws IOException {
        var mapper = new ObjectMapper();
        resp.setContentType("application/json");
        postMsg.setCode(code);
        postMsg.setMsg(msg);
        resp.getWriter().println(mapper.writeValueAsString(postMsg));
    }
}
