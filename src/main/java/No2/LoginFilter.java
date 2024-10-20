package No2;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebFilter("/travel/invitations/*")
public class LoginFilter extends HttpFilter {
    ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain) throws IOException, ServletException {
        resp.setContentType("application/json");
        HttpSession session = req.getSession();
        String uri = req.getRequestURI();
        User user = (User) session.getAttribute("user");
        M2 m2 = new M2();
        String method = req.getMethod();
        if(uri.equals("/jwc/travel/invitations")&&"GET".equalsIgnoreCase(method)) {
            chain.doFilter(req, resp);
            return;
        }
        if(user == null||user.getUsername() ==null) {
            m2.setCode(401);
            m2.setMsg("操作失败，请先登录");
            resp.getWriter().write(mapper.writeValueAsString(m2));
            return;
        }
        chain.doFilter(req, resp);

    }
}
