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

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class EnrollControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataJdbcInvitationRepository invitationRepository;

    @Test
    @DisplayName("API层：报名成功")
    void apiEnrollSuccess() throws Exception {
        // 使用唯一的 invitationId 和 username 避免冲突
        String invitationId = "api-inv-" + System.currentTimeMillis();
        String creator = "creatorA";
        String username = "user_" + System.currentTimeMillis(); // 确保唯一，避免重复报名

        // 插入一条新的邀请记录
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

        // 创建带有唯一用户名的 session
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("username", username);

        mockMvc.perform(post("/travel_together/invitation/{id}", invitationId)
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))

                .andExpect(jsonPath("$.msg").value("Enrolled successfully."));
    }

    @Test
    @DisplayName("API层：报名失败 - 无用户名Session")
    void apiEnrollFailNoUsername() throws Exception {
        mockMvc.perform(post("/travel_together/invitation/{id}", "invX"))
                .andExpect(status().is4xxClientError());
    }
}
