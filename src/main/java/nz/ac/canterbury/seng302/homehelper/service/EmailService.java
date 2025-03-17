package nz.ac.canterbury.seng302.homehelper.service;

import io.github.cdimascio.dotenv.Dotenv;
import jakarta.mail.AuthenticationFailedException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import nz.ac.canterbury.seng302.homehelper.controller.RegisterPageController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * Service we will use to send the confirmation codes via email
 */
@Service
public class EmailService {
    private final JavaMailSender mailSender;
    private final Dotenv dotenv;
    Logger logger = LoggerFactory.getLogger(EmailService.class);

    /**
     * Constructor for EmailService, takes in a JavaMailSender as input
     * @param mailSender the JavaMailSender used for sending the emails
     */
    @Autowired
    public EmailService(JavaMailSender mailSender, Dotenv dotenv) {
        this.mailSender = mailSender;
        this.dotenv = dotenv;
    }

    /**
     * Formats and sends a confirmation email to specified email
     * @param to the user's email address
     */
    public void sendConfirmationEmail(String to) {
        String subject = "Email Verification";
        String content = "Confirmation code and other info will go here.";

        sendEmail(to, subject, content);
    }

    /**
     * Sends an email with the provided subject and content to the specified recipient.
     * @param to the recipient's email address
     * @param subject the subject of the email
     * @param content the content of the email
     */
    private void sendEmail(String to, String subject, String content) {
        try {
            logger.info("Preparing message to send to {}", to);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(System.getenv("MAIL_USERNAME"));
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);
            mailSender.send(message);
            logger.info("Email successfully sent to: {}", to);
        } catch (AuthenticationFailedException e) {
            String username = System.getenv("MAIL_USERNAME");
            String password = System.getenv("MAIL_PASSWORD");
            logger.error("Authentication has failed. Attempted logging in using Username: {}, Password: {}", username, password);
            logger.error("More info: {}", e.getMessage());
        } catch (MessagingException e) {
            logger.error("Failed to send email to {}", to);
            logger.error("More info: {}", e.getMessage());
        }
    }
}