import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.MimeMessage;
import com.example.config.EmailConfig;
import com.example.dao.ResetPasswordDaoImpl;
import com.example.model.ResetPassword;
import com.example.model.User;
import com.example.service.ResetPasswordService;
import com.example.util.OTPUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ResetPasswordServiceTest {

    private ResetPasswordDaoImpl resetPasswordDaoMock;
    private ResetPasswordService resetPasswordService;

    @BeforeEach
    void setUp() throws Exception {
        resetPasswordDaoMock = mock(ResetPasswordDaoImpl.class);
        resetPasswordService = new ResetPasswordService();

        // Inject mocked DAO into service using reflection
        var field = ResetPasswordService.class.getDeclaredField("resetPasswordDao");
        field.setAccessible(true);
        field.set(resetPasswordService, resetPasswordDaoMock);

        // Similarly inject a mocked UserService if needed or use a real instance
    }

    @Test
    void testRequestPasswordReset_NewToken_CreatesSuccessfully() throws NoSuchFieldException, IllegalAccessException {
        String email = "test@example.com";

        when(resetPasswordDaoMock.findByEmail(email)).thenReturn(Optional.empty());
        when(resetPasswordDaoMock.createResetPasswordRequest(any(ResetPassword.class))).thenReturn(true);

        // Mock UserService existence check
        var userServiceField = ResetPasswordService.class.getDeclaredField("userService");
        userServiceField.setAccessible(true);
        var userServiceMock = mock(com.example.service.UserService.class);
        when(userServiceMock.emailExists(email)).thenReturn(true);
        userServiceField.set(resetPasswordService, userServiceMock);

        boolean result = resetPasswordService.requestPasswordReset(email);

        assertTrue(result);
        verify(resetPasswordDaoMock).createResetPasswordRequest(any(ResetPassword.class));
    }

    @Test
    void testSendOtpEmail_Success() {
        try (MockedStatic<OTPUtil> otpStatic = Mockito.mockStatic(OTPUtil.class);
             MockedStatic<EmailConfig> emailConfigStatic = Mockito.mockStatic(EmailConfig.class);
             MockedStatic<Transport> transportStatic = Mockito.mockStatic(Transport.class)) {

            otpStatic.when(() -> OTPUtil.generateOTP(6)).thenReturn("123456");
            emailConfigStatic.when(EmailConfig::getEmailSession).thenReturn(Session.getInstance(System.getProperties()));
            emailConfigStatic.when(EmailConfig::getSenderEmail).thenReturn("no-reply@socialverse.com");

            when(resetPasswordDaoMock.findByEmail(anyString())).thenReturn(Optional.empty());
            when(resetPasswordDaoMock.createResetPasswordRequest(any(ResetPassword.class))).thenReturn(true);

            boolean result = resetPasswordService.sendOtpEmail("test@example.com");

            assertTrue(result);
            verify(resetPasswordDaoMock).createResetPasswordRequest(any(ResetPassword.class));
            transportStatic.verify(() -> Transport.send(any(MimeMessage.class)), times(1));
        } catch (Exception e) {
            fail("Exception in testSendOtpEmail_Success: " + e.getMessage());
        }
    }

    @Test
    void testVerifyOtp_ValidOtp_ReturnsTrue() {
        String email = "test@example.com";
        String otp = "654321";

        ResetPassword rp = new ResetPassword(email, otp, System.currentTimeMillis() + 60000);
        when(resetPasswordDaoMock.findByEmail(email)).thenReturn(Optional.of(rp));

        boolean verified = resetPasswordService.verifyOtp(email, otp);

        assertTrue(verified);
    }

    @Test
    void testVerifyOtp_ExpiredOtp_ReturnsFalse() {
        String email = "test@example.com";
        String otp = "654321";

        ResetPassword rp = new ResetPassword(email, otp, System.currentTimeMillis() - 1000);
        when(resetPasswordDaoMock.findByEmail(email)).thenReturn(Optional.of(rp));

        boolean verified = resetPasswordService.verifyOtp(email, otp);

        assertFalse(verified);
    }

    @Test
    void testResetPassword_Success() throws Exception {
        String email = "test@example.com";
        String otp = "123456";
        String newPassword = "newPass";

        ResetPassword rp = new ResetPassword(email, otp, System.currentTimeMillis() + 60000);
        when(resetPasswordDaoMock.findByEmail(email)).thenReturn(Optional.of(rp));

        User user = new User();
        user.setUserId(1);

        var userServiceField = ResetPasswordService.class.getDeclaredField("userService");
        userServiceField.setAccessible(true);
        var userServiceMock = mock(com.example.service.UserService.class);

        when(userServiceMock.findByUsername(email)).thenReturn(Optional.of(user));
        when(userServiceMock.hashPassword(newPassword)).thenReturn("hashedPassword");
        when(userServiceMock.updatePassword(user.getUserId(), "hashedPassword")).thenReturn(true);

        userServiceField.set(resetPasswordService, userServiceMock);

        boolean changed = resetPasswordService.resetPassword(email, otp, newPassword);

        assertTrue(changed);
        verify(resetPasswordDaoMock).deleteResetPasswordRequest(rp.getId());
    }
}