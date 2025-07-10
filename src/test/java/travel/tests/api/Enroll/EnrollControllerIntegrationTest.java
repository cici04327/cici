package travel.tests.api.Enroll;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import travel.data.DataJdbcInvitationRepository;
import travel.data.DataJdbcParticipantRepository;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class EnrollControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataJdbcInvitationRepository invitationRepository;

    @Autowired
    private DataJdbcParticipantRepository participantRepository;

    @Test
    @DisplayName("API层：报名成功")
    void apiEnrollSuccess() throws Exception {
        String invitationId = "api-success-" + UUID.randomUUID();
        String creator = "creatorA";
        String username = "user_" + UUID.randomUUID();

        invitationRepository.insertInvitation(
                invitationId,
                "API测试",
                "描述",
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(5),
                5,
                creator,
                LocalDate.now().plusDays(1),
                null,
                0
        );

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("username", username);

        mockMvc.perform(post("/travel_together/invitation/{id}", invitationId)
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg").value("Enrolled successfully."));
    }
    @Test
    @DisplayName("报名失败：用户名为空")
    void testEmptyUsername() throws Exception {
        String invitationId = "api-emptyuser-" + UUID.randomUUID();

        invitationRepository.insertInvitation(
                invitationId,
                "空用户名测试",
                "描述",
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(5),
                5,
                "creatorX",
                LocalDate.now().plusDays(1),
                null,
                0
        );

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("username", " ");

        mockMvc.perform(post("/travel_together/invitation/" + invitationId)
                        .session(session))
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.msg").value("操作失败，请先登录"));
    }
    @Test
    @DisplayName("报名失败：未登录用户")
    void testEnrollInvitation_Fail_NotLoggedIn() throws Exception {
        String invitationId = "api-nologin-" + UUID.randomUUID();

        invitationRepository.insertInvitation(
                invitationId,
                "测试邀请",
                "描述",
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(5),
                10,
                "creator",
                LocalDate.now().plusDays(1),
                null,
                0
        );

        mockMvc.perform(post("/travel_together/invitation/" + invitationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.msg").value("操作失败，请先登录"));
    }

    @Test
    @DisplayName("报名失败：重复报名")
    void testDuplicateEnroll() throws Exception {
        String invitationId = "api-dup-" + UUID.randomUUID();
        String user = "user_dup_" + UUID.randomUUID();

        invitationRepository.insertInvitation(
                invitationId,
                "重复报名测试",
                "描述",
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3),
                5,
                "hostA",
                LocalDate.now().plusDays(1),
                null,
                0
        );

        // 先插入报名记录
        participantRepository.insertParticipant(invitationId, user);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("username", user);

        mockMvc.perform(post("/travel_together/invitation/" + invitationId)
                        .session(session))
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("报名失败，" + user + "已存在"));
    }

    @Test
    @DisplayName("报名失败：人数已满")
    void testFullEnroll() throws Exception {
        String invitationId = "api-full-" + UUID.randomUUID();

        invitationRepository.insertInvitation(
                invitationId,
                "满员测试",
                "描述",
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3),
                1,
                "hostB",
                LocalDate.now().plusDays(1),
                null,
                1 // registered = number
        );

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("username", "newUser");

        mockMvc.perform(post("/travel_together/invitation/" + invitationId)
                        .session(session))
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("报名失败，报名人数已满"));
    }

    @Test
    @DisplayName("报名失败：报名截止")
    void testEnrollDeadlinePassed() throws Exception {
        String invitationId = "api-dead-" + UUID.randomUUID();

        invitationRepository.insertInvitation(
                invitationId,
                "截止测试",
                "描述",
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(5),
                10,
                "hostC",
                LocalDate.now().minusDays(1), // deadline 过去了
                null,
                0
        );

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("username", "userLate");

        mockMvc.perform(post("/travel_together/invitation/" + invitationId)
                        .session(session))
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("报名失败，报名已截止"));
    }

    @Test
    @DisplayName("报名失败：自己报名自己的邀请")
    void testSelfEnroll() throws Exception {
        String creator = "creatorSelf_" + UUID.randomUUID();
        String invitationId = "api-self-" + UUID.randomUUID();

        invitationRepository.insertInvitation(
                invitationId,
                "自己报名测试",
                "描述",
                LocalDate.now().plusDays(3),
                LocalDate.now().plusDays(5),
                5,
                creator,
                LocalDate.now().plusDays(1),
                null,
                0
        );

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("username", creator); // same as creator

        mockMvc.perform(post("/travel_together/invitation/" + invitationId)
                        .session(session))
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("报名失败，不能报名自己创建的邀请"));
    }

    @Test
    @DisplayName("报名失败：邀请不存在")
    void testInvitationNotFound() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("username", "ghostUser");

        mockMvc.perform(post("/travel_together/invitation/nonexistent-id")
                        .session(session))
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.msg").value("报名失败，邀请函不存在"));
    }


}
