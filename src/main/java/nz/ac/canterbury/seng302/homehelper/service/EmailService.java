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
        String content = "A new account has been created on HammerTime. Please verify your email.<br><br>"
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
                + "<br>New balance: " + String.format("$%.2f", (double) balance);
        sendEmail(email, subject, content);
    }


    /**
     * Formats and sends a notification about a public renovation record
     * @param email user's email address
     * @param subscribedUsername user who made the renovation record public
     * @param publicRecord the newly public renovation record
     * @throws MessagingException exception
     */
    @Async
    public void sendRenovationPublicEmail(String email, String subscribedUsername,
                                          RenovationRecord publicRecord, String recordURL) throws MessagingException {

        String subject = "🏡 " + subscribedUsername + " has made a new renovation record public";

        String content = """
        <div style="font-family: Arial, sans-serif; color: #333; background-color: #f8f9fa; padding: 20px;">
            <div style="max-width: 600px; margin: 0 auto; background: #ffffff; border-radius: 8px; padding: 20px; box-shadow: 0 2px 6px rgba(0,0,0,0.1);">
                <div style="text-align: center; margin-bottom: 20px;">
                    <img src="https://csse-seng302-team700.canterbury.ac.nz/prod/images/example_stream_thumbnails/Bigfoot_Style_Showcase.png" alt="New Renovation Record Image" style="max-height: 60px;">
                </div>
                <h2 style="color: #7D1D25; text-align: center;">
                    New Public Renovation Record
                </h2>
                <p style="font-size: 16px; line-height: 1.5; text-align: center;">
                    <strong>%s</strong> has just made a new renovation record public!
                </p>
                <hr style="border: none; border-top: 1px solid #ddd; margin: 20px 0;">
                <h3 style="color: #2c3e50;">%s</h3>
                <p style="font-size: 14px; line-height: 1.5;">%s</p>
                <div style="text-align: center; margin-top: 20px;">
                    <a href="%s" 
                       style="background-color: #007bff; color: white; text-decoration: none; 
                              padding: 10px 20px; border-radius: 5px; display: inline-block;">
                        View Renovation
                    </a>
                </div>
            </div>
        </div>
        """.formatted(
                subscribedUsername,
                publicRecord.getName(),
                publicRecord.getRenovationDescription(),
                recordURL
        );

        sendEmail(email, subject, content);
    }



    /**
     * Send an Email to notify that a stream has started. Includes the title, username, description, and link.
     *
     * @param email recipient's email address
     * @param stream stream that has been started
     * @param streamerUsername streamer's username
     * @param streamLink absolute link to the livestream
     * @throws MessagingException exception
     */
    @Async
    public void sendStreamNotificationEmail(
            String email,
            Livestream stream,
            String streamerUsername,
            String streamLink
    ) throws MessagingException {

        String subject = "📺 " + streamerUsername + " has started a new stream";

        String content = """
        <div style="font-family: Arial, sans-serif; color: #333; background-color: #f8f9fa; padding: 20px;">
          <div style="max-width: 600px; margin: 0 auto; background: #ffffff; border-radius: 8px; padding: 20px; box-shadow: 0 2px 6px rgba(0,0,0,0.1);">
            <div style="text-align: center; margin-bottom: 20px;">
              <img src="https://csse-seng302-team700.canterbury.ac.nz/prod/images/example_stream_thumbnails/Bigfoot_Hosts_Yeti_Podcast.png" alt="New HammerTime Livestream Image" style="max-height: 60px;">
            </div>
            <h2 style="color: #2c3e50; text-align: center; margin: 0 0 8px;">
              Live Now: %s
            </h2>
            <p style="font-size: 15px; text-align: center; margin: 0 0 8px; color: #555;">
              <strong>%s</strong> has just started streaming!
            </p>
            <hr style="border: none; border-top: 1px solid #ddd; margin: 20px 0;">
            <p style="font-size: 14px; line-height: 1.6; margin: 0 0 16px;">
              %s
            </p>
            <div style="text-align: center; margin-top: 20px;">
              <a href="%s"
                 style="background-color: #007bff; color: white; text-decoration: none; 
                        padding: 10px 20px; border-radius: 6px; display: inline-block;">
                 Watch Stream
              </a>
            </div>
          </div>
        </div>
        """.formatted(
                stream.getStreamTitle(),
                streamerUsername,
                stream.getStreamDescription(),
                streamLink
        );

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