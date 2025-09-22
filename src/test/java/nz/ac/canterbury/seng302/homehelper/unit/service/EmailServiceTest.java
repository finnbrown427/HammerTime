package nz.ac.canterbury.seng302.homehelper.unit.service;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.MimeMultipart;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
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

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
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


    public static final String EMAIL_1 = "Jane.Doe@example.com";
    public static final String FIRST_NAME_1 = "Jane";
    public static final String LAST_NAME_1 = "Doe";
    public static final String PASSWORD_1 = "P@ssword123";

    public static final String EMAIL_2 = "john.doe@example.com";
    public static final String FIRST_NAME_2 = "John";
    public static final String LAST_NAME_2 = "Doe";
    public static final String PASSWORD_2 = "P@ssword123";

    public static final String DIFFERENT_PASSWORD = "aA1!1111";

    private static final String USERNAME = "spikyhair";
    private static final String USERNAME1 = "spikyhair1";


    public static final Account testAccount1 = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME);
    public static final Account testAccount2 = new Account(EMAIL_2, FIRST_NAME_2, LAST_NAME_2, PASSWORD_2, USERNAME1);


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
        String recipient = "";
        String subject = "Test Subject";
        String content = "Test Content";

        doThrow(new MailException("Invalid email format") {}).when(mailSender).send(any(MimeMessage.class));

        assertThrows(AddressException.class, () -> emailService.sendEmail(recipient, subject, content));
    }

    @Test
    void sendRenovationPublicEmail_buildsAndSendsExpectedMessage() throws Exception {
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        ReflectionTestUtils.setField(emailService, "mailUsername", "no-reply@homehelper.test");

        String to = "recipient@example.com";
        String subscribedUsername = "alice";
        RenovationRecord record = new RenovationRecord("Renovation", "Desc", null, testAccount1, null);
        String streamLink = "http://example.com/streamLink";

        emailService.sendRenovationPublicEmail(to, subscribedUsername, record, streamLink);

        ArgumentCaptor<MimeMessage> sentCaptor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender, times(1)).send(sentCaptor.capture());

        MimeMessage sent = sentCaptor.getValue();

        assertThat(sent.getFrom()).isNotNull();
        assertThat(sent.getFrom()[0].toString()).contains("no-reply@homehelper.test");
        assertThat(sent.getRecipients(Message.RecipientType.TO)[0].toString()).isEqualTo(to);
        assertThat(sent.getSubject()).isEqualTo("\uD83C\uDFE1 alice has made a new renovation record public");
    }

    @Test
    void sendRenovationPublicEmail_streamLinkIsNull_doesNotIncludeLinkInContent() throws Exception {
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        ReflectionTestUtils.setField(emailService, "mailUsername", "no-reply@homehelper.test");

        String to = "recipient@example.com";
        String subscribedUsername = "alice";
        RenovationRecord record = new RenovationRecord("Renovation", "Desc", null, testAccount1, null);

        emailService.sendRenovationPublicEmail(to, subscribedUsername, record, null);

        ArgumentCaptor<MimeMessage> sentCaptor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender, times(1)).send(sentCaptor.capture());

        MimeMessage sent = sentCaptor.getValue();

        assertThat(sent.getFrom()).isNotNull();
        assertThat(sent.getFrom()[0].toString()).contains("no-reply@homehelper.test");
        assertThat(sent.getRecipients(Message.RecipientType.TO)[0].toString()).isEqualTo(to);
        assertThat(sent.getSubject()).isEqualTo("\uD83C\uDFE1 alice has made a new renovation record public");
        assertThat(sent.getContent().toString()).doesNotContain("null");
    }
}
