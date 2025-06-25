package travel.tests.invitations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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

    // 注册测试数据：用户名，密码，是否成功，预期消息关键字
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideUserDataForRegister() {
        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of("newUser", "abc123", true, "注册成功"),
                org.junit.jupiter.params.provider.Arguments.of("", "abc123", false, "不能为空"),
                org.junit.jupiter.params.provider.Arguments.of("newUser", "", false, "不能为空"),
                org.junit.jupiter.params.provider.Arguments.of("existingUser", "anyPass", false, "用户名重复"),
                org.junit.jupiter.params.provider.Arguments.of("", "", false, "不能为空")
        );
    }

    @ParameterizedTest
    @MethodSource("provideUserDataForRegister")
    @DisplayName("注册功能参数化测试")
    void registerTest(String username, String password, boolean shouldSucceed, String expectedMsgKeyword) {
        User user = User.builder()
                .username(username)
                .password(password)
                .build();

        Throwable thrown = catchThrowable(() -> loginService.register(user));

        if (shouldSucceed) {
            verify(userRepository).save(user);
            assertThat(thrown)
                    .isInstanceOf(InvitationException.class)
                    .hasFieldOrPropertyWithValue("code", 200)
                    .hasMessageContaining(expectedMsgKeyword);
        } else {
            verify(userRepository, never()).save(any());
            assertThat(thrown)
                    .isInstanceOf(InvitationException.class)
                    .hasFieldOrPropertyWithValue("code", 400)
                    .hasMessageContaining(expectedMsgKeyword);
        }
    }

    // 登录测试数据：用户名，密码
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideUserDataForLogin() {
        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of(null, null),
                org.junit.jupiter.params.provider.Arguments.of("", ""),
                org.junit.jupiter.params.provider.Arguments.of("   ", "   "),
                org.junit.jupiter.params.provider.Arguments.of("invalidUsername", "password"),
                org.junit.jupiter.params.provider.Arguments.of("validUsername", "wrongPassword"),
                org.junit.jupiter.params.provider.Arguments.of("validUsername", "correctPassword") // 成功案例
        );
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

}
