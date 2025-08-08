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

@ControllerAdvice
public class GlobalModelAttributes {

    private final TagService tagService;

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private AccountService accountService;


    public GlobalModelAttributes(TagService tagService) {
        this.tagService = tagService;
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

    @ModelAttribute("isPrivateAccount")
    public boolean addAccountStatusToModel() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            String email = accountService.getCurrentUserEmail();
            Account account = accountService.getAccountByEmail(email);
            return account.getIsPrivate();
        } else if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED") ) {
            return "redirect:/login";
        }
    }
}
