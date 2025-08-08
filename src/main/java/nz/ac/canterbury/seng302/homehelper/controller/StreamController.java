package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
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

import java.util.ArrayList;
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

        if (accountService.getAccountById(accountId).getIsPrivate()) {
            return("redirect:/profile");
        }

        model.addAttribute("publicRecords", renovationRecordService.getPublicRecordsByAccountId(accountId));
        model.addAttribute("selectedTaskIds", Collections.emptyList());
        model.addAttribute("genres", genres);

        return "startLivestreamPage";
    }

    /**
     * Redirects to discoverLivestream
     * Shows the discover livestreams page with all available streams organized by subbed and genre
     * @param model To pass variables through to the view
     */
    @GetMapping("/discoverLivestream")
    public String discoverLivestream(Model model) {
        logger.info("GET /discoverLivestream");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }

        // Mock data for testing - will be replaced with real data later
        Map<String, List<Map<String, String>>> streamsByGenre = createMockStreamData();

        model.addAttribute("genres", genres);
        model.addAttribute("streamsByGenre", streamsByGenre);

        return "discoverLivestream";
    }

    /**
     * Redirects to discoverLivestreamGenreSpecific
     * Shows the discover livestreams page with only the chosen genre of streams displayed
     * @param model To pass variables through to the view
     * @param genre Specifies which genre the user is selecting to view more of
     */
    @GetMapping("/discoverLivestreamGenreSpecific")
    public String discoverLivestreamGenreSpecific(
            Model model,
            @RequestParam String genre) {
        logger.info("GET /discoverLivestreamGenreSpecific");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }
        // Mock data for testing - will be replaced with real data later
        Map<String, List<Map<String, String>>> streamsByGenre = createMockStreamData();
        model.addAttribute("streamsByGenre", streamsByGenre.get(genre));
        model.addAttribute("genre", genre);

        return "discoverLivestreamGenreSpecific";
    }

    /**
     * //TODO remove this once real livestream data is implemented
     * Creates mock stream data for testing purposes
     * Claude LLM assisted in creating mock data
     * @return Map of genre names to lists of stream data
     */
    private Map<String, List<Map<String, String>>> createMockStreamData() {
        Map<String, List<Map<String, String>>> streamsByGenre = new java.util.HashMap<>();

        // Mock subscribed streams
        List<Map<String, String>> subscribedStreams = new ArrayList<>();
        subscribedStreams.add(createMockStream("Kitchen Renovation Progress", "images/NavBarIcons/renovation.svg", "TODO: Username1"));
        subscribedStreams.add(createMockStream("Bathroom Tile Installation", "images/NavBarIcons/renovation.svg", "TODO: Username2"));
        subscribedStreams.add(createMockStream("Living Room Makeover", "images/NavBarIcons/renovation.svg", "TODO: Username3"));
        streamsByGenre.put("Subscribed", subscribedStreams);

        // Mock DIY Tutorial streams
        List<Map<String, String>> diyStreams = new ArrayList<>();
        diyStreams.add(createMockStream("How to Install Crown Molding", "images/NavBarIcons/renovation.svg", "TODO: Username4"));
        diyStreams.add(createMockStream("Building Custom Shelves", "images/NavBarIcons/renovation.svg", "TODO: Username5"));
        diyStreams.add(createMockStream("Painting Techniques 101", "images/NavBarIcons/renovation.svg", "TODO: Username6"));
        diyStreams.add(createMockStream("Flooring Installation Guide", "images/NavBarIcons/renovation.svg", "TODO: Username7"));
        diyStreams.add(createMockStream("Window Frame Repair", "images/NavBarIcons/renovation.svg", "TODO: Username8"));
        diyStreams.add(createMockStream("Cabinet Door Replacement", "images/NavBarIcons/renovation.svg", "TODO: Username9"));
        diyStreams.add(createMockStream("Drywall Finishing Tips", "images/NavBarIcons/renovation.svg", "TODO: Username10"));
        diyStreams.add(createMockStream("Kitchen Backsplash Installation", "images/NavBarIcons/renovation.svg", "TODO: Username11"));
        diyStreams.add(createMockStream("Bathroom Tile Grouting", "images/NavBarIcons/renovation.svg", "TODO: Username12"));
        diyStreams.add(createMockStream("Lighting Fixture Replacement", "images/NavBarIcons/renovation.svg", "TODO: Username13"));
        diyStreams.add(createMockStream("Plumbing Leak Repairs", "images/NavBarIcons/renovation.svg", "TODO: Username14"));
        diyStreams.add(createMockStream("Wallpaper Hanging Techniques", "images/NavBarIcons/renovation.svg", "TODO: Username15"));
        diyStreams.add(createMockStream("Roof Leak Detection", "images/NavBarIcons/renovation.svg", "TODO: Username16"));
        diyStreams.add(createMockStream("Garage Door Maintenance", "images/NavBarIcons/renovation.svg", "TODO: Username17"));
        diyStreams.add(createMockStream("Insulation Installation Tips", "images/NavBarIcons/renovation.svg", "TODO: Username18"));
        diyStreams.add(createMockStream("Exterior Painting Techniques", "images/NavBarIcons/renovation.svg", "TODO: Username19"));
        streamsByGenre.put("DIY Tutorial", diyStreams);

        // Mock Tool & Product Demo streams
        List<Map<String, String>> toolDemoStreams = new ArrayList<>();
        toolDemoStreams.add(createMockStream("New Drill Comparison", "images/NavBarIcons/renovation.svg", "TODO: Username10"));
        toolDemoStreams.add(createMockStream("Paint Sprayer Review", "images/NavBarIcons/renovation.svg", "TODO: Username11"));
        streamsByGenre.put("Tool & Product Demo", toolDemoStreams);

        // Mock Before-and-After Reveal streams
        List<Map<String, String>> beforeAfterStreams = new ArrayList<>();
        beforeAfterStreams.add(createMockStream("Basement Transformation Reveal", "images/NavBarIcons/renovation.svg", "TODO: Username12"));
        streamsByGenre.put("Before-and-After Reveal", beforeAfterStreams);

        // Mock Budget Breakdown streams
        List<Map<String, String>> budgetStreams = new ArrayList<>();
        budgetStreams.add(createMockStream("$5000 Kitchen Renovation", "images/NavBarIcons/renovation.svg", "TODO: Username13"));
        budgetStreams.add(createMockStream("Affordable Bathroom Updates", "images/NavBarIcons/renovation.svg", "TODO: Username14"));
        budgetStreams.add(createMockStream("DIY vs Professional Costs", "images/NavBarIcons/renovation.svg", "TODO: Username15"));
        streamsByGenre.put("Budget Breakdown", budgetStreams);

        // Mock Just Chatting streams
        List<Map<String, String>> chattingStreams = new ArrayList<>();
        chattingStreams.add(createMockStream("Home Renovation Q&A", "images/NavBarIcons/livestream.svg", "TODO: Username16"));
        streamsByGenre.put("Just Chatting", chattingStreams);

        // Empty lists for other genres to show "no streams" message
        streamsByGenre.put("Progress Check-In", new ArrayList<>());
        streamsByGenre.put("Style Showcase", new ArrayList<>());
        streamsByGenre.put("Material Spotlight", new ArrayList<>());
        streamsByGenre.put("Quick Fixes & Hacks", new ArrayList<>());
        streamsByGenre.put("Troubleshooting Clinic", new ArrayList<>());
        streamsByGenre.put("Other", new ArrayList<>());

        return streamsByGenre;
    }

    /**
     * Creates a mock stream object
     * @param title Stream title
     * @param thumbnail Thumbnail URL
     * @param username Username (placeholder for now)
     * @return Map representing a stream
     */
    private Map<String, String> createMockStream(String title, String thumbnail, String username) {
        Map<String, String> stream = new java.util.HashMap<>();
        stream.put("title", title);
        stream.put("thumbnail", thumbnail);
        stream.put("username", username);
        // Try using a different path format for the avatar
        stream.put("avatar", "images/add_profile_image.png");
        return stream;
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

        if (accountService.getAccountById(accountId).getIsPrivate()) {
            return("redirect:/profile");
        }

        //Prevent only tasks without a record being selected
        if (renovationRecord == null) {
            renovationRecordTasks = Collections.emptyList();
        }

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
        Long accountId = accountService.getAccountByEmail(accountService.getCurrentUserEmail()).getId();

        if (accountService.getAccountById(accountId).getIsPrivate()) {
            return("redirect:/profile");
        }
        if (!streamService.userOwnsStream(accountId, streamId)) {
            return "redirect:/startLivestream";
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

        String email = accountService.getCurrentUserEmail();
        Long accountId = accountService.getAccountByEmail(email).getId();
        if (accountService.getAccountById(accountId).getIsPrivate()) {
            return("redirect:/profile");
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
     * @param id id of stream to view
     * @param model model to add attributes to
     * @return stream template
     */
    @GetMapping("/stream/{id}")
    public String stream(@PathVariable Long id, Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }

        Long accountId = accountService.getAccountByEmail(accountService.getCurrentUserEmail()).getId();

        if (!streamService.userOwnsStream(accountId, id)) {
            return "redirect:/startLivestream";
        }
        Livestream currentLivestream = streamService.getStreamById(id);

        model.addAttribute("livestream", currentLivestream);
        model.addAttribute("streamId", id);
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

    /**
     * Stops the livestream and redirects to main page
     * @param streamId ID of the stream to stop
     * @param request HTTP request to get session attributes
     * @return redirect to main page with success message
     */
    @PostMapping("/stream/stop")
    public String stopStream(@RequestParam(name = "streamId") long streamId, HttpServletRequest request) {

        Long accountId = accountService.getAccountByEmail(accountService.getCurrentUserEmail()).getId();
        if (!streamService.userOwnsStream(accountId, streamId)) {
            return "redirect:/startLivestream";
        }

        streamService.endStream(streamId);

        request.getSession().setAttribute("mainBannerMessage", "Recording stopped successfully.");

        return "redirect:/main";
    }
}