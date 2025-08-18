package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import nz.ac.canterbury.seng302.homehelper.validation.PaymentValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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
     * Endpoint for Stripe Spike example implementation.
     * @return stripe example implementation page
     */
    @GetMapping("/StripeSpike")
    public String getStripeSpike() {
        return "stripeImplementation";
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
                                      @RequestParam(name = "card-number", required = false) String cardNumber,
                                      @RequestParam(name = "card-holder-name", required = false) String cardHolderName,
                                      @RequestParam(name = "card-expiry-date", required = false) String expiryDate,
                                      @RequestParam(name = "card-cvc", required = false) String cvc,
                                      @RequestParam(name = "top-up-amount", required = false) String topUpAmount,
                                      Model model) {
        logger.info("POST /topUp/submit");

        PaymentValidator validator = new PaymentValidator();

        // Validate all inputs using the PaymentValidator so that model is updated with all errors
//        boolean cardNumberErrored = validator.isInvalidCardNumber(cardNumber.trim(), model);
//        boolean cardholderNameErrored = validator.isInvalidCardholderName(cardHolderName, model);
//        boolean expiryDateErrored = validator.isInvalidExpiryDate(expiryDate, model);
//        boolean cvcErrored = validator.isInvalidCVC(cvc, model);
//        boolean topUpAmountErrored = validator.isInvalidTopUpAmount(topUpAmount, model);
//
//        // cardNumberErrored
//        boolean errored =  cardholderNameErrored || expiryDateErrored || cvcErrored || topUpAmountErrored;


        model.addAttribute("cardNumber", "");
        model.addAttribute("cardHolderName", cardHolderName);
        model.addAttribute("cardExpiryDate", expiryDate);
        model.addAttribute("cardCvc", cvc);
        model.addAttribute("topUpAmount", topUpAmount);

//        if (errored) {
//            logger.warn("Top up validation failed with errors");
//            return "topUpPage";
//        } else {
            model.addAttribute("openModal", "successModal");
            return "topUpPage";
        //}

    }
}