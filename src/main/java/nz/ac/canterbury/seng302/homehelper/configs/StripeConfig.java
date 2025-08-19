
package nz.ac.canterbury.seng302.homehelper.configs;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import com.stripe.Stripe;

@Configuration
public class StripeConfig {
    @Value("${STRIPE_SECRET_KEY:}")
    private String secretKey;
    @PostConstruct
    public void init() {
        if (secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException("STRIPE_SECRET_KEY not set");
        }
        Stripe.apiKey = secretKey;
    }
}