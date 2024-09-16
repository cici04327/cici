package No1;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/tourist")

public class travel_servlet extends HttpServlet {
    List<Tourist> tourists = new ArrayList<Tourist>();
    GetMessage getMessage =new GetMessage();
    PostMessage postMessage =new PostMessage();
//    protected void list(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
//        var mapper = new ObjectMapper();
//        resp.setContentType("application/json");
//        resp.getWriter().println(mapper.writeValueAsString(tourists));
//    }

    protected void Message1(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        var mapper = new ObjectMapper();
        resp.setContentType("application/json");
        resp.getWriter().println(mapper.writeValueAsString(getMessage));
    }
    protected void Message2(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        var mapper = new ObjectMapper();
        resp.setContentType("application/json");
        resp.getWriter().println(mapper.writeValueAsString(postMessage));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        var uri = req.getRequestURI();
        if (uri.equals("/travel_together/tourist")) {
            getMessage.setCode(200);
            getMessage.setData(tourists);
            Message1(req, resp);
            return;
        }
//        int index = uri.lastIndexOf("/");
//        if ( uri.startsWith("/tourist/")&&index != -1) {
//            get(uri.substring(index),resp);
//        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        boolean flag = true;
        var mapper = new ObjectMapper();
        var tourist = mapper.readValue(req.getReader(), Tourist.class);

        for (Tourist tourist1 : tourists) {
            if (tourist1.getName().equals(tourist.getName())) {
                flag = false;
                postMessage.setCode(400);
                postMessage.setMessage("报名失败！用户"+tourist.getName()+"已存在");
                Message2(req, resp);
                return;
            }
        }
        if(tourists.size()>=10){
            flag=false;
            postMessage.setCode(400);
            postMessage.setMessage("报名失败！人员已满");
            Message2(req, resp);
            return;
        }
        if (flag) {
            tourists.add(tourist);
            postMessage.setCode(200);
            postMessage.setMessage("报名成功");
            Message2(req, resp);

        }

    }
}
