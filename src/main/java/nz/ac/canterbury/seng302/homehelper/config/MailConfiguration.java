package nz.ac.canterbury.seng302.homehelper.config;

import org.springframework.context.annotation.Bean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Controller;

@Controller
public class MailConfiguration {
    @Bean
    public JavaMailSender newMailSender() {
        return new JavaMailSenderImpl();
    }
}
