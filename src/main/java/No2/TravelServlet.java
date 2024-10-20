package No2;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/member/*")
public class TravelServlet extends HttpServlet {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    List<Member> members = new ArrayList<Member>();
    ObjectMapper mapper = new ObjectMapper();
    M1 msg1 = new M1();
    M2 msg2 = new M2();
    boolean flag = false;
    public void list(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        msg1.setCode(200);
        msg1.setData(members);
        if(flag){
            resp.getWriter().println(mapper.writeValueAsString(msg1));
            return;
        }else{
            resp.getWriter().println(mapper.writeValueAsString(msg2));
            return;
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;character=utf-8");
        String uri = req.getRequestURI();
//        resp.getWriter().println(uri);
        if(uri.equals("/travel_together_2024_war/member")){
            list(req, resp);
            return;
        }

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;character=utf-8");
        Member member = mapper.readValue(req.getReader(), Member.class);
        if (members.size()>=2){
            flag = false;
            msg2.setCode(400);
            msg2.setMsg("无法报名，因为报名人数已满");
            list(req,resp);
            return;
        }

        for(Member mm : members){
            if(mm.getName().equals(member.getName())){
                flag = false;
                msg2.setCode(400);
                msg2.setMsg("无法报名，因为该名称已被使用");
                list(req,resp);
                return;
            }
        }
        members.add(member);
        flag = true;
        list(req,resp);
    }


}
