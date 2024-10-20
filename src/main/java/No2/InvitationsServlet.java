package No2;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.Getter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/travel/invitations")
public class InvitationsServlet extends HttpServlet {
    @Getter
    private static final List<Invitations> invitations = new ArrayList<>();
    List<ViewInvitation> viewInvitations = new ArrayList<>();
    List<NotLoginInvitation> notLoginInvitations = new ArrayList<>();
    ObjectMapper mapper = new ObjectMapper();
    OK ok = new OK();
    M2 m2 = new M2();

    public static List<Invitations> getInvitations() {
        return List.of();
    }

    @Override
    public void init() throws ServletException {
        Invitations invitation = new Invitations();
        invitation.setId(1);
        invitation.setTitle("国庆节九寨沟七日游");
        invitation.setDescription("九寨沟是我国自然遗产");
        invitation.setStartDate(LocalDate.parse("2025-10-01"));
        invitation.setEndDate(LocalDate.parse("2025-10-07"));
        invitation.setDeadLine(LocalDate.parse("2025-10-01"));
        invitation.setCreateDate(LocalDate.parse("2025-10-30"));
        invitation.setUser("张三");
        invitation.setRegistered(8);
        invitation.setNumber(10);
        invitations.add(invitation);
    }
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        viewInvitations.clear();
        notLoginInvitations.clear();
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");
        for(Invitations invitation : invitations) {
            ViewInvitation viewInvitation = new ViewInvitation();
            NotLoginInvitation notLoginInvitation = new NotLoginInvitation();
            viewInvitation.setId(invitation.getId());
            viewInvitation.setTitle(invitation.getTitle());
            viewInvitation.setCreatDate(invitation.getCreateDate());
            viewInvitation.setUser(invitation.getUser());
            double percent = (1.0*invitation.getNumber()/invitation.getNumber())*100;
            viewInvitation.setPercent(String.format("%.0f",percent));
            if(invitation.getDeadLine().isAfter(LocalDate.now())&&invitation.getRegistered()!= invitation.getNumber()) {
                notLoginInvitation.setId(invitation.getId());
                notLoginInvitation.setTitle(invitation.getTitle());
                notLoginInvitation.setCreatDate(invitation.getCreateDate());
                notLoginInvitation.setPercent(String.format("%.0f",percent));
                notLoginInvitations.add(notLoginInvitation);
            }
            viewInvitations.add(viewInvitation);
        }
        if(user == null||user.getUsername() == null) {
            resp.getWriter().println(mapper.writeValueAsString(viewInvitations));
        }else{
            resp.getWriter().println(mapper.writeValueAsString(viewInvitations));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        Invitations invitationsmapper = mapper.readValue(req.getReader(), Invitations.class);
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");
        if(invitationsmapper.getStartDate().isAfter(invitationsmapper.getEndDate())) {
            m2.setCode(400);
            m2.setMsg("发布失败，开始日期不能晚于结束日期");
            resp.getWriter().println(mapper.writeValueAsString(m2));
            return;
        }
        if(invitationsmapper.getStartDate().isBefore(LocalDate.now())) {
            m2.setCode(400);
            m2.setMsg("发布失败，开始日期不能早于当前日期");
            resp.getWriter().println(mapper.writeValueAsString(m2));
            return;
        }
        invitationsmapper.setId(invitations.size()+1);
        invitationsmapper.setCreateDate(LocalDate.now());
        invitationsmapper.setUser(user.getUsername());
        invitationsmapper.setRegistered(8);
        invitations.add(invitationsmapper);
        ok.setCode(200);
        ok.setDate("OK");
        resp.getWriter().println(mapper.writeValueAsString(ok));
    }
}
