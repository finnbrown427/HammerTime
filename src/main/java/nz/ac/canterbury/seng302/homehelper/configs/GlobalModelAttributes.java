package nz.ac.canterbury.seng302.homehelper.configs;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.LivestreamState;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.StreamService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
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
    private final StreamService streamService;

    private final int NINE_MINUTE_TIMEOUT = 540;
    private final int MS_PER_S = 1000;


    public GlobalModelAttributes(TagService tagService, AccountService accountService, StreamService streamService) {
        this.tagService = tagService;
        this.accountService = accountService;
        this.streamService = streamService;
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
        String email = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(email);
        if (account != null) {
            return account.getIsPrivate();
        }
        // Return private if user is not logged in, not confirmed, or account not found
        return true;
    }

    /**
     * Any time a controller method is invoked, before it returns,
     * the result of this method will be added to the Model under
     * the name “isCurrentAccountStreaming”.
     * This is used to check if the current user is streaming for the nav bar banner.
     */
    @ModelAttribute("isCurrentAccountStreaming")
    public boolean isCurrentAccountStreaming() {
        String email = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(email);
        if (account != null) {
            return streamService.isUserStreaming(account.getId());
        }
        return false;
    }

    /**
     * Any time a controller method is invoked, before it returns,
     * the result of this method will be added to the Model under
     * the name “isCurrentAccountStreaming”.
     * This is used to check if the current user is streaming and if it's paused
     */
    @ModelAttribute("isCurrentStreamPaused")
    public boolean isCurrentStreamPaused() {
        if (isCurrentAccountStreaming()) {
            String email = accountService.getCurrentUserEmail();
            Account account = accountService.getAccountByEmail(email);
            if (account != null) {
                return streamService.getStreamByAccountId(account.getId()).getIsActive().equals(LivestreamState.PAUSED);
            }
        }
        return false;
    }

    /**
     * Any time a controller method is invoked, before it returns,
     * the result of this method will be added to the Model under
     * the name “livestreamPauseWarning”.
     * This is used to check if the livestream has been paused for more than 9 minutes
     */
    @ModelAttribute("livestreamPauseWarning")
    public boolean isCurrentAccountStreamingPausedTooLong() {
        String email = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(email);
        if (account != null) {
            Livestream livestream = streamService.getStreamByAccountId(account.getId());
            if (livestream != null && livestream.getTimeOfPause() != null) {
                return System.currentTimeMillis() >= livestream.getTimeOfPause() + (NINE_MINUTE_TIMEOUT * MS_PER_S);
            }
        }
        return false;
    }

    @ModelAttribute("livestreamInputLoss")
    public boolean isCurrentAccountStreamingInputLoss() {
        String email = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(email);
        if (account != null) {
            Livestream livestream = streamService.getStreamByAccountId(account.getId());
            if (livestream != null) {
                return livestream.isErrored();
            }
        }
        return false;
    }

    @ModelAttribute("inputLossLivestreamID")
    public Long getInputLossLivestreamID() {
        String email = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(email);
        if (account != null) {
            Livestream livestream = streamService.getStreamByAccountId(account.getId());
            if (livestream != null && livestream.isErrored()) {
                return livestream.getId();
            }
        }
        return null;
    }
}
