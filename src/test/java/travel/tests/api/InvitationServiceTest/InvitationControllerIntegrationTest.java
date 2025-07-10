package travel.tests.api.InvitationServiceTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import travel.domain.InvitationDetail;
import travel.service.InvitationService;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.mock.web.MockHttpSession;

@SpringBootTest
@AutoConfigureMockMvc
public class InvitationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InvitationService invitationService;

    @Test
    void testGetInvitationDetail() throws Exception {
        // 构造 session 模拟用户登录
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("username", "testuser");

        InvitationDetail detail = InvitationDetail.builder()
                .id("inv123")
                .title("测试活动")
                .description("活动描述")
                .startDate(LocalDate.of(2025, 7, 10))
                .endDate(LocalDate.of(2025, 7, 12))
                .number(20)
                .registered(5)
                .deadline(LocalDate.of(2025, 7, 8))
                .build();

        when(invitationService.display("inv123")).thenReturn(List.of(detail));

        mockMvc.perform(get("/travel_together/invitation/inv123")
                        .session(session)) // 添加 session
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("inv123"))
                .andExpect(jsonPath("$[0].title").value("测试活动"))
                .andExpect(jsonPath("$[0].description").value("活动描述"))
                .andExpect(jsonPath("$[0].registered").value(5));
    }
}
