package travel.tests.api.login;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import travel.data.DataJdbcUserRepository;
import travel.domain.User;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
public class LoginApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataJdbcUserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        // 添加一个用户供测试用
        userRepository.save(User.builder()
                .username("validUser")
                .password("validPass")
                .build());
    }

    @Test
    @DisplayName("登录成功应返回code 200 和 msg 登录成功")
    void login_Success() throws Exception {
        User user = User.builder()
                .username("validUser")
                .password("validPass")
                .build();

        mockMvc.perform(put("/travel_together/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("登录成功"));
    }

    @Test
    @DisplayName("登录失败：密码错误，应返回code 400 和 msg 用户名或密码错误")
    void login_WrongPassword() throws Exception {
        User user = User.builder()
                .username("validUser")
                .password("wrongPass")
                .build();

        mockMvc.perform(put("/travel_together/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk()) // 注意这里是200，因为控制器没有抛异常
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("登录失败，用户名或密码错误"));
    }

    @Test
    @DisplayName("登录失败：用户名为空，应返回code 400 和 msg 用户名不能为空")
    void login_EmptyUsername() throws Exception {
        User user = User.builder()
                .username(" ")
                .password("somePass")
                .build();

        mockMvc.perform(put("/travel_together/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("登录失败，用户名或密码不能为空"));
    }

    @Test
    @DisplayName("登录失败：用户不存在，应返回code 400 和 msg 用户名或密码错误")
    void login_NonExistentUser() throws Exception {
        User user = User.builder()
                .username("ghost")
                .password("ghostPass")
                .build();

        mockMvc.perform(put("/travel_together/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("登录失败，用户名或密码错误"));
    }
    @Test
    @DisplayName("登录失败：前后空格无效")
    void loginTrimmedFail() throws Exception {
        User loginUser = User.builder()
                .username(" validUser ")
                .password(" validPass ")
                .build();

        mockMvc.perform(put("/travel_together/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("登录失败，用户名或密码错误"));

    }
    @Test
    @DisplayName("登录失败：用户名不能以 admin 开头，应返回 code 400 和 msg")
    void login_AdminPrefixShouldFail() throws Exception {
        User user = User.builder()
                .username("adminUser")
                .password("somePass")
                .build();

        mockMvc.perform(put("/travel_together/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("不能以admin开头"));
    }

}
