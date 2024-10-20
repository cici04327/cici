package No2;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/travel/invitations/*")
public class individualInvitationServlet extends HttpServlet {
    M2 m2=new M2();
    Map<Integer, List<String>> registerMap=new HashMap<>();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        ObjectMapper mapper = new ObjectMapper();
        String uri = req.getRequestURI();
        List<Invitations> invitations = InvitationsServlet.getInvitations();
        int id = Integer.parseInt(uri.substring(uri.lastIndexOf("/") + 1));
        boolean a = false;
        for (Invitations invitation : invitations) {
            if (invitation.getId() == id) {
                resp.getWriter().println(mapper.writeValueAsString(invitation));
                a = true;
                return;
            }

        }
        if(a==false) {
            m2.setCode(400);
            m2.setMsg("找不到id为: " + id + " 的邀请函");
            resp.getWriter().println(mapper.writeValueAsString(m2));
        }
    }

        @Override
        protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            resp.setContentType("application/json");
            String uri = req.getRequestURI();
            ObjectMapper mapper = new ObjectMapper();
            int id = Integer.parseInt(uri.substring(uri.lastIndexOf("/") + 1));
            List<Invitations> invitations = InvitationsServlet.getInvitations();
            HttpSession session = req.getSession();
            User user = (User)session.getAttribute("user");
            for(Invitations i : invitations){
                if(i.getId() == id){
                    if(i.getNumber() == i.getRegistered()){
                        m2.setCode(400);
                        m2.setMsg("报名失败，报名人数已满");
                        resp.getWriter().println(mapper.writeValueAsString(m2));
                        return ;
                    }
                    if(i.getUser().equals(user.getUsername())){
                        m2.setCode(400);
                        m2.setMsg("报名失败，不能报名自己创建的邀请");
                        resp.getWriter().println(mapper.writeValueAsString(m2));
                        return;
                    }
                    if(i.getDeadLine().isBefore(LocalDate.now())){
                        m2.setCode(400);
                        m2.setMsg("报名失败，报名已截止");
                        resp.getWriter().println(mapper.writeValueAsString(m2));
                        return;
                    }
                    // 检查用户名是否重复
                    List<String> registeredUsers = registerMap.get(id);
                    if (registeredUsers != null && registeredUsers.contains(user.getUsername())) {
                        m2.setCode(400);
                        m2.setMsg("报名失败，用户名"+user.getUsername()+"已存在");
                        resp.getWriter().println(mapper.writeValueAsString(m2));
                        return;
                    }
                    // 如果没有重复，增加用户
                    if (registeredUsers == null) {
                        registeredUsers = new ArrayList<>();
                        registerMap.put(id, registeredUsers);
                    }
                    registeredUsers.add(user.getUsername());
                    i.setRegistered(i.getRegistered() + 1);
                    m2.setCode(200);
                    m2.setMsg("用户"+user.getUsername()+"已成功报名id为"+id+"的邀请函");
                    resp.getWriter().println(mapper.writeValueAsString(m2));
                    return;
                }
            }
            m2.setCode(404);
            m2.setMsg("报名失败，找不到id为: "+id+" 的邀请函");
            resp.getWriter().println(mapper.writeValueAsString(m2));
        }
    }



