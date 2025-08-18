package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import nz.ac.canterbury.seng302.homehelper.validation.PaymentValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


/** * Controller for handling wallet-related requests.
 * This controller provides endpoints for managing the user's wallet, such as topping up the wallet.
 */
@Controller
public class WalletController {
    Logger logger = LoggerFactory.getLogger(WalletController.class);
    private final AuthenticationService authenticationService = new AuthenticationService();
    private final AccountService accountService;


    public WalletController(AccountService accountService){
        this.accountService = accountService;
    }


    /**
     * Handles GET requests to the "/topUp" endpoint.
     * If the user is authenticated, take them to top up page
     *
     * @param model The model to be used in the view.
     * @return The name of the view to be rendered or a redirect to the login page.
     */
    @GetMapping("/topUp")
    public String topUpPage(Model model){
        logger.info("GET /topUp");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        return "topUpPage";
    }

    @PostMapping("/topUp/submit")
    public String validateTopUpInputs(HttpServletRequest request,
                                      @RequestParam(name = "card-number") String cardNumber,
                                      @RequestParam(name = "card-holder-name") String cardHolderName,
                                      @RequestParam(name = "card-expiry-date") String expiryDate,
                                      @RequestParam(name = "card-cvc") String cvc,
                                      @RequestParam(name = "top-up-amount") String topUpAmount,
                                      Model model) {
        logger.info("POST /topUp/submit");

        PaymentValidator validator = new PaymentValidator();

        boolean errored = validator.isInvalidCardNumber(cardNumber, model) ||
                validator.isInvalidCardholderName(cardHolderName, model) ||
                validator.isInvalidExpiryDate(expiryDate, model) ||
                validator.isInvalidCVC(cvc, model) ||
                validator.isInvalidTopUpAmount(topUpAmount, model);

        if (errored) {
            logger.warn("Top up validation failed with errors");
            model.addAttribute("cardNumber", cardNumber);
            model.addAttribute("cardHolderName", cardHolderName);
            model.addAttribute("cardExpiryDate", expiryDate);
            model.addAttribute("cardCvc", cvc);
            model.addAttribute("topUpAmount", topUpAmount);
            return "topUpPage";
        } else {

            return "redirect:/myRenovations";
        }

    }

//    todo connect to API
//    /**
//     * Creates a Stripe Payment Intent with the specified amount.
//     *
//     * @param amount the amount to charge in cents
//     * @return a map containing the client secret for the payment intent
//     */
//    @PostMapping("/create-payment-intent")
//    public Map<String, Object> createPaymentIntent(@RequestParam Long amount) throws Exception {
//        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
//                .setAmount(amount)
//                .setCurrency("nzd")
//                .build();
//
//        PaymentIntent intent = PaymentIntent.create(params);
//
//        Map<String, Object> response = new HashMap<>();
//        response.put("clientSecret", intent.getClientSecret());
//        return response;
//    }
//
//    /**
//     * Handles Stripe webhook events.
//     *
//     * @param payload the raw JSON payload from Stripe
//     * @param signatureHeader the Stripe signature header for verification
//     * @return ResponseEntity indicating the result of the webhook handling
//     */
//    @PostMapping("/stripe-webhook")
//    public ResponseEntity<String> handleStripeWebhook(@RequestBody String payload,
//                                                      @RequestHeader("Stripe-Signature") String signatureHeader) {
//
//        String endpointSecret = System.getenv("STRIPE_WEBHOOK_SECRET");
//
//        try {
//            Event event = Webhook.constructEvent(payload, signatureHeader, endpointSecret);
//
//            if ("payment_intent.succeeded".equals(event.getType())) {
//                PaymentIntent intent = (PaymentIntent) event.getDataObjectDeserializer().getObject().get();
//                String paymentId = intent.getId();
//                Long amount = intent.getAmount();
//                // Handle successful payment intent here later TODO
//            }
//            return ResponseEntity.ok("");
//        } catch (SignatureVerificationException e) {
//            return ResponseEntity.status(400).body("Invalid signature");
//        }
//    }
}