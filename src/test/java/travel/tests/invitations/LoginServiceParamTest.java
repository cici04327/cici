package travel.tests.invitations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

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

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideLoginTestData")
    @DisplayName("登录功能参数化测试")
    //定义方法，传参数
    void loginTest(String caseName, String username, String password, Integer age, int expectedCode, String expectedMsgContains) {
        User user = User.builder()
                .username(username)
                .password(password)
                .age(age)
                .build();
        //捕获业务异常
        Throwable thrown = catchThrowable(() -> loginService.login(user));
        //验证断言
        assertThat(thrown)
                .isInstanceOf(InvitationException.class)
                .hasFieldOrPropertyWithValue("code", expectedCode)
                .hasMessageContaining(expectedMsgContains);
    }

    static Stream<Arguments> provideLoginTestData() {
        return Stream.of(
                Arguments.of("用户名和密码都为空", null, null, 25, 400, "不能为空"),
                Arguments.of("用户名为空，密码为空字符串", "", "", 30, 400, "不能为空"),
                Arguments.of("登录成功", "validUsername", "correctPassword", 25, 200, "登录成功"),
                Arguments.of("用户名正确，密码错误", "validUsername", "wrongPassword", 30, 400, "用户名或密码错误"),
                Arguments.of("用户名不存在", "notExistUser", "somePass", 35, 400, "用户名或密码错误"),
                Arguments.of("用户名带空格失败", " validUsername ", "correctPassword", 25, 400, "用户名或密码错误"),
                Arguments.of("密码带空格失败", "validUsername", " correctPassword ", 25, 400, "用户名或密码错误"),
                Arguments.of("用户名以admin开头", "admin123", "password", 28, 400, "不能以admin开头"),
                Arguments.of("用户名以ADMIN开头", "ADMIN_user", "password", 28, 400, "不能以admin开头"),
                Arguments.of("合法登录（年龄=45）", "validUsername", "correctPassword", 45, 200, "登录成功"),
                Arguments.of("合法登录（年龄=20）", "validUsername", "correctPassword", 20, 200, "登录成功"),
                Arguments.of("合法登录（年龄=50）", "validUsername", "correctPassword", 50, 200, "登录成功"),
                Arguments.of("年龄为null", "validUsername", "correctPassword", null, 400, "年龄不能为空"),
                Arguments.of("年龄小于20", "validUsername", "correctPassword", 18, 400, "年龄必须在20到50之间"),
                Arguments.of("年龄大于50", "validUsername", "correctPassword", 55, 400, "年龄必须在20到50之间")
        );
    }

}
