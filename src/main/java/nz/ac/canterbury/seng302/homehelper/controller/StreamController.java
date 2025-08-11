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

        logger.info("Pending, active.  {},{}", streamService.isUserStreaming(accountId), streamService.isUserStreamPending(accountId));
        if (streamService.isUserStreaming(accountId)) {
            logger.info("User has active stream: Redirecting ...");
            Livestream livestream = streamService.getStreamByAccountId(accountId);
            return "redirect:/stream/" + livestream.getId();
        } else if (streamService.isUserStreamPending(accountId)) {
            Livestream livestream = streamService.getStreamByAccountId(accountId);
            logger.info("User has pending stream: Redirecting to AV-Check ...");
            return "redirect:/stream/check?streamId=" + livestream.getId();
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
        subscribedStreams.add(createMockStream("1","Kitchen Renovation Progress", "images/NavBarIcons/renovation.svg", "TODO: Username1"));
        subscribedStreams.add(createMockStream("2","Bathroom Tile Installation", "images/NavBarIcons/renovation.svg", "TODO: Username2"));
        subscribedStreams.add(createMockStream("3","Living Room Makeover", "images/NavBarIcons/renovation.svg", "TODO: Username3"));
        streamsByGenre.put("Subscribed", subscribedStreams);

        // Mock DIY Tutorial streams
        List<Map<String, String>> diyStreams = new ArrayList<>();
        diyStreams.add(createMockStream("4","How to Install Crown Molding", "images/NavBarIcons/renovation.svg", "TODO: Username4"));
        diyStreams.add(createMockStream("5","Building Custom Shelves", "images/NavBarIcons/renovation.svg", "TODO: Username5"));
        diyStreams.add(createMockStream("6","Painting Techniques 101", "images/NavBarIcons/renovation.svg", "TODO: Username6"));
        diyStreams.add(createMockStream("7","Flooring Installation Guide", "images/NavBarIcons/renovation.svg", "TODO: Username7"));
        diyStreams.add(createMockStream("8","Window Frame Repair", "images/NavBarIcons/renovation.svg", "TODO: Username8"));
        diyStreams.add(createMockStream("9","Cabinet Door Replacement", "images/NavBarIcons/renovation.svg", "TODO: Username9"));
        streamsByGenre.put("DIY Tutorial", diyStreams);

        // Mock Tool & Product Demo streams
        List<Map<String, String>> toolDemoStreams = new ArrayList<>();
        toolDemoStreams.add(createMockStream("10","New Drill Comparison", "images/NavBarIcons/renovation.svg", "TODO: Username10"));
        toolDemoStreams.add(createMockStream("11","Paint Sprayer Review", "images/NavBarIcons/renovation.svg", "TODO: Username11"));
        streamsByGenre.put("Tool & Product Demo", toolDemoStreams);

        // Mock Before-and-After Reveal streams
        List<Map<String, String>> beforeAfterStreams = new ArrayList<>();
        beforeAfterStreams.add(createMockStream("12","Basement Transformation Reveal", "images/NavBarIcons/renovation.svg", "TODO: Username12"));
        streamsByGenre.put("Before-and-After Reveal", beforeAfterStreams);

        // Mock Budget Breakdown streams
        List<Map<String, String>> budgetStreams = new ArrayList<>();
        budgetStreams.add(createMockStream("13","$5000 Kitchen Renovation", "images/NavBarIcons/renovation.svg", "TODO: Username13"));
        budgetStreams.add(createMockStream("14","Affordable Bathroom Updates", "images/NavBarIcons/renovation.svg", "TODO: Username14"));
        budgetStreams.add(createMockStream("15","DIY vs Professional Costs", "images/NavBarIcons/renovation.svg", "TODO: Username15"));
        streamsByGenre.put("Budget Breakdown", budgetStreams);

        // Mock Just Chatting streams
        List<Map<String, String>> chattingStreams = new ArrayList<>();
        chattingStreams.add(createMockStream("16","Home Renovation Q&A", "images/NavBarIcons/livestream.svg", "TODO: Username16"));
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
    private Map<String, String> createMockStream(String id, String title, String thumbnail, String username) {
        Map<String, String> stream = new java.util.HashMap<>();
        stream.put("id", id);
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
     * @return stream page
     */
    @PostMapping("/stream/check")
    public String avCheck(@RequestParam(name = "streamId") long streamId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }

        String email = accountService.getCurrentUserEmail();
        Long accountId = accountService.getAccountByEmail(email).getId();
        if (accountService.getAccountById(accountId).getIsPrivate()) {
            return("redirect:/profile");
        }
        streamService.startStream(streamId);
        return "redirect:/stream/" + streamId;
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
    public String watch(@PathVariable Long streamId, Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }
//        Livestream currentLivestream = streamService.getStreamById(streamId);
        //mock data for testing
        Account mockAccount =  new Account("jane@example.com", "jane","j","ghg^%^FGDVH","jane_babe");
        mockAccount.setProfilePicture("/images/NavBarIcons/profile.svg");
        Livestream mockLivestream = getLivestream(mockAccount);

        model.addAttribute("livestream", mockLivestream);
        return "streamViewPage";
    }

    /**
     * Temp mock data method
     * @param mockAccount takes a mock account
     * @return mock livestream
     */
    private Livestream getLivestream(Account mockAccount) {
//        RenovationRecord mockRecord = new RenovationRecord("mockRecord",
//                "do some stuff to some things",
//                List.of(),
//                mockAccount,
//                List.of());
//        mockRecord.setAddress(new Address("12 Ilam Road", "Ilam", "Christchurch", "NZ", "12345"));
//          uncomment this to test with long data strings
        String str256 = "x".repeat(256);
        String str512 = "y".repeat(512);
        String suburbCityCountry128 = "s".repeat(128);
        String postcode64 = "z".repeat(64);

        RenovationRecord mockRecord = new RenovationRecord(
                str256, // title or name
                str512, // description
                List.of(),
                mockAccount,
                List.of());

        mockRecord.setAddress(new Address(str256, suburbCityCountry128, suburbCityCountry128, suburbCityCountry128, postcode64));
        Room room1 = new Room(mockRecord);
        room1.setName(str256);
        Room room2 = new Room(mockRecord);
        room2.setName(str256);
        mockRecord.setRooms(List.of(room1, room2));
        Task task1 = new Task(mockRecord);
        task1.setName(str256);
        task1.setDescription(str512);
        task1.setRooms(List.of(room1));
        Task task2 = new Task(mockRecord);
        task2.setName(str256);
        task2.setDescription(str512);
        task2.setRooms(List.of(room2));
        mockRecord.setTasks(List.of(task1, task2));
        Livestream mockLivestream = new Livestream();
        mockLivestream.setTasks(List.of(task1, task2));
        mockLivestream.setStreamTitle(str256);
        mockLivestream.setStreamDescription(str512);

//        Room room1 = new Room(mockRecord);
//        room1.setName("Conference Room A - Main Hall with seating for 200 attendees and modern AV equipment");
//        Room room2 = new Room(mockRecord);
//        room2.setName("Workshop Room B - Equipped for hands-on sessions and group activities");
//        mockRecord.setRooms(List.of(room1, room2));
//
//        Task task1 = new Task(mockRecord);
//        task1.setName("Keynote Speech by CEO");
//        task1.setDescription("An inspiring keynote speech by our CEO highlighting the company's vision, recent achievements, and future plans to motivate and inform all attendees.");
//        task1.setRooms(List.of(room1));
//
//        Task task2 = new Task(mockRecord);
//        task2.setName("Technical Workshop");
//        task2.setDescription("An interactive technical workshop focusing on the latest developments in our product line, including live demonstrations and Q&A sessions.");
//        task2.setRooms(List.of(room2));
//
//        mockRecord.setTasks(List.of(task1, task2));
//
//        Livestream mockLivestream = new Livestream();
//        mockLivestream.setTasks(List.of(task1, task2));
//        mockLivestream.setStreamTitle("Annual Conference 2024 Livestream");
//        mockLivestream.setStreamDescription("Join us live for the annual conference featuring keynote addresses, workshops, and panel discussions with industry leaders.");
        mockLivestream.setRenovationRecord(mockRecord);
        mockLivestream.setId(1L);
        mockLivestream.setStreamGenre(genres.get(0));
        mockLivestream.setIsActive(LivestreamState.PAUSED);
        mockLivestream.setAccount(mockAccount);
        return mockLivestream;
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