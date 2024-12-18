package api;

import com.fasterxml.jackson.databind.ObjectMapper;
import entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import service.InvitationException;
import service.LoginService;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
 private final LoginService loginService ;
 public LoginServlet() {
     var container=new ClassPathXmlApplicationContext("app-beans.xml");
     this.loginService=container.getBean("loginService", LoginService.class);
 }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        var mapper = new ObjectMapper();
        var user = mapper.readValue(req.getReader(), User.class);
        try{
            loginService.addUser(user);
        }catch (InvitationException e){
            loginService.displayMsg(resp,e.getCode(),e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        var mapper = new ObjectMapper();
        var user = mapper.readValue(req.getReader(), User.class);
        try{
            loginService.reserchUser(user,session);
        }catch (InvitationException e){
            loginService.displayMsg(resp,e.getCode(),e.getMessage());
        }

    }
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            req.getSession().removeAttribute("username");
            loginService.displayMsg(resp,200,"退出成功");

    }
}
