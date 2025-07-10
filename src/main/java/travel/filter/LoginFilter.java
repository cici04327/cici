package travel.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import travel.domain.PostMsg;

import java.io.IOException;
import java.util.Set;

public class LoginFilter extends HttpFilter {

    private final PostMsg postMsg = new PostMsg();

    private void writeJsonResponse(HttpServletResponse response, PostMsg msg) throws IOException {
        response.setContentType("application/json");
        var mapper = new ObjectMapper();
        response.getWriter().println(mapper.writeValueAsString(msg));
    }

    // 白名单路径：不需要登录也可访问
    private final Set<String> whitelist = Set.of(
            "/travel_together/login",
            "/travel_together/noExpiredInvitation"
    );

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String uri = request.getRequestURI();
        Object username = request.getSession().getAttribute("username");
        System.out.println("[LoginFilter] 拦截路径：" + uri + "，用户：" + username);
        // 直接放行白名单路径
        if (whitelist.contains(uri)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 用户未登录
        if (username == null || username.toString().trim().isEmpty()) {
            postMsg.setCode(401);
            postMsg.setMsg("操作失败，请先登录");
            writeJsonResponse(response, postMsg);
            return;
        }

        // 用户已登录
        filterChain.doFilter(request, response);
    }
}
