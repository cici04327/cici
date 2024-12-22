package travel.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import travel.entity.PostMsg;

import java.io.IOException;

@WebFilter("/*")
public class LoginFilter extends HttpFilter {
    PostMsg postMsg = new PostMsg();
    public void Message(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException{
        var mapper = new ObjectMapper();
        resp.setContentType("application/json");
        resp.getWriter().println(mapper.writeValueAsString(postMsg));
    }


    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        var session=request.getSession();
        Object user = session.getAttribute("username");

        if(user == null) {
            var url=request.getRequestURI();
            if(url.endsWith("/login")) {
                filterChain.doFilter(request, response);
                return;
            }if(url.endsWith("/noExpiredInvitation")) {
                filterChain.doFilter(request, response);
                return;
            }
            else {
                postMsg.setCode(401);
                postMsg.setMsg("操作失败，请先登录");
                Message(request, response);
                return;
            }

        }
        if(user!=" "){
            filterChain.doFilter(request, response);


        }
    }


}
