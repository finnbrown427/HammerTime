package nz.ac.canterbury.seng302.homehelper.controller;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")

public class StripeController {
    /**
     * Creates a Stripe Payment Intent with the specified amount.
     *
     * @param amount the amount to charge in cents
     * @return a map containing the client secret for the payment intent
     */
    @PostMapping("/create-payment-intent")
    public Map<String, Object> createPaymentIntent(@RequestParam Long amount) throws Exception {
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amount)
                .setCurrency("nzd")
                .build();

        PaymentIntent intent = PaymentIntent.create(params);

        Map<String, Object> response = new HashMap<>();
        response.put("clientSecret", intent.getClientSecret());
        return response;
    }

    /**
     * Handles Stripe webhook events.
     *
     * @param payload the raw JSON payload from Stripe
     * @param signatureHeader the Stripe signature header for verification
     * @return ResponseEntity indicating the result of the webhook handling
     */
    @PostMapping("/stripe-webhook")
    public ResponseEntity<String> handleStripeWebhook(@RequestBody String payload,
                                                      @RequestHeader("Stripe-Signature") String signatureHeader) {

        String endpointSecret = System.getenv("STRIPE_WEBHOOK_SECRET");

        try {
            Event event = Webhook.constructEvent(payload, signatureHeader, endpointSecret);

            if ("payment_intent.succeeded".equals(event.getType())) {
                PaymentIntent intent = (PaymentIntent) event.getDataObjectDeserializer().getObject().get();
                String paymentId = intent.getId();
                Long amount = intent.getAmount();
                // Handle successful payment intent here later TODO
            }
            return ResponseEntity.ok("");
        } catch (SignatureVerificationException e) {
            return ResponseEntity.status(400).body("Invalid signature");
        }
    }
}
