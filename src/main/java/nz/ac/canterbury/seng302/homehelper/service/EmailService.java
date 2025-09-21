package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Service we will use to send the confirmation codes via email
 */
@Service
public class EmailService {
    private final JavaMailSender mailSender;
    Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Value("${spring.mail.username}")
    private String mailUsername;


    /**
     * Constructor for EmailService, takes in a JavaMailSender as input
     * @param mailSender the JavaMailSender used for sending the emails
     */
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Formats and sends a confirmation email to specified email
     * @param to the user's email address
     */
    @Async
    public void sendConfirmationEmail(String to, String confirmationCode) throws MessagingException {
        String subject = "Email Verification";
        String content = "A new account has been created on HomeHelper. Please verify your email.<br><br>"
                + "Your confirmation code is:<br><br>"
                + "<div style=\"padding:20px;\"><b>" + confirmationCode + "</b></div>"
                + "<br><br><small>If you didn’t register, ignore this email, and your account will be deleted in 10 minutes.</small>";
        sendEmail(to, subject, content);
    }

    /**
     * Formats and sends a password reset email to specified email
     * @param to the user's email address
     */
    @Async
    public void sendResetPasswordEmail(String to, String link) throws MessagingException {
        String subject = "Password Reset Request";
        String content = "A password reset request has been made for your account. If you did not make this request, please ignore this email.<br><br>"
                + "To reset your password, click the link below:<br><br>"
                + "<a href=" + link + ">Reset Password</a>";
        sendEmail(to, subject, content);
    }

    /**
     * Formats and sends a password reset confirmation email to specified email
     * @param email the user's email address
     */
    @Async
    public void sendPasswordResetConfirmationEmail(String email) throws MessagingException {
        String subject = "Password Reset Confirmation";
        String content = "Your password has been successfully reset.";
        sendEmail(email, subject, content);
    }

    /**
     * Formats and sends a wallet confirmation top-up email with the amount and new balance
     * @param email users email address
     * @param topUpAmount confirmed amount that topped up
     * @param balance new total balance
     * @throws MessagingException exception
     */
    @Async
    public void sendTopUpConfirmationEmail(String email, Long topUpAmount, Long balance) throws MessagingException {
        String subject = "Top Up Confirmation";
        String content = "Your top up was successful" +
                "<br><br>Top up amount: " + String.format("$%.2f", (double) topUpAmount)
                + "<br>New Balance: " + String.format("$%.2f", (double) balance);
        sendEmail(email, subject, content);
    }


    /**
     * Formats and sends a notification about a public renovation record
     * @param email users email address
     * @param subscribedUsername user who made the renovation record public
     * @param publicRecord the newly public renovation record
     * @throws MessagingException exception
     */
    @Async
    public void sendRenovationPublicEmail(String email, String subscribedUsername,
                                          RenovationRecord publicRecord) throws MessagingException {
        String subject = "User " + subscribedUsername + " has made a new renovation record";
        String content = publicRecord.getName() + "<br>" + publicRecord.getRenovationDescription();
        sendEmail(email, subject, content);
    }


    /**
     * Send an Email to notify that a stream has started. Includes the title, username description and link
     * to the stream
     * @param email recipient's email address
     * @param stream stream that has been started
     * @param StreamerUsername streamer's username
     * @param streamLink link to the livestream
     * @throws MessagingException exception
     */
    @Async
    public void sendStreamNotificationEmail(String email, Livestream stream,
                                            String StreamerUsername, String streamLink) throws MessagingException {
        String subject = "User " + StreamerUsername + " has started a new stream";
        String content = "<p><strong>" + stream.getStreamTitle() + "</strong></p>"
                + "<p>" + stream.getStreamDescription() + "</p>"
                + "<p><a href=\"" + streamLink + "\">Watch the stream here</a></p>";
        sendEmail(email, subject, content);
    }


    /**
     * Formats and sends a subscription confirmation email to specified email
     * @param email the user's email address
     * @param subscribedAccount the account that was subscribed to
     */
    @Async
    public void sendSubscribeConfirmationEmail(String email, String subscribedAccount) throws MessagingException {
        String subject = "Subscription Confirmation";
        String content = "You have successfully subscribed to " + subscribedAccount + "!";
        sendEmail(email, subject, content);
    }

    /**
     * Sends an email with the provided subject and content to the specified recipient.
     * @param to the recipient's email address
     * @param subject the subject of the email
     * @param content the content of the email
     */
    public void sendEmail(String to, String subject, String content) throws MessagingException {
        logger.info("Preparing message to send to {}", to);
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setFrom(mailUsername);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content, true);
        mailSender.send(message);
        logger.info("Email successfully sent to: {}", to);
    }
}