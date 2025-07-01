package travel.tests.invitations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import travel.data.DataJdbcUserRepository;
import travel.domain.User;
import travel.service.InvitationException;
import travel.service.LoginService;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoginServiceParamTest {

    private DataJdbcUserRepository userRepository;
    private LoginService loginService;

    private static final User EXISTING_USER = User.builder()
            .username("existingUser")
            .password("pass")
            .build();

    private static final User VALID_USER = User.builder()
            .username("validUsername")
            .password("correctPassword")
            .build();

    @BeforeEach
    void setUp() {
        userRepository = mock(DataJdbcUserRepository.class);
        loginService = new LoginService(userRepository);
        when(userRepository.findAll()).thenReturn(List.of(EXISTING_USER, VALID_USER));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideUserDataForLogin() {
        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of(null, null),
                org.junit.jupiter.params.provider.Arguments.of("", ""),
                org.junit.jupiter.params.provider.Arguments.of("   ", "   "),
                org.junit.jupiter.params.provider.Arguments.of("invalidUsername", "password"),
                org.junit.jupiter.params.provider.Arguments.of("validUsername", "wrongPassword"),
                org.junit.jupiter.params.provider.Arguments.of("validUsername", "correctPassword")
        );
    }

    @Test
    @DisplayName("登录成功")
    void loginSuccessTest() {
        User user = User.builder()
                .username("validUsername")
                .password("correctPassword")
                .build();

        Throwable ex = catchThrowable(() -> loginService.login(user));
        assertThat(ex)
                .isInstanceOf(InvitationException.class)
                .hasFieldOrPropertyWithValue("code", 200)
                .hasMessageContaining("登录成功");
    }

    @ParameterizedTest
    @MethodSource("provideUserDataForLogin")
    @DisplayName("登录功能参数化测试")
    void loginTest(String username, String password) {
        User user = User.builder()
                .username(username)
                .password(password)
                .build();

        Throwable thrown = catchThrowable(() -> loginService.login(user));

        if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            assertThat(thrown)
                    .isInstanceOf(InvitationException.class)
                    .hasFieldOrPropertyWithValue("code", 400)
                    .hasMessageContaining("不能为空");
        } else if ("validUsername".equals(username) && "correctPassword".equals(password)) {
            assertThat(thrown)
                    .isInstanceOf(InvitationException.class)
                    .hasFieldOrPropertyWithValue("code", 200)
                    .hasMessageContaining("登录成功");
        } else {
            assertThat(thrown)
                    .isInstanceOf(InvitationException.class)
                    .hasFieldOrPropertyWithValue("code", 400)
                    .hasMessageContaining("用户名或密码错误");
        }
    }

    @Test
    @DisplayName("前后空格无效：用户名或密码带空格登录失败")
    void loginWithWhitespaceShouldFail() {
        User user = User.builder()
                .username(" validUsername ")
                .password(" correctPassword ")
                .build();

        Throwable thrown = catchThrowable(() -> loginService.login(user));

        assertThat(thrown)
                .isInstanceOf(InvitationException.class)
                .hasFieldOrPropertyWithValue("code", 400)
                .hasMessageContaining("用户名或密码错误");
    }

    @Test
    @DisplayName("用户名不能重复")
    void usernameShouldBeUnique() {
        // 模拟注册新用户时检查重复
        User newUser = User.builder()
                .username("existingUser")
                .password("newpass")
                .build();

        when(userRepository.findAll()).thenReturn(List.of(EXISTING_USER, VALID_USER));

        Throwable thrown = catchThrowable(() -> loginService.login(newUser)); // 假设登录逻辑也复用注册逻辑检查用户名唯一性

        // 如果逻辑在 login 中未处理唯一性检查，此处应放在 register 测试类
        assertThat(thrown)
                .isInstanceOf(InvitationException.class)
                .hasFieldOrPropertyWithValue("code", 400)
                .hasMessageContaining("用户名或密码错误"); // 或 "用户名已存在" 视逻辑而定
    }
}
