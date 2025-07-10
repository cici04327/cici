package travel.tests.api.DisplayAllInvitationList;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.mock.web.MockHttpSession;
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("physical")
public class InvitationListControllerTest {

    @Autowired
    private MockMvc mockMvc;



    @Test
    @DisplayName("获取所有邀请列表接口返回正确数据")
    void apiGetAllInvitationList_ShouldReturnData() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("username", "userA"); // 模拟用户已登录

        mockMvc.perform(get("/travel_together/invitation")
                        .session(session) // 加入 session
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").isNotEmpty())
                .andExpect(jsonPath("$[0].title").isNotEmpty());
    }

}
