package nz.ac.canterbury.seng302.homehelper;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.ui.Model;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * This class is used to create a default account if one does not exist
 */
@Configuration
@EnableAsync
public class AppStartupConfig implements ApplicationRunner {

    @Autowired
    private AccountService accountService;

    /**
     * Creates a default account if one does not exist
     * @param args command line arguments (required for override but never used)
     */
    @Override
    public void run(ApplicationArguments args) {
        String DEFAULT_EMAIl_1 = "john@example.com";
        if (!accountService.accountExists(DEFAULT_EMAIl_1)) {
            String PASSWORD_1 = "P4$$word";
            String USER_LNAME_1 = "j";
            String USER_FNAME_1 = "john";
            Account account = new Account(DEFAULT_EMAIl_1, USER_FNAME_1, USER_LNAME_1, PASSWORD_1);
            account.grantAuthority("ROLE_UNCONFIRMED");
            accountService.addAccount(account);
            String confirmationCode = account.getConfirmationCode();
            Model model = null;
            accountService.confirmAccount(account, confirmationCode, model);
        }
        String DEFAULT_EMAIl_2 = "jane@example.com";
        if (!accountService.accountExists(DEFAULT_EMAIl_2)) {
            String PASSWORD_2 = "P4$$word";
            String USER_LNAME_2 = "j";
            String USER_FNAME_2 = "jane";
            Account account = new Account(DEFAULT_EMAIl_2, USER_FNAME_2, USER_LNAME_2, PASSWORD_2);
            account.grantAuthority("ROLE_UNCONFIRMED");
            accountService.addAccount(account);
            String confirmationCode = account.getConfirmationCode();
            Model model = null;
            accountService.confirmAccount(account, confirmationCode, model);
        }
        String DEFAULT_EMAIl_3 = "bob@example.com";
        if (!accountService.accountExists(DEFAULT_EMAIl_3)) {
            String PASSWORD_3 = "P4$$word";
            String USER_LNAME_3 = "b";
            String USER_FNAME_3 = "bob";
            Account account = new Account(DEFAULT_EMAIl_3, USER_FNAME_3, USER_LNAME_3, PASSWORD_3);
            account.grantAuthority("ROLE_UNCONFIRMED");
            accountService.addAccount(account);
        }
        String DEFAULT_EMAIl_4 = "finnbrown427@gmail.com";
        if (!accountService.accountExists(DEFAULT_EMAIl_4)) {
            String PASSWORD_4 = "Password1!";
            String USER_LNAME_4 = "finn";
            String USER_FNAME_4 = "jane";
            Account account = new Account(DEFAULT_EMAIl_4, USER_FNAME_4, USER_LNAME_4, PASSWORD_4);
            account.grantAuthority("ROLE_CONFIRMED");
            accountService.addAccount(account);
            String confirmationCode = account.getConfirmationCode();
            Model model = null;
            accountService.confirmAccount(account, confirmationCode, model);
        }
    }
}