package nz.ac.canterbury.seng302.homehelper.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Controller;

/**
 * Config class required for loading the .env file to store variables we don't want on gitlab
 */
@Controller
public class DotenvConfig {

    /**
     * Loads the .env file and sets the environment variables as system properties so we can use them in app properties.
     * @return the Dotenv instance containing the loaded environment variables
     */
    @Bean
    public Dotenv dotenv() {
        Dotenv dotenv = Dotenv.load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
        return dotenv;
    }
}