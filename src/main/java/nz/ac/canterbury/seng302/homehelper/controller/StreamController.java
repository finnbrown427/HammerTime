package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.*;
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

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class StreamController {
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
            return "redirect:/login";
        }

        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(accountEmail);
        Long accountId = account.getId();

        model.addAttribute("publicRecords", renovationRecordService.getPublicRecordsByAccountId(accountId));

        model.addAttribute("genres", genres);

        return "startLivestreamPage";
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
        Long accountId = account.getId();
        errored = false;

        boolean isInvalidTitle = streamValidator.isInvalidStreamTitle(streamTitle, model);
        boolean isInvalidDescription = streamValidator.isInvalidStreamDescription(streamDescription, model);
        boolean isInvalidGenre = streamValidator.isInvalidStreamGenre(selectedGenre, model);

        errored = isInvalidTitle || isInvalidDescription || isInvalidGenre;
        if (errored) {
            model.addAttribute("selectedGenre", selectedGenre);
            model.addAttribute("title", streamTitle);
            model.addAttribute("description", streamDescription);
            model.addAttribute("genres", genres);
            model.addAttribute("renovationRecord", renovationRecord);
            model.addAttribute("publicRecords", renovationRecordService.getPublicRecordsByAccountId(accountId));
            model.addAttribute("renovationRecordTasks", renovationRecordTasks);
            if (renovationRecordTasks != null) {
                List<Long> selectedTaskIds = renovationRecordTasks.stream().map(Task::getId).collect(Collectors.toList());
                model.addAttribute("selectedTaskIds", selectedTaskIds);
            } else {
                model.addAttribute("selectedTaskIds", Collections.emptyList());
            }
        } else {
            Livestream stream = new Livestream(streamTitle, streamDescription, selectedGenre, renovationRecord, account, renovationRecordTasks);
            long id = streamService.initialiseStream(stream);
            redirectAttributes.addAttribute("streamId", id);
            return "redirect:/stream/check";
        }
        return "startLivestreamPage";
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
        model.addAttribute("streamId", streamId);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }
        return "av-check";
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
            return "redirect:/login";
        }
        errored = false;

        //validation here

        if (errored) {
            //sort error handling
        } else {
            streamService.startStream(streamId);
            return "redirect:/stream/" + streamId;
        }

        return "av-check";
    }

    /**
     * Get stream page
     * @return stream template
     */
    @GetMapping("/stream/{id}")
    public String stream(@PathVariable Long id, Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }

        Livestream currentLivestream = streamService.getStreamById(id);

        model.addAttribute("livestream", currentLivestream);
        return "activeLivestreamPage";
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
            return "redirect:/login";
        }
        return "viewer";
    }



    public Livestream setupMocks () {
        Task MOCK_TASK = new Task(
                null,
                "Install Cabinets",
                "Mount and align upper and lower cabinets",
                null,
                LocalDate.now()
        );

        Task MOCK_TASK_2 = new Task(
                null,
                "Install ROOF",
                "Mount and align upper and lower roof",
                null,
                null
        );

        RenovationRecord MOCK_RENOVATION_RECORD = new RenovationRecord(
                "Kitchen Reno",
                "Full kitchen makeover with modern fittings",
                null,
                null,
                List.of(MOCK_TASK)
        );

        // Create mock Address
        Address MOCK_ADDRESS = new Address(
                "123 Renovation Lane",
                "Kitchen Heights",
                "Christchurch",
                "New Zealand",
                "8011"
        );

        MOCK_RENOVATION_RECORD.setAddress(MOCK_ADDRESS);



        Livestream MOCK_LIVESTREAM = new Livestream(
                "Kitchen Remodel: Phase 1",
                "Live walkthrough of the demolition and design planning for the kitchen.",
                "Home Improvement",
                MOCK_RENOVATION_RECORD,
                null,
                List.of(MOCK_TASK, MOCK_TASK_2)
        );
        return MOCK_LIVESTREAM;
    }
}