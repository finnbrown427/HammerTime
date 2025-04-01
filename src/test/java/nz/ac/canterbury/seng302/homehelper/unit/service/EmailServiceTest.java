package nz.ac.canterbury.seng302.homehelper.unit.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.AddressException;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.context.annotation.Import;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;

import jakarta.mail.internet.MimeMessage;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Import(EmailService.class)
public class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private MimeMessage mimeMessage;

    @InjectMocks
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        emailService = new EmailService(mailSender);
        mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        ReflectionTestUtils.setField(emailService, "mailUsername", "bob@example.com"); // Assume that this is a correct email address for unit testing purposes
    }

    @Test
    public void systemSendsConfirmationEmail_CorrectDetails_ConfirmationEmailSent() throws MessagingException {
        String recipient = "test@example.com";
        String confirmationCode = "abc123";

        emailService.sendConfirmationEmail(recipient, confirmationCode);

        ArgumentCaptor<MimeMessage> mimeMessageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender, times(1)).send(mimeMessageCaptor.capture());
    }

    @Test
    public void systemSendsResetPasswordEmail_CorrectDetails_ResetEmailSent() throws MessagingException {
        String recipient = "test@example.com";
        String token = "abc123";

        emailService.sendResetPasswordEmail(recipient, token);

        ArgumentCaptor<MimeMessage> mimeMessageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender, times(1)).send(mimeMessageCaptor.capture());
    }

    @Test
    public void systemSendsEmail_NoContentProvided_EmailSent() throws MessagingException {
        String recipient = "test@example.com";
        String subject = "Test Subject";
        String content = "";

        emailService.sendEmail(recipient, subject, content);

        ArgumentCaptor<MimeMessage> mimeMessageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender, times(1)).send(mimeMessageCaptor.capture());
    }

    @Test
    public void systemSendsEmail_NoSubjectProvided_EmailSent() throws MessagingException {
        String recipient = "test@example.com";
        String subject = "";
        String content = "Test Content";

        emailService.sendEmail(recipient, subject, content);

        ArgumentCaptor<MimeMessage> mimeMessageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender, times(1)).send(mimeMessageCaptor.capture());
    }

    @Test
    public void systemSendsEmail_BadEmailProvided_ThrowsException() {
        String recipient = ""; // Invalid email
        String subject = "Test Subject";
        String content = "Test Content";

        doThrow(new MailException("Invalid email format") {}).when(mailSender).send(any(MimeMessage.class));

        assertThrows(AddressException.class, () -> emailService.sendEmail(recipient, subject, content));
    }
}
