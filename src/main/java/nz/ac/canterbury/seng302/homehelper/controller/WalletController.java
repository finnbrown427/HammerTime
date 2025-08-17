package nz.ac.canterbury.seng302.homehelper.controller;


import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import org.checkerframework.checker.units.qual.A;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WalletController {
    Logger logger = LoggerFactory.getLogger(WalletController.class);
    private final AuthenticationService authenticationService = new AuthenticationService();
    private final AccountService accountService;


    public WalletController(AccountService accountService){
        this.accountService = accountService;
    }


    @GetMapping("/topUp")
    public String myRenovationsPage(Model model){
        logger.info("GET /myRenovations");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        return "topUpPage";
    }
}
