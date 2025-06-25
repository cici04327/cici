package travel.tests.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import travel.data.DataJdbcUserRepository;
import travel.domain.User;
import travel.service.InvitationException;
import travel.service.LoginService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LoginServiceTest {

    private DataJdbcUserRepository userRepository;
    private LoginService loginService;

    @BeforeEach
    public void setUp() {
        userRepository = mock(DataJdbcUserRepository.class);
        loginService = new LoginService(userRepository);
    }

    // 注册成功测试
    @Test
    public void testRegisterSuccess() {
        User user = new User();
        user.setUsername("alice");
        user.setPassword("123456");

        // 模拟数据库中没有同名用户
        when(userRepository.findAll()).thenReturn(List.of());

        InvitationException exception = assertThrows(InvitationException.class, () -> {
            loginService.register(user);
        });

        assertEquals(200, exception.getCode());
        assertEquals("注册成功", exception.getMessage());

        verify(userRepository).save(user);
    }

    // 注册失败：用户名或密码为空
    @Test
    public void testRegisterFailEmptyUsernameOrPassword() {
        User user = new User();
        user.setUsername("");
        user.setPassword("");

        InvitationException exception = assertThrows(InvitationException.class, () -> {
            loginService.register(user);
        });

        assertEquals(400, exception.getCode());
        assertEquals("注册失败，用户名或密码不能为空", exception.getMessage());

        verify(userRepository, never()).save(any());
    }

    // 注册失败：用户名重复
    @Test
    public void testRegisterFailDuplicateUsername() {
        User existingUser = new User();
        existingUser.setUsername("bob");
        existingUser.setPassword("pass");

        when(userRepository.findAll()).thenReturn(List.of(existingUser));

        User newUser = new User();
        newUser.setUsername("bob");
        newUser.setPassword("123");

        InvitationException exception = assertThrows(InvitationException.class, () -> {
            loginService.register(newUser);
        });

        assertEquals(400, exception.getCode());
        assertEquals("用户名重复", exception.getMessage());

        verify(userRepository, never()).save(any());
    }

    // 登录成功测试
    @Test
    public void testLoginSuccess() {
        User dbUser = new User();
        dbUser.setUsername("charlie");
        dbUser.setPassword("abc123");

        when(userRepository.findAll()).thenReturn(List.of(dbUser));

        User inputUser = new User();
        inputUser.setUsername("charlie");
        inputUser.setPassword("abc123");

        InvitationException exception = assertThrows(InvitationException.class, () -> {
            loginService.login(inputUser);
        });

        assertEquals(200, exception.getCode());
        assertEquals("登录成功", exception.getMessage());
    }

    // 登录失败：用户名或密码错误
    @Test
    public void testLoginFailWrongPassword() {
        User dbUser = new User();
        dbUser.setUsername("david");
        dbUser.setPassword("pass123");

        when(userRepository.findAll()).thenReturn(List.of(dbUser));

        User inputUser = new User();
        inputUser.setUsername("david");
        inputUser.setPassword("wrongpass");

        InvitationException exception = assertThrows(InvitationException.class, () -> {
            loginService.login(inputUser);
        });

        assertEquals(400, exception.getCode());
        assertEquals("登录失败，用户名或密码错误", exception.getMessage());
    }

    // 登录失败：用户名或密码为空
    @Test
    public void testLoginFailEmptyUsernameOrPassword() {
        User user = new User();
        user.setUsername(null);
        user.setPassword(null);

        InvitationException exception = assertThrows(InvitationException.class, () -> {
            loginService.login(user);
        });

        assertEquals(400, exception.getCode());
        assertEquals("登录失败，用户名或密码不能为空", exception.getMessage());
    }
}
