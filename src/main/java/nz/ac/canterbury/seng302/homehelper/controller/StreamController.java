package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.service.*;

import nz.ac.canterbury.seng302.homehelper.validation.StreamValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class StreamController {

    @Autowired
    private AgoraTokenController agoraTokenController;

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

        if (account.getIsPrivate()) {
            return("redirect:/profile");
        }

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

        HashMap<String, List<Livestream>> genreStreams = new HashMap<>();
        for (String genre : genres) {
            List<Livestream> genreSpecificStreams = streamService.getStreamsByGenre(genre);

            // Filter out streams that are pending
            genreSpecificStreams = genreSpecificStreams.stream()
                    .filter(stream -> stream.getIsActive() != LivestreamState.PENDING)
                    .sorted(Comparator.comparing(Livestream::getId).reversed())
                    .collect(Collectors.toList());

            genreStreams.put(genre, genreSpecificStreams);
        }

        model.addAttribute("genres", genres);
        model.addAttribute("genreStreams", genreStreams);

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
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "9") int pageSize,
            Model model,
            @RequestParam String genre) {
        logger.info("GET /discoverLivestreamGenreSpecific");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }

        // Page validation
        if (page <= 0) {
            page = 1;
        }
        if (pageSize <= 0) {
            pageSize = 10;  // default fallback until JS loads
        }
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        Page<Livestream> pagedStreams = streamService.getGenreSpecificLivestreams(genre, pageable);
        String baseURL = "discoverLivestreamGenreSpecific?genre=" + genre + "&page=";

        if (pagedStreams != null) {
            if (page > pagedStreams.getTotalPages() && pagedStreams.getTotalPages() != 0) {
                page = pagedStreams.getTotalPages();
                pagedStreams = streamService.getGenreSpecificLivestreams(genre, PageRequest.of(page - 1, pageSize));
            }
            streamService.calculateStreamPagination(model, pagedStreams, baseURL);
        }
        model.addAttribute("genre", genre);
        model.addAttribute("genreStreams", pagedStreams);

        return "discoverLivestreamGenreSpecific";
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
                                    @RequestParam(name = "donationsEnabled", required = false) boolean donationsEnabled,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(accountEmail);
        Long accountId = account.getId();
        errored = false;

        if (accountService.getAccountById(accountId).getIsPrivate()) {
            return("redirect:/profile");
        }

        if (streamService.isUserStreaming(accountId)) {
            logger.info("User has active stream: Redirecting ...");
            Livestream livestream = streamService.getStreamByAccountId(accountId);
            return "redirect:/stream/" + livestream.getId();
        } else if (streamService.isUserStreamPending(accountId)) {
            Livestream livestream = streamService.getStreamByAccountId(accountId);
            logger.info("User has pending stream: Redirecting to AV-Check ...");
            return "redirect:/stream/check?streamId=" + livestream.getId();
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
            Livestream stream = new Livestream(streamTitle, streamDescription, selectedGenre, renovationRecord, account, renovationRecordTasks, System.currentTimeMillis(), donationsEnabled);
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
        if (streamService.isStreamInState(streamId, LivestreamState.ACTIVE) || streamService.isStreamInState(streamId, LivestreamState.PAUSED)) {
            return "redirect:/stream/" + streamId ;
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

        if (streamService.isUserStreaming(accountId)) {
            logger.info("User has active stream: Redirecting ...");
            Livestream livestream = streamService.getStreamByAccountId(accountId);
            return "redirect:/stream/" + livestream.getId();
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

        if (streamService.isStreamInState(currentLivestream.getId(), LivestreamState.PENDING)) {
            return "redirect:/stream/check?streamId=" + currentLivestream.getId();
        }

        model.addAttribute("livestream", currentLivestream);
        model.addAttribute("streamId", id);
        model.addAttribute("isOnStreamPage", true);

        String channelName = "stream-" + id;

        try {
            ResponseEntity<?> tokenResponse = agoraTokenController.generateTokenGet(
                    channelName, 0, "host", 24);

            Map<String, Object> tokenData = (Map<String, Object>) tokenResponse.getBody();

            model.addAttribute("agoraToken", tokenData.get("token"));
            model.addAttribute("agoraAppId", tokenData.get("appId"));
            model.addAttribute("agoraChannel", channelName);

        } catch (Exception e) {
            model.addAttribute("agoraError", "Could not generate broadcasting token");
        }

        List<Map<String, String>> chatMessages = getMockChatMessages();
        model.addAttribute("chatMessages", chatMessages);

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
        Livestream currentLivestream = streamService.getStreamById(streamId);
        if (currentLivestream == null) {
            return "redirect:/discoverLivestream";
        }
        Account account = accountService.getAccountByEmail(accountService.getCurrentUserEmail());
        Account streamerAccount = currentLivestream.getAccount();

        if (account.getId() == streamerAccount.getId()){
            model.addAttribute("ownsStream", true);
        }

        boolean isAlreadySubscribed = accountService.isAlreadySubscribed(account, streamerAccount);
        model.addAttribute("isSubscribed", isAlreadySubscribed);
        model.addAttribute("account", account);
        model.addAttribute("livestream", currentLivestream);

        String channelName = "stream-" + streamId;

        ResponseEntity<?> tokenResponse = agoraTokenController.generateTokenGet(
                channelName, 0, "audience", 24);

        Map<String, Object> tokenData = (Map<String, Object>) tokenResponse.getBody();

        model.addAttribute("agoraToken", tokenData.get("token"));
        model.addAttribute("agoraAppId", tokenData.get("appId"));
        model.addAttribute("agoraChannel", channelName);

        // Mock chat data for the viewer page (no DB dependency)
        List<Map<String, String>> chatMessages = getMockChatMessages();
        model.addAttribute("chatMessages", chatMessages);

        return "streamViewPage";
    }

    /**
     * Generates mock chat messages for demonstration purposes.
     * Mock data generated by ChatGPT.
     * @return List of mock chat messages
     */
    private List<Map<String, String>> getMockChatMessages() {
        List<Map<String, String>> chatMessages = new ArrayList<>();
        chatMessages.add(Map.of("username", "Alex", "time", "12:01", "message", "Hey everyone! Excited for this stream."));
        chatMessages.add(Map.of("username", "Morgan", "time", "12:02", "message", "Same here! What tools are you using today?"));
        chatMessages.add(Map.of("username", "Sam", "time", "12:03", "message", "Audio sounds great."));
        chatMessages.add(Map.of("username", "Taylor", "time", "12:04", "message", "Can you show a close-up of the drill bit?"));
        chatMessages.add(Map.of("username", "Jordan", "time", "12:05", "message", "This is super helpful, thanks!"));
        chatMessages.add(Map.of("username", "Riley", "time", "12:06", "message", "Following along from my garage."));
        chatMessages.add(Map.of("username", "Casey", "time", "12:08", "message", "What brand of paint is that?"));
        chatMessages.add(Map.of("username", "Jamie", "time", "12:10", "message", "Love the progress so far."));
        chatMessages.add(Map.of("username", "Drew", "time", "12:12", "message", "Any tips for measuring corners?"));
        chatMessages.add(Map.of("username", "Chris", "time", "12:13", "message", "You can use painter's tape for clean edges."));
        chatMessages.add(Map.of("username", "Avery", "time", "12:15", "message", "This message is a bit longer to test wrapping. It should expand the bubble over multiple lines and still look good in the scrollable container."));
        chatMessages.add(Map.of("username", "Quinn", "time", "12:16", "message", "Second coat looks smooth."));
        chatMessages.add(Map.of("username", "Parker", "time", "12:18", "message", "What grit sandpaper are you using?"));
        chatMessages.add(Map.of("username", "Sage", "time", "12:19", "message", "I'm taking notes—this is great."));
        chatMessages.add(Map.of("username", "Blake", "time", "12:21", "message", "Camera angle is perfect now."));
        chatMessages.add(Map.of("username", "Reese", "time", "12:22", "message", "Can we get a summary at the end?"));
        chatMessages.add(Map.of("username", "Hayden", "time", "12:24", "message", "Following from the UK—hello!"));
        chatMessages.add(Map.of("username", "Kai", "time", "12:25", "message", "Great color choice for the accent wall."));
        chatMessages.add(Map.of("username", "Rowan", "time", "12:27", "message", "How long should we let it dry?"));
        chatMessages.add(Map.of("username", "Skyler", "time", "12:28", "message", "About 2–4 hours usually, depending on humidity."));
        chatMessages.add(Map.of("username", "KaiLover69", "time", "17:56", "message", "Wow Kai this is amazing. This is the best DIY stream I have ever seen."
        ));

        return chatMessages;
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

    /**
     * Toggles the pause state of a livestream.
     * If the stream is active, it will be paused.
     * If the stream is paused, it will be resumed.
     * @param streamId ID of the stream to toggle pause state
     * @param timePaused time that the stream spent paused (sent when stream is unpaused)
     * @return ResponseEntity indicating success or failure
     */
    @PostMapping("/stream/toggle-pause")
    @ResponseBody
    public ResponseEntity<Void> pauseStream(@RequestParam(name = "streamId") Long streamId, @RequestParam(required = false) int timePaused) {
        Long accountId = accountService.getAccountByEmail(accountService.getCurrentUserEmail()).getId();
        if (!streamService.userOwnsStream(accountId, streamId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Livestream livestream = streamService.getStreamById(streamId);

        if (livestream.getIsActive() == LivestreamState.ACTIVE) {
            streamService.pauseStream(livestream);
        } else if (livestream.getIsActive() == LivestreamState.PAUSED) {
            streamService.resumeStream(livestream, timePaused);
        } else {
            logger.error("Stream with ID {} not found or is not in a valid state to pause.", streamId);
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok().build();
    }

    /**
     * Sets the isErrored state of a livestream.
     * @param streamId ID of the stream to set isErrored
     * @param isErrored boolean indicating whether the stream is errored or not
     * @return ResponseEntity indicating success or failure
     */
    @PostMapping("/stream/set-is-errored")
    @ResponseBody
    @Transactional
    public ResponseEntity<Void> setIsErrored(@RequestParam(name = "streamId") Long streamId, @RequestParam boolean isErrored) {
        Long accountId = accountService.getAccountByEmail(accountService.getCurrentUserEmail()).getId();
        if (!streamService.userOwnsStream(accountId, streamId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Livestream livestream = streamService.getStreamById(streamId);
        if (livestream == null) {
            logger.error("Stream with ID {} not found.", streamId);
            return ResponseEntity.notFound().build();
        }
        streamService.setStreamErrored(livestream, isErrored);
        return ResponseEntity.ok().build();
    }

    /**
     * Handles donations made by viewers to the streamer.
     * Deducts the donation amount from the viewer's wallet balance.
     * @param streamId ID of the stream to which the donation is made
     * @param amount Amount to be donated
     * @param message Message from the donor (not currently stored)
     * @return ResponseEntity indicating success or failure
     */
    @PostMapping("/donate")
    @ResponseBody
    public ResponseEntity<Void> donate(@RequestParam Long streamId, @RequestParam Long amount, @RequestParam String message) {
        Livestream livestream = streamService.getStreamById(streamId);
        if (livestream == null) {
            logger.error("Stream with ID {} not found.", streamId);
            return ResponseEntity.notFound().build();
        }

        Account currentUser = accountService.getAccountByEmail(accountService.getCurrentUserEmail());
        accountService.updateWalletBalance(currentUser.getId(), -amount * 100); // have to convert to cents, negative for deduction

        streamService.addDonationToStream(streamId, amount, message, currentUser);

        return ResponseEntity.ok().build();
    }

    /**
     * Handles donations made to the streamer.
     * Adds the donation amount to the streamer's wallet balance.
     * @param username Username of the streamer (todo in message overlay or donation history)
     * @param amount Amount to be added to the streamer's balance
     * @param message Message from the streamer (todo in message overlay or donation history)
     * @return ResponseEntity indicating success or failure
     */
    @PostMapping("/handleStreamSideDonation")
    public ResponseEntity<Void> handleStreamerSideDonation(@RequestParam Long streamId, @RequestParam String username, @RequestParam String amount, @RequestParam String message){
        Livestream livestream = streamService.getStreamById(streamId);
        if (livestream == null) {
            logger.error("Stream with ID {} not found.", streamId);
            return ResponseEntity.notFound().build();
        }

        Account streamer = livestream.getAccount();
        if (streamer == null) {
            logger.error("Account not found.");
            return ResponseEntity.notFound().build();
        }
        int amountInt = Integer.parseInt(amount);
        streamService.updateStreamerBalance(streamer, amountInt);
        return ResponseEntity.ok().build();
    }

}