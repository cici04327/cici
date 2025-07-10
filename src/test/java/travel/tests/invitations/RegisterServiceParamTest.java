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

class RegisterServiceParamTest {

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
                org.junit.jupiter.params.provider.Arguments.of("", "", false, "不能为空"),
                org.junit.jupiter.params.provider.Arguments.of("  newUser  ", "abc123", true, "注册成功"),
                // 新增：密码前后有空格，应该去除空格后校验
                org.junit.jupiter.params.provider.Arguments.of("newUser2", "  abc123  ", true, "注册成功")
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
}