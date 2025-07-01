package travel.tests.api.login;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import travel.data.DataJdbcUserRepository;
import travel.domain.User;
import travel.service.InvitationException;
import travel.service.LoginService;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class LoginServiceIntegrationTest {

    @Autowired
    private LoginService loginService;

    @Autowired
    private DataJdbcUserRepository userRepository;

    @BeforeEach
    void setup() {
        // 预置两个用户
        userRepository.save(User.builder().username("existingUser").password("pass").build());
        userRepository.save(User.builder().username("validUsername").password("correctPassword").build());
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

    @Test
    @DisplayName("用户名或密码为空")
    void loginEmptyCredentials() {
        User user = User.builder().username(" ").password(" ").build();

        Throwable thrown = catchThrowable(() -> loginService.login(user));

        assertThat(thrown)
                .isInstanceOf(InvitationException.class)
                .hasFieldOrPropertyWithValue("code", 400)
                .hasMessageContaining("不能为空");
    }

    @Test
    @DisplayName("用户名密码错误")
    void loginWithWrongPassword() {
        User user = User.builder().username("validUsername").password("wrongPassword").build();

        Throwable thrown = catchThrowable(() -> loginService.login(user));

        assertThat(thrown)
                .isInstanceOf(InvitationException.class)
                .hasFieldOrPropertyWithValue("code", 400)
                .hasMessageContaining("用户名或密码错误");
    }

    @Test
    @DisplayName("前后空格无效")
    void loginWithWhitespace() {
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
    @DisplayName("登录用户不存在")
    void loginUserNotFound() {
        User user = User.builder().username("ghost").password("ghostpass").build();

        Throwable thrown = catchThrowable(() -> loginService.login(user));

        assertThat(thrown)
                .isInstanceOf(InvitationException.class)
                .hasFieldOrPropertyWithValue("code", 400)
                .hasMessageContaining("用户名或密码错误");
    }
    @Test
    @DisplayName("用户名重复登录不影响正常验证")
    void loginWithDuplicateUsernamesShouldStillSucceed() {
        // 假设存在两个同名用户，测试行为是否一致
        userRepository.save(User.builder().username("duplicateUser").password("pass1").build());
        userRepository.save(User.builder().username("duplicateUser").password("pass2").build());

        // 登录用户名和第一个用户匹配
        User user = User.builder().username("duplicateUser").password("pass1").build();

        Throwable thrown = catchThrowable(() -> loginService.login(user));

        // 正常流程只匹配第一个成功即可
        assertThat(thrown)
                .isInstanceOf(InvitationException.class)
                .hasFieldOrPropertyWithValue("code", 200)
                .hasMessageContaining("登录成功");
    }

}
