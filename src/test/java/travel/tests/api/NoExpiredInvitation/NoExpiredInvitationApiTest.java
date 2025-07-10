package travel.tests.api.NoExpiredInvitation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class NoExpiredInvitationApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @Test
    @DisplayName("未登录用户可查看未过期邀请函列表（只含ID、标题、创建日期、报名率）")
    void testNoExpiredInvitationList_ShouldSucceed() throws Exception {
        var result = mockMvc.perform(get("/travel_together/noExpiredInvitation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andReturn();

        // 获取返回 JSON 字符串
        String responseJson = result.getResponse().getContentAsString();
        JsonNode root = mapper.readTree(responseJson);

        assertThat(root.isArray()).isTrue();

        // 若有数据，校验字段只包含 id/title/createDate/percent
        if (root.size() > 0) {
            JsonNode item = root.get(0);
            assertThat(item.has("id")).isTrue();
            assertThat(item.has("title")).isTrue();
            assertThat(item.has("createDate")).isTrue();
            assertThat(item.has("percent")).isTrue();

            // 不应包含多余字段，如 description、deadline、creator 等
            assertThat(item.has("description")).isFalse();
            assertThat(item.has("creator")).isFalse();
        }
    }
}
