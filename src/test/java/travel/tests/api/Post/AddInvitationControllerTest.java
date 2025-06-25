package travel.tests.api.Post;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("physical")
public class AddInvitationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private String createRequest(String title, LocalDate startDate, LocalDate endDate, LocalDate deadline, int number) {
        return """
                {
                    "title": "%s",
                    "description": "测试描述",
                    "startDate": "%s",
                    "endDate": "%s",
                    "deadline": "%s",
                    "number": %d
                }
                """.formatted(title, startDate, endDate, deadline, number);
    }

    private MockHttpSession createSessionWithUsername(String username) {
        MockHttpSession session = new MockHttpSession();
        if (username != null && !username.isEmpty()) {
            session.setAttribute("username", username);
        }
        return session;
    }

    private void performAddInvitationTest(String username,
                                          String title,
                                          LocalDate startDate,
                                          LocalDate endDate,
                                          LocalDate deadline,
                                          int number,
                                          int expectedCode,
                                          String expectedMsg) throws Exception {
        MockHttpSession session = createSessionWithUsername(username);

        String requestBody = createRequest(title, startDate, endDate, deadline, number);

        mockMvc.perform(post("/travel_together/invitation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(expectedCode))
                .andExpect(jsonPath("$.msg").value(expectedMsg));
    }

    @Test
    @DisplayName(" 成功发布邀请")
    void apiAddInvitation_Success() throws Exception {
        performAddInvitationTest(
                "apiUserSuccess",
                "有效标题",
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(1),
                5,
                200,
                "发布成功"
        );
    }

    @Test
    @DisplayName(" 发布失败：标题为空")
    void apiAddInvitation_EmptyTitle() throws Exception {
        performAddInvitationTest(
                "apiUserEmptyTitle",
                " ",
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(1),
                5,
                400,
                "标题不能为空或仅为空格"
        );
    }

    @Test
    @DisplayName(" 发布失败：报名截止日期晚于开始日期")
    void apiAddInvitation_DeadlineAfterStart() throws Exception {
        performAddInvitationTest(
                "apiUserDeadlineAfterStart",
                "错误日期测试",
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(3),
                5,
                400,
                "发布失败，报名截止日期不能晚于开始日期"
        );
    }

    @Test
    @DisplayName(" 发布失败：报名人数为0")
    void apiAddInvitation_NumberZero() throws Exception {
        performAddInvitationTest(
                "apiUserNumberZero",
                "报名人数0测试",
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(1),
                0,
                400,
                "报名人数必须大于0"
        );
    }

    @Test
    @DisplayName(" 发布失败：用户名为空")
    void apiAddInvitation_EmptyUsername() throws Exception {
        performAddInvitationTest(
                null, // 模拟无用户名
                "有效标题",
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(1),
                5,
                400,
                "用户名不能为空"
        );
    }
}
