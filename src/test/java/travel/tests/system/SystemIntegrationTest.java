package travel.tests.system;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import travel.domain.Invitation;
import travel.domain.User;
import java.util.UUID;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class SystemIntegrationTest {

    @Autowired
    private WebApplicationContext wac;

    private MockMvc mockMvc;
    private ObjectMapper mapper;

    private MockHttpSession session;
    private String createInvitation(String title) throws Exception {
        return createInvitation(title, LocalDate.now().plusDays(5), 10);
    }

    private String createInvitation(String title, int number) throws Exception {
        return createInvitation(title, LocalDate.now().plusDays(5), number);
    }

    private String createInvitation(String title, LocalDate deadline) throws Exception {
        return createInvitation(title, deadline, 10);
    }

    private String createInvitation(String title, LocalDate deadline, int number) throws Exception {

        Invitation invitation = Invitation.builder()
                .title(title)
                .description("测试描述")
                .startDate(LocalDate.now().plusDays(6))
                .endDate(LocalDate.now().plusDays(10))
                .number(number)
                .deadline(deadline)
                .creator("张三")
                .build();

        String json = mapper.writeValueAsString(invitation);

        var result = mockMvc.perform(post("/travel_together/invitation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();

        // 返回 ID（可根据返回结构调整）
        String responseJson = result.getResponse().getContentAsString();
        JsonNode root = mapper.readTree(responseJson);
        return root.path("data").asText(); //  提取 invitation id // 若 ID 是后端生成，则需从数据库或后续 API 获取
    }

    private MockHttpSession loginAs(String username, String password) throws Exception {
        String loginJson = String.format("""
            {"username":"%s","password":"%s"}
            """, username, password);

        var result = mockMvc.perform(put("/travel_together/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        System.out.println("登录后 session username = " + session.getAttribute("username"));

        return session;
    }


    @BeforeEach
    void setup() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
        mapper = new ObjectMapper();

        // 模拟登录，保存 session 以便后续请求复用登录状态
        String loginJson = """
                {"username":"张三","password":"123456"}
                """;

        var result = mockMvc.perform(put("/travel_together/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andReturn();

        session = (MockHttpSession) result.getRequest().getSession(false);
        assertThat(session).isNotNull();
    }

    @Test
    @DisplayName("登陆成功")
    void testLogin_Success() throws Exception {
        String loginJson = """
                {"username":"张三","password":"123456"}
                """;

        mockMvc.perform(put("/travel_together/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("空用户名登陆失败")
    void testLogin_Fail_EmptyUsername() throws Exception {
        String loginJson = """
                {"username":"","password":"abcdef"}
                """;

        mockMvc.perform(put("/travel_together/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("登录失败，用户名或密码不能为空"));
    }


    @Test
    @DisplayName("空密码登录失败")
    void testLogin_Fail_EmptyPassWord() throws Exception {
        String loginJson = """
                {"username":"张三","password":""}
                """;

        mockMvc.perform(put("/travel_together/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("登录失败，用户名或密码不能为空"));
    }

    @Test
    @DisplayName("成功发布邀请函")
    void testPublishInvitation_Success() throws Exception {
        Invitation invitation = new Invitation();
        invitation.setTitle("国庆节九寨沟七日游");
        invitation.setDescription("九寨沟是世界自然遗产...");
        invitation.setStartDate(LocalDate.now().plusDays(5));
        invitation.setEndDate(LocalDate.now().plusDays(10));
        invitation.setNumber(10);
        invitation.setDeadline(LocalDate.now().plusDays(3));

        String json = mapper.writeValueAsString(invitation);

        mockMvc.perform(post("/travel_together/invitation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .session(session))  // 带上登录session
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("发布成功"));

    }
    @Test
    @DisplayName("查看邀请函详情")
    void testViewInvitationList_Success() throws Exception {
        Invitation invitation = new Invitation();
        invitation.setTitle("国庆节九寨沟七日游");
        invitation.setDescription("九寨沟是世界自然遗产...");
        invitation.setStartDate(LocalDate.now().plusDays(5));
        invitation.setEndDate(LocalDate.now().plusDays(10));
        invitation.setNumber(10);
        invitation.setDeadline(LocalDate.now().plusDays(3));

      // 直接设置用户名
        invitation.setUser("张三");

        String json = mapper.writeValueAsString(invitation);

        mockMvc.perform(post("/travel_together/invitation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .session(session))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(get("/travel_together/invitation").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThan(0)))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].title").exists());
    }


    @Test
    @DisplayName("发布空标题的邀请函失败")
    void testPublishInvitation_Fail_EmptyTitle() throws Exception {
        Invitation invitation = new Invitation();
        invitation.setTitle("  ");  // 空白标题
        invitation.setDescription("描述");
        invitation.setStartDate(LocalDate.now().plusDays(5));
        invitation.setEndDate(LocalDate.now().plusDays(10));
        invitation.setNumber(10);
        invitation.setDeadline(LocalDate.now().plusDays(3));

        String json = mapper.writeValueAsString(invitation);

        mockMvc.perform(post("/travel_together/invitation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("标题不能为空或仅为空格"));
    }

    @Test
    @DisplayName("未登录发布邀请函")
    void testPublishInvitation_Fail_NotLoggedIn() throws Exception {
        Invitation invitation = new Invitation();
        invitation.setTitle("国庆节九寨沟七日游");
        invitation.setDescription("描述");
        invitation.setStartDate(LocalDate.now().plusDays(5));
        invitation.setEndDate(LocalDate.now().plusDays(10));
        invitation.setNumber(10);
        invitation.setDeadline(LocalDate.now().plusDays(3));

        String json = mapper.writeValueAsString(invitation);

        mockMvc.perform(post("/travel_together/invitation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                // 不带session，模拟未登录
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("用户名不能为空"));
    }
    @Test
    @DisplayName("报名邀请函")
    void testEnrollInvitation_Success() throws Exception {
        // 登录发布用户
        MockHttpSession publisherSession = loginAs("张三", "123456");

        String invitationId = UUID.randomUUID().toString();
        Invitation invitation = Invitation.builder()
                .id(invitationId)
                .title("系统测试报名成功")
                .description("测试描述")
                .startDate(LocalDate.of(2025, 7, 10))
                .endDate(LocalDate.of(2025, 7, 15))
                .deadline(LocalDate.of(2025, 7, 9))
                .number(10)
                .build();

        String invitationJson = mapper.writeValueAsString(invitation);

        // 发布邀请（张三）
        mockMvc.perform(post("/travel_together/invitation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invitationJson)
                        .session(publisherSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("发布成功"));

        // 登录报名用户
        MockHttpSession enrollSession = loginAs("李四", "123456");

        // 报名邀请（李四报名张三的邀请）
        mockMvc.perform(post("/travel_together/invitation/" + invitationId)
                        .session(enrollSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("Enrolled successfully."));
    }


    @Test
    @DisplayName("报名已截止")
    void testEnrollInvitation_Fail_DeadlinePassed() throws Exception {
        // 发布邀请用户张三
        MockHttpSession publisherSession = loginAs("张三", "123456");
        assertThat(publisherSession.getAttribute("username")).isEqualTo("张三");

        // 创建报名截止日期已过的邀请
        String invitationId = UUID.randomUUID().toString();
        Invitation invitation = Invitation.builder()
                .id(invitationId)
                .title("报名截止测试")
                .description("报名截止测试描述")
                .startDate(LocalDate.now().plusDays(5))
                .endDate(LocalDate.now().plusDays(10))
                .deadline(LocalDate.now().minusDays(1))  // 报名截止已过
                .number(10)
                .build();
        String invitationJson = mapper.writeValueAsString(invitation);

        // 发布邀请（张三）
        mockMvc.perform(post("/travel_together/invitation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invitationJson)
                        .session(publisherSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 报名用户换成李四，非发布者，测试报名截止失败
        MockHttpSession enrollSession = loginAs("李四", "123456");

        mockMvc.perform(post("/travel_together/invitation/" + invitationId)
                        .session(enrollSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("报名失败，报名已截止"));
    }

    @Test
    @DisplayName("报名失败：人数已满")
    void testEnrollInvitation_Fail_NumberFull() throws Exception {
        // 登录发布者张三
        MockHttpSession publisherSession = loginAs("张三", "123456");

        // 使用固定 ID，避免 UUID 带来的不确定性
        String invitationId = UUID.randomUUID().toString();

        // 构造邀请对象（人数限制为 1）
        Invitation invitation = Invitation.builder()
                .id(invitationId)
                .title("人数已满测试")
                .description("人数已满测试描述")
                .startDate(LocalDate.of(2025, 7, 10))
                .endDate(LocalDate.of(2025, 7, 15))
                .deadline(LocalDate.of(2025, 7, 9))
                .number(1)
                .creator("张三")
                .build();

        String invitationJson = mapper.writeValueAsString(invitation);

        // 张三发布邀请
        mockMvc.perform(post("/travel_together/invitation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invitationJson)
                        .session(publisherSession))
                 .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("发布成功"));

        // 李四报名成功，占满名额
        MockHttpSession otherSession = loginAs("李四", "123456");
        mockMvc.perform(post("/travel_together/invitation/" + invitationId)
                        .session(otherSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("Enrolled successfully."));


        // 王五尝试报名，失败（人数已满）
        MockHttpSession thirdSession = loginAs("王五", "123456");
        mockMvc.perform(post("/travel_together/invitation/" + invitationId)
                        .session(thirdSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("报名失败，报名人数已满"));

    }

    @Test
    @DisplayName("创建者报名自己的邀请")
    void testEnrollInvitation_Fail_EnrollOwnInvitation() throws Exception {
        MockHttpSession publisherSession = loginAs("张三", "123456");
        assertThat(publisherSession.getAttribute("username")).isEqualTo("张三");

        // 创建邀请，发布者为张三
        String invitationId = UUID.randomUUID().toString();
        Invitation invitation = Invitation.builder()
                .id(invitationId)
                .title("自己创建报名测试")
                .description("自己创建报名测试描述")
                .startDate(LocalDate.now().plusDays(5))
                .endDate(LocalDate.now().plusDays(10))
                .deadline(LocalDate.now().plusDays(3))
                .number(10)
                .creator("张三")
                .build();
        String invitationJson = mapper.writeValueAsString(invitation);

        // 发布邀请
        mockMvc.perform(post("/travel_together/invitation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invitationJson)
                        .session(publisherSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 张三自己报名自己创建的邀请，应该失败
        mockMvc.perform(post("/travel_together/invitation/" + invitationId)
                        .session(publisherSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("报名失败，不能报名自己创建的邀请"));
    }


    @Test
    @DisplayName("用户名重复报名失败")
    void testEnrollInvitation_Fail_DuplicateUsername() throws Exception {
        MockHttpSession publisherSession = loginAs("张三", "123456");
        assertThat(publisherSession.getAttribute("username")).isEqualTo("张三");

        // 创建邀请
        String invitationId = UUID.randomUUID().toString();
        Invitation invitation = Invitation.builder()
                .id(invitationId)
                .title("用户名重复测试")
                .description("用户名重复测试描述")
                .startDate(LocalDate.now().plusDays(5))
                .endDate(LocalDate.now().plusDays(10))
                .deadline(LocalDate.now().plusDays(3))
                .number(10)
                .creator("张三")
                .build();
        String invitationJson = mapper.writeValueAsString(invitation);

        // 发布邀请
        mockMvc.perform(post("/travel_together/invitation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invitationJson)
                        .session(publisherSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 另一个用户李四报名成功
        MockHttpSession otherSession = loginAs("李四", "123456");
        mockMvc.perform(post("/travel_together/invitation/" + invitationId)
                        .session(otherSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 再用李四重复报名，应该失败
        mockMvc.perform(post("/travel_together/invitation/" + invitationId)
                        .session(otherSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("报名失败，李四已存在"));
    }

    @Test
    @DisplayName("报名失败：未登录")
    void testEnrollInvitation_Fail_NotLoggedIn() throws Exception {
        // 发布者张三登录并发布一个邀请函
        MockHttpSession publisherSession = loginAs("张三", "123456");

        Invitation invitation = Invitation.builder()
                .id(UUID.randomUUID().toString())
                .title("未登录测试")
                .description("测试描述")
                .startDate(LocalDate.now().plusDays(5))
                .endDate(LocalDate.now().plusDays(10))
                .deadline(LocalDate.now().plusDays(3))
                .number(5)
                .user("张三")
                .creator("张三")
                .build();

        String invitationJson = mapper.writeValueAsString(invitation);

        // 张三发布邀请
        mockMvc.perform(post("/travel_together/invitation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invitationJson)
                        .session(publisherSession))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // 未登录用户尝试报名该邀请，期望 401
        mockMvc.perform(post("/travel_together/invitation/" + invitation.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.msg").value("操作失败：请先登录"));
    }
    @Test
    @DisplayName("过滤器拦截：未登录访问受保护资源返回401")
    void testUnauthenticatedAccessBlocked() throws Exception {
        mockMvc.perform(get("/travel_together/invitation"))
                .andDo(print()) // 打印响应，调试用
                .andExpect(status().isOk()) // HTTP 状态码是 200
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.msg").value("操作失败，请先登录"));
    }

    @Test
    @DisplayName("过滤器放行：已登录访问受保护资源成功")
    void testAuthenticatedAccessAllowed() throws Exception {
        MockHttpSession session = loginAs("张三", "123456");

        mockMvc.perform(get("/travel_together/invitation")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("过滤器白名单：/login 放行")
    void testWhitelist_LoginAllowed() throws Exception {
        String loginJson = """
        {"username":"张三","password":"123456"}
        """;

        mockMvc.perform(put("/travel_together/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("过滤器白名单：/noExpiredInvitation 放行")
    void testWhitelist_NoExpiredInvitationAllowed() throws Exception {
        mockMvc.perform(get("/travel_together/noExpiredInvitation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThan(0)));
    }
    @Test
    @DisplayName("发布邀请未登录访问被拦截，返回400")
    void testPublishInvitation_UnauthenticatedBlocked() throws Exception {
        Invitation invitation = Invitation.builder()
                .title("测试邀请")
                .description("测试描述")
                .startDate(LocalDate.now().plusDays(5))
                .endDate(LocalDate.now().plusDays(10))
                .deadline(LocalDate.now().plusDays(3))
                .number(10)
                .build();

        String json = mapper.writeValueAsString(invitation);

        mockMvc.perform(post("/travel_together/invitation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("用户名不能为空"));
    }

    @Test
    @DisplayName("查看邀请列表未登录访问被拦截，返回401")
    void testViewInvitationList_UnauthenticatedBlocked() throws Exception {
        mockMvc.perform(get("/travel_together/invitation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.msg").value("操作失败，请先登录"));
    }


}
