package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.service.*;

import nz.ac.canterbury.seng302.homehelper.validation.StreamValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class StreamController {
    // Global constants for model attribute names and view names
    public static final String ATTR_TITLE = "title";
    public static final String ATTR_DESCRIPTION = "description";
    public static final String ATTR_SELECTED_GENRE = "selectedGenre";
    public static final String ATTR_GENRES = "genres";
    public static final String ATTR_RENOVATION_RECORD = "renovationRecord";
    public static final String ATTR_RENOVATION_RECORD_TASKS = "renovationRecordTasks";
    public static final String ATTR_PUBLIC_RECORDS = "publicRecords";
    public static final String ATTR_STREAM_ID = "streamId";
    public static final String VIEW_START_LIVESTREAM_PAGE = "startLivestreamPage";
    public static final String VIEW_AV_CHECK = "av-check";
    public static final String VIEW_MAIN_PAGE = "mainPage";
    public static final String VIEW_VIEWER = "viewer";
    public static final String REDIRECT_LOGIN = "redirect:/login";
    public static final String REDIRECT_STREAM_CHECK = "redirect:/stream/check";
    public static final String REDIRECT_STREAM = "redirect:/stream";

    private final AuthenticationService authenticationService = new AuthenticationService();
    Logger logger = LoggerFactory.getLogger(HomePageController.class);
    private final StreamService streamService;
    private final RenovationRecordService renovationRecordService;
    private final AccountService accountService;
    private final StreamValidator streamValidator = new StreamValidator();
    boolean errored = false;
    private final List<String> genres = List.of(
            "DIY Tutorial",
            "Tool & Product Demo",
            "Before-and-After Reveal",
            "Progress Check-In",
            "Budget Breakdown",
            "Style Showcase",
            "Material Spotlight",
            "Quick Fixes & Hacks",
            "Troubleshooting Clinic",
            "Just Chatting",
            "Other"
    );


    @Autowired
    public StreamController(StreamService streamService, RenovationRecordService renovationRecordService, AccountService accountService) {
        this.streamService = streamService;
        this.renovationRecordService = renovationRecordService;
        this.accountService = accountService;
    }

    /**
     * Redirects GET default url '/' to '/home'
     * @return redirect to /home
     */
    @GetMapping("/startLivestream")
    public String startLivestream(Model model) {
        logger.info("GET /startLivestream");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return REDIRECT_LOGIN;
        }

        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(accountEmail);
        Long accountId = account.getId();

        model.addAttribute(ATTR_PUBLIC_RECORDS, renovationRecordService.getPublicRecordsByAccountId(accountId));
        model.addAttribute(ATTR_GENRES, genres);

        return VIEW_START_LIVESTREAM_PAGE;
    }

    /**
     * Form submission of the start stream form
     * Validates and creates a stream and redirects to AV checks
     * @param streamTitle title of stream
     * @param streamDescription description of stream
     * @param selectedGenre genre of stream
     * @param renovationRecord linked renovation record
     * @param renovationRecordTasks linked tasks
     * @param redirectAttributes redirect attributes for form
     * @param model model
     * @return next template or redirect
     */
    @PostMapping("/startLiveStream")
    public String submitStartStream(@RequestParam(name = "title") String streamTitle,
                                    @RequestParam(name = "streamDescription") String streamDescription,
                                    @RequestParam(name = "genre") String selectedGenre,
                                    @RequestParam(name = "RenovationRecord", required = false) RenovationRecord renovationRecord,
                                    @RequestParam(name = "RenovationRecordTasks", required = false) List<Task> renovationRecordTasks,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(accountEmail);
        errored = false;

        boolean isInvalidTitle = streamValidator.isInvalidStreamTitle(streamTitle, model);
        boolean isInvalidDescription = streamValidator.isInvalidStreamDescription(streamDescription, model);
        boolean isInvalidGenre = streamValidator.isInvalidStreamGenre(selectedGenre, model);

        errored = isInvalidTitle || isInvalidDescription || isInvalidGenre;
        if (errored) {
            model.addAttribute(ATTR_SELECTED_GENRE, selectedGenre);
            model.addAttribute(ATTR_TITLE, streamTitle);
            model.addAttribute(ATTR_DESCRIPTION, streamDescription);
            model.addAttribute(ATTR_GENRES, genres);
            model.addAttribute(ATTR_RENOVATION_RECORD, renovationRecord);
            model.addAttribute(ATTR_RENOVATION_RECORD_TASKS, renovationRecordTasks);
        } else {
            Livestream stream = new Livestream(streamTitle, streamDescription, selectedGenre, renovationRecord, account, renovationRecordTasks);
            long id = streamService.initialiseStream(stream);
            redirectAttributes.addAttribute(ATTR_STREAM_ID, id);
            return REDIRECT_STREAM_CHECK;
        }
        return VIEW_START_LIVESTREAM_PAGE;
    }


    /**
     * returns tasks as a map of their Ids to their names for use in
     * the livestream form
     * @param renovationId id of renovation to get tasks from
     * @return map of ids to task names
     */
    @GetMapping("/getRenovationTasks")
    @ResponseBody
    public Map<Long, String> getRenovationTasks(@RequestParam Long renovationId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return Collections.emptyMap();
        }
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        List<Task> tasks = renovationRecord.getTasks();
        return tasks.stream().collect(Collectors.toMap(Task::getId, Task::getName));
    }


    /**
     * Get the audio and visuals check template and add the hidden streamId
     * @param streamId id of current stream
     * @param model model
     * @return av-check template or redirect to login
     */
    @GetMapping("/stream/check")
    public String getAVCheck(@RequestParam(name = "streamId") long streamId, Model model) {
        logger.info("GET /stream/check");
        model.addAttribute(ATTR_STREAM_ID, streamId);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return REDIRECT_LOGIN;
        }
        return VIEW_AV_CHECK;
    }

    /**
     * Form submission of av checks
     * @param streamId id of stream to start
     * @param model model
     * @return stream page
     */
    @PostMapping("/stream/check")
    public String avCheck(@RequestParam(name = "streamId") long streamId,
                        Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return REDIRECT_LOGIN;
        }
        errored = false;

        //validation here

        if (errored) {
            //sort error handling
        } else {
            streamService.startStream(streamId);
            return REDIRECT_STREAM;
        }

        return VIEW_AV_CHECK;
    }

    /**
     * Get stream page
     * @return stream template
     */
    @GetMapping("/stream")
    public String stream() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return REDIRECT_LOGIN;
        }
        return VIEW_MAIN_PAGE; //TODO REMOVE THIS ONCE STREAM PAGE EXISTS
//        return "stream";
    }

    /**
     * Return the stream viewer template
     * @param streamId stream to watch
     * @return viewer template
     */
    @GetMapping("/stream/watch/{streamId}")
    public String watch(@PathVariable String streamId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return REDIRECT_LOGIN;
        }
        return VIEW_VIEWER;
    }
}