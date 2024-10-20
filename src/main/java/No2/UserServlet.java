package No2;


import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/travel/users")
public class UserServlet extends HttpServlet {
    List<User> userList = new ArrayList<>();
    ObjectMapper mapper = new ObjectMapper();
    M2 m2 = new M2();
    User user = new User();
    OK ok = new OK();
    boolean flag = true;

    public void out(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        String m = mapper.writeValueAsString(m2);
        String u = mapper.writeValueAsString(user);
        if(flag){
            resp.getWriter().println(u);
        }else{
            resp.getWriter().println(m);
        }

    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        flag=true;
        resp.setContentType("application/json");
        User um = mapper.readValue(req.getReader(), User.class);
        String username = um.getUsername().trim();
        String password = um.getPassword().trim();
        if(username.isEmpty() || password.isEmpty()){
            m2.setCode(400);
            m2.setMsg("注册失败，用户名密码不能为空");
            flag = false;
            out(req, resp);
            return;
        }
        boolean name = false;
        for(User u2 : userList){
            if(u2.getUsername().equals(username)){
                name = true;
                break;

            }
        }
        if(name){
            m2.setCode(400);
            m2.setMsg("注册失败，用户名"+username+"已存在");
            flag = false;
            out(req, resp);
            return;
        }
        userList.add(um);
        ok.setCode(200);
        ok.setDate("OK");
        resp.getWriter().println(mapper.writeValueAsString((ok)));
    }
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        User um2 = mapper.readValue(req.getReader(), User.class);
        boolean name = false;
        for (User u2 : userList) {
            if(u2.getUsername().equals(um2.getUsername())&&u2.getPassword().equals(um2.getPassword())){
                name = true;
                break;
            }
        }
        if(name==false){
            m2.setCode(401);
            m2.setMsg("用户名密码错误");
            flag = false;
            out(req, resp);
            return;

        }
        m2.setCode(200);
        m2.setMsg("用户名："+um2.getUsername()+"登陆成功");
        HttpSession session = req.getSession();
        session.setAttribute("user", um2);
        flag = false;
        out(req, resp);
    }
}



