import com.example.dao.UserDaoImpl;
import com.example.model.User;
import com.example.service.UserService;
import com.example.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserDaoImpl userDaoMock;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userDaoMock = Mockito.mock(UserDaoImpl.class);
        userService = new UserService(userDaoMock);
    }

    @Test
    void testRegisterUser_Success() {
        User user = new User();
        user.setUsername("suhas");
        user.setEmail("suhas@gmail.com");
        user.setPasswordHash("1234");

        when(userDaoMock.existsByUsername("suhas")).thenReturn(false);
        when(userDaoMock.existsByEmail("suhas@gmail.com")).thenReturn(false);
        when(userDaoMock.createUser(any(User.class))).thenReturn(true);

        boolean result = userService.registerUser(user);

        assertTrue(result);
        verify(userDaoMock, times(1)).createUser(any(User.class));
    }

    @Test
    void testRegisterUser_FailsWhenUsernameExists() {
        User user = new User();
        user.setUsername("suhas");
        user.setEmail("suhas@gmail.com");
        user.setPasswordHash("1234");

        when(userDaoMock.existsByUsername("suhas")).thenReturn(true);

        boolean result = userService.registerUser(user);

        assertFalse(result);
        verify(userDaoMock, never()).createUser(any(User.class));
    }

    @Test
    void testLoginUser_Success() {
        User user = new User();
        user.setUserId(1);
        user.setUsername("suhas");
        user.setPasswordHash(PasswordUtil.hash("1234"));

        when(userDaoMock.findByUsername("suhas")).thenReturn(Optional.of(user));

        Optional<User> result = userService.loginUser("suhas", "1234");

        assertTrue(result.isPresent());
        assertEquals("suhas", result.get().getUsername());
    }

    @Test
    void testLoginUser_InvalidPassword() {
        User user = new User();
        user.setUserId(1);
        user.setUsername("suhas");
        user.setPasswordHash(PasswordUtil.hash("abcd"));

        when(userDaoMock.findByUsername("suhas")).thenReturn(Optional.of(user));

        Optional<User> result = userService.loginUser("suhas", "wrongpass");

        assertTrue(result.isEmpty());
    }

    @Test
    void testLoginUser_UserNotFound() {
        when(userDaoMock.findByUsername("unknown")).thenReturn(Optional.empty());

        Optional<User> result = userService.loginUser("unknown", "1234");

        assertTrue(result.isEmpty());
    }
}