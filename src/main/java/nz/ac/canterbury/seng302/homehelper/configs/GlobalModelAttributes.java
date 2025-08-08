package nz.ac.canterbury.seng302.homehelper.configs;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * This class is used to add global attributes to the model, which can be accessed in all views.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final TagService tagService;
    private final AccountService accountService;
    private final AuthenticationService authenticationService = new AuthenticationService();


    public GlobalModelAttributes(TagService tagService, AccountService accountService, AccountService accountService1) {
        this.tagService = tagService;
        this.accountService = accountService1;
    }

    /**
     * Any time a controller method is invoked, before it returns,
     * the result of this method will be added to the Model under
     * the name “allTagNames”.
     */
    @ModelAttribute("allTagNames")
    public List<String> populateAllTagNames() {
        return tagService.getAllTags().stream().map(Tag::getName).toList();
    }


    /**
     * Any time a controller method is invoked, before it returns,
     * the result of this method will be added to the Model under
     * the name “isPrivateAccount”.
     * This is so the nav bar warning modal can always check the status (public/private) of the account
     */
    @ModelAttribute("isPrivateAccount")
    public boolean addAccountStatusToModel() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            String email = accountService.getCurrentUserEmail();
            Account account = accountService.getAccountByEmail(email);
            if (account != null) {
                return account.getIsPrivate();
            }
        }
        // Return private if user is not logged in, not confirmed, or account not found
        return true;
    }

}
