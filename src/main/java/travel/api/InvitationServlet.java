package travel.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import travel.service.InvitationException;
import travel.service.InvitationService;
import travel.entity.Invitation;

import java.io.IOException;

@WebServlet("/invitation/*")
public class InvitationServlet extends HttpServlet {
    private final InvitationService service;
    public InvitationServlet() {
        ApplicationContext container=new ClassPathXmlApplicationContext("app-beans.xml");
        this.service=container.getBean(InvitationService.class);
    }


    //输出信息

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        HttpSession session=req.getSession();
        var username=session.getAttribute("username").toString();
        String uri=req.getRequestURI();


         if(uri.endsWith("/travel_together/invitation")) {
             var mapper = new ObjectMapper();
             Invitation invitation = mapper.readValue(req.getInputStream(), Invitation.class);

             try {
                 service.add(invitation,username);
             }catch (InvitationException e){
                 service.displayMsg(resp,e.getCode(),e.getMessage());
             }

         }
         //报名
        if(uri.startsWith("/travel_together/invitation/")){
            int index=uri.lastIndexOf("/");
            int id = Integer.parseInt(uri.substring(index+1));
            try{
                service.enroll(id,username);
            }catch (InvitationException e){
                service.displayMsg(resp,e.getCode(),e.getMessage());
            }
        }

    }
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        var uri = req.getRequestURI();
        int index = uri.lastIndexOf("/");
        //查看邀请函详情
       if ( uri.startsWith("/travel_together/invitation/")) {
            int id = Integer.parseInt(uri.substring(index+1));
           try{
               service.display(id,resp);
           }catch (InvitationException e){
               service.displayMsg(resp,e.getCode(),e.getMessage());
           }
        }
       //查看所有邀请函
        else if(uri.startsWith("/travel_together/invitation")){
            service.displayAll(resp);
        }
    }
}
