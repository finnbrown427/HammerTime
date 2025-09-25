package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.TransactionType;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.TransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;


/** * Controller for handling wallet-related requests.
 * This controller provides endpoints for managing the user's wallet, such as topping up the wallet.
 */
@Controller
public class WalletController {
    private final TransactionService transactionService;
    Logger logger = LoggerFactory.getLogger(WalletController.class);
    private final AuthenticationService authenticationService = new AuthenticationService();
    private final AccountService accountService;
    private final EmailService emailService;

    public WalletController(AccountService accountService, EmailService emailService, TransactionService transactionService){
        this.accountService = accountService;
        this.emailService = emailService;
        this.transactionService = transactionService;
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

        model.addAttribute("cardNumber", "");
        model.addAttribute("cardHolderName", cardHolderName);
        model.addAttribute("cardExpiryDate", expiryDate);
        model.addAttribute("cardCvc", cvc);
        model.addAttribute("topUpAmount", topUpAmount);

        model.addAttribute("openModal", "successModal");
        return "topUpPage";
    }

    /** * Endpoint to update the wallet balance.
     * This endpoint is protected and can only be accessed by authenticated users with the "ROLE_CONFIRMED" role.
     *
     * @param amount The amount to be added to the wallet balance.
     */
    @PostMapping("/updateWalletBalance")
    public ResponseEntity<Void> updateWalletBalance(@RequestParam("amount") Long amount) {
        logger.info("POST /updateWalletBalance with amount: {}", amount);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();
        Account account = accountService.getAccountByEmail(username);


        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            accountService.updateWalletBalance(account.getId(), amount);

            transactionService.makeTopUpTransaction(account, amount);
            sendTopUpEmail(amount, (long) account.getWalletBalance());
        } else {
            logger.warn("Unauthorized access attempt to update wallet balance");
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok().build();

    }

    /**
     * Helper function to send email to user on successful stripe payment
     * @param topUpValue amount increased by
     * @param amount new total balance in cents
     */
    private void sendTopUpEmail(Long topUpValue, Long amount) {
        logger.info("Sending top up email confirmation");
        try {
            String currentEmail = accountService.getCurrentUserEmail();
            emailService.sendTopUpConfirmationEmail(currentEmail, topUpValue / 100, amount);
        } catch (MessagingException e) {
            logger.error("Unable to send top up email", e);
        }
    }

    /**
     * endPoint for the filtering wallet history
     * @param tType type of transaction to filter by
     * @param dateRange dateRange to filter by   //TODO Change this from string to proper datatype
     * @return response
     */
    @PostMapping("/filterWalletHistory")
    public ResponseEntity<String> filterWalletHistory (@RequestParam("tType") TransactionType tType, @RequestParam("dateRange") String dateRange) {
        logger.info("POST /filterWalletHistory");
        ResponseEntity<String> response = new ResponseEntity<>(HttpStatus.OK);
        return response;
    }

}