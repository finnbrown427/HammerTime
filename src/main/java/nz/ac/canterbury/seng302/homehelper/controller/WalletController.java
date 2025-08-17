package nz.ac.canterbury.seng302.homehelper.controller;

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
    public String myRenovationsPage(Model model){
        logger.info("GET /myRenovations");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        return "topUpPage";
    }

    @PostMapping("/topUp/validate")
    @ResponseBody
    public Map<String, Object> validateTopUpInputs(@RequestBody Map<String, String> inputs, Model model) {
        PaymentValidator validator = new PaymentValidator();
        Map<String, Object> response = new HashMap<>();
        Map<String, String> errors = new HashMap<>();

        boolean valid = true;

        if (validator.isInvalidCardNumber(inputs.get("cardNumber"), model)) {
            errors.put("cardNumberError", model.getAttribute("cardNumberError").toString());
            valid = false;
        }
        if (validator.isInvalidCardholderName(inputs.get("cardHolderName"), model)) {
            errors.put("cardholderNameError", model.getAttribute("cardholderNameError").toString());
            valid = false;
        }
        if (validator.isInvalidExpiryDate(inputs.get("expiryDate"), model)) {
            errors.put("expiryDateError", model.getAttribute("expiryDateError").toString());
            valid = false;
        }
        if (validator.isInvalidCVC(inputs.get("cvc"), model)) {
            errors.put("cvcError", model.getAttribute("cvcError").toString());
            valid = false;
        }
        if (validator.isInvalidTopUpAmount(inputs.get("topUpAmount"), model)) {
            errors.put("topUpAmountError", model.getAttribute("topUpAmountError").toString());
            valid = false;
        }

        response.put("valid", valid);
        response.put("errors", errors);
        return response;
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