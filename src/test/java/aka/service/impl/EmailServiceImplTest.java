package aka.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(emailService, "fromEmail", "noreply@akaschool.edu.vn");
    }

    @Test
    @DisplayName("sendPasswordResetEmail() tạo MimeMessage đúng người nhận, tiêu đề và gửi qua mailSender")
    void sendPasswordResetEmail_sendsMimeMessage() throws Exception {
        MimeMessage mimeMessage = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        emailService.sendPasswordResetEmail("teacher@aka.edu.vn", "http://localhost:8080/reset?token=abc");

        verify(mailSender).send(mimeMessage);
        assertEquals("[AKA School Manager] Yêu cầu đặt lại mật khẩu tài khoản", mimeMessage.getSubject());
        assertEquals("teacher@aka.edu.vn", mimeMessage.getAllRecipients()[0].toString());
    }

    @Test
    @DisplayName("sendPasswordResetEmail() ném RuntimeException khi tạo/gửi email bị lỗi")
    void sendPasswordResetEmail_invalidRecipient_throwsRuntimeException() {
        MimeMessage mimeMessage = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> emailService.sendPasswordResetEmail("invalid email with spaces", "http://localhost/reset"));

        assertTrue(ex.getMessage().contains("Gửi email thất bại"));
    }
}
