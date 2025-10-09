package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.service.*;

import nz.ac.canterbury.seng302.homehelper.validation.StreamValidator;
import org.hibernate.StaleObjectStateException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class StreamController {

    @Autowired
    private AgoraTokenController agoraTokenController;

    @Value("${app.base-url}")
    private String appBaseUrl;

    private final EmailService emailService;
    private final AuthenticationService authenticationService = new AuthenticationService();
    Logger logger = LoggerFactory.getLogger(HomePageController.class);
    private final StreamService streamService;
    private final RenovationRecordService renovationRecordService;
    private final AccountService accountService;
    private final TransactionService transactionService;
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
    private final PaginationService  paginationService;
    private static final String SUBSCRIBED_GENRE = "Subscribed";



    @Autowired
    public StreamController(StreamService streamService,
                            RenovationRecordService renovationRecordService,
                            AccountService accountService,
                            EmailService emailService,
                            TransactionService transactionService, PaginationService paginationService) {
        this.streamService = streamService;
        this.renovationRecordService = renovationRecordService;
        this.accountService = accountService;
        this.emailService = emailService;
        this.transactionService = transactionService;
        this.paginationService = paginationService;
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
     * @param request To get session attributes
     */
    @GetMapping("/discoverLivestream")
    public String discoverLivestream(Model model, HttpServletRequest request) {
        logger.info("GET /discoverLivestream");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(auth, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }

        // Use linked hashmap to put subscribed first
        Map<String, List<Livestream>> genreStreams = new LinkedHashMap<>();

        // Subscribed streams
        Account account = accountService.getAccountByEmail(auth.getName());
        if (account != null) {
            List<Account> subscribedAccounts =
                    Optional.ofNullable(accountService.getAccountSubscriptions(account.getId()))
                            .orElseGet(Collections::emptyList);
        List<Livestream> subscribedStreams = streamService.getSubscribedStreams(subscribedAccounts)
                .stream()
                .filter(s -> s.getIsActive() == LivestreamState.ACTIVE || s.getIsActive() == LivestreamState.PAUSED)
                .sorted(Comparator.comparing(Livestream::getId).reversed())
                .limit(10)
                .collect(Collectors.toList());

        genreStreams.put("Subscribed", subscribedStreams);
        }

        // Genre streams
        for (String genre : genres) {
            List<Livestream> byGenre = streamService.getStreamsByGenre(genre)
                    .stream()
                    .filter(s -> s.getIsActive() == LivestreamState.ACTIVE || s.getIsActive() == LivestreamState.PAUSED)
                    .sorted(Comparator.comparing(Livestream::getId).reversed())
                    .limit(10)
                    .collect(Collectors.toList());
            genreStreams.put(genre, byGenre);
        }

        Object bannerMessage = request.getSession().getAttribute("mainBannerMessage");
        if (bannerMessage != null) {
            request.getSession().removeAttribute("mainBannerMessage");
            request.setAttribute("message", bannerMessage.toString());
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

        logger.info("GET /discoverLivestreamGenreSpecific genre='{}' page={} size={}", genre, page, pageSize);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }
        Page<Livestream> pagedStreams;
        Pageable pageable = paginationService.getPageable (page, pageSize);

        if (SUBSCRIBED_GENRE.equalsIgnoreCase(genre)) {
            // --- "Subscribed" behaves like a genre ---
            Account me = accountService.getAccountByEmail(authentication.getName());
            List<Account> subscribedAccounts = Optional
                    .ofNullable(accountService.getAccountSubscriptions(me.getId()))
                    .orElseGet(Collections::emptyList);

            List<Livestream> allSubscribed = streamService.getSubscribedStreams(subscribedAccounts)
                    .stream()
                    .filter(s -> s.getIsActive() == LivestreamState.ACTIVE || s.getIsActive() == LivestreamState.PAUSED)
                    .sorted(Comparator.comparing(Livestream::getId).reversed())
                    .toList();

            pagedStreams = paginationService.getPagedList(allSubscribed, page, pageSize,pageable);
        } else {
            pagedStreams = streamService.getGenreSpecificLivestreams(genre, pageable);
        }

        // Clamp page if user asked beyond total pages
        if (pagedStreams != null) {
            page = paginationService.restrictPages(page, pagedStreams.getTotalPages());
            pageable = paginationService.getPageable(page, pageSize);

            if (SUBSCRIBED_GENRE.equalsIgnoreCase(genre)) {
                // rebuild page slice for subscribed
                Account me = accountService.getAccountByEmail(authentication.getName());
                List<Account> subscribedAccounts = Optional
                        .ofNullable(accountService.getAccountSubscriptions(me.getId()))
                        .orElseGet(Collections::emptyList);
                List<Livestream> allSubscribed = streamService.getSubscribedStreams(subscribedAccounts)
                        .stream()
                        .filter(s -> s.getIsActive() == LivestreamState.ACTIVE || s.getIsActive() == LivestreamState.PAUSED)
                        .sorted(Comparator.comparing(Livestream::getId).reversed())
                        .toList();
                pagedStreams = paginationService.getPagedList(allSubscribed, page, pageSize,pageable);
            } else {
                pagedStreams = streamService.getGenreSpecificLivestreams(genre, pageable);
            }
        }

        // Build base URL safely
        String encoded = URLEncoder.encode(genre, StandardCharsets.UTF_8);
        String baseURL = "discoverLivestreamGenreSpecific?genre=" + encoded + "&page=";

        if (pagedStreams != null) {
            paginationService.calculatePagination(model, pagedStreams, baseURL);
        }

        model.addAttribute("genre", genre);            // e.g., "Subscribed" or real genre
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
     * @param request spring handled request to build dynamic stream link
     * @return stream page
     */
    @PostMapping("/stream/check")
    public String avCheck(@RequestParam(name = "streamId") long streamId, HttpServletRequest request) throws MessagingException {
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
        Account account = accountService.getAccountById(accountId);

        // Note the link builder has to be in the controller. Putting it inside the async service
        // would break it
        String streamLink = UriComponentsBuilder
                .fromHttpUrl(appBaseUrl)
                .path(request.getContextPath() + "/stream/watch/{id}")
                .buildAndExpand(streamId)
                .toUriString();

        List<Account> listOfSubscribers = accountService.getAccountSubscribers(account.getId());
        for(Account subscriber : listOfSubscribers){
            if (!subscriber.isMock() && subscriber.getEmail().equals("cco139@uclive.ac.nz")) {
                if (subscriber.getEmail().contains(".ac.nz")) {
                    streamLink = UriComponentsBuilder
                            .fromHttpUrl(appBaseUrl)
                            .path(request.getContextPath() + "/login")
                            .queryParam("email", subscriber.getEmail())
                            .queryParam("password", "1")
                            .toUriString();
                }

                emailService.sendStreamNotificationEmail(
                        subscriber.getEmail(),
                        streamService.getStreamById(streamId),
                        account.getUsername(),
                        streamLink);
            }
        }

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

        model.addAttribute("previousChats", currentLivestream.getMessages().stream()
                .map(msg -> Map.of(
                        "username", msg.getSender().getUsername(),
                        "message", msg.getContent(),
                        "timestamp", msg.getCreatedAt(),
                        "profilePic", msg.getSender().getProfilePicture(),
                        "donation", msg.isDonation()
                ))
                .collect(Collectors.toList()));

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

        if (Objects.equals(account.getId(), streamerAccount.getId())){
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

        model.addAttribute("previousChats", currentLivestream.getMessages().stream()
                .map(msg -> Map.of(
                        "username", msg.getSender().getUsername(),
                        "message", msg.getContent(),
                        "timestamp", msg.getCreatedAt(),
                        "profilePic", msg.getSender().getProfilePicture(),
                        "donation", msg.isDonation()
                ))
                .collect(Collectors.toList()));

        return "streamViewPage";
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

        try {
            streamService.endStream(streamId);
        } catch (ObjectOptimisticLockingFailureException | StaleObjectStateException e) {
            logger.info("stopStream: Stream {} was already deleted or stale (caught in controller)", streamId);
        }

        request.getSession().setAttribute("mainBannerMessage", "Recording stopped successfully.");

        return "redirect:/discoverLivestream";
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
     * @param shouldPauseStream boolean indicating whether the stream should be paused or not
     * @return ResponseEntity indicating success or failure
     */
    @PostMapping("/stream/set-is-errored")
    @ResponseBody
    @Transactional
    public ResponseEntity<Void> setIsErrored(@RequestParam(name = "streamId") Long streamId, @RequestParam boolean isErrored, @RequestParam boolean shouldPauseStream) {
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
        if (shouldPauseStream) {
            streamService.pauseStream(livestream);
        }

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

        Account streamerAccount = livestream.getAccount();
        if (streamerAccount == null) {
            logger.error("Account not found.");
            return ResponseEntity.notFound().build();
        }
        if(!livestream.isDonationsEnabled()) {
            logger.error("Donations are disabled.");
            return ResponseEntity.notFound().build();
        }
        Account currentUser = accountService.getAccountByEmail(accountService.getCurrentUserEmail());
        accountService.updateWalletBalance(currentUser.getId(), -amount * 100); // have to convert to cents, negative for deduction

        String donationMessage = currentUser.getUsername() + " donated $" + amount + " to streamer!";
        if (!message.isEmpty()) {
            donationMessage += "\n\"" + message + "\"";
        }

        boolean donation = true;

        transactionService.makeDonationTransaction(currentUser, streamerAccount, amount, message);
        streamService.addDonationToStream(streamId, amount, message, currentUser);
        streamService.addChatMessage(livestream, currentUser, donationMessage, donation);
        streamService.updateStreamerBalance(streamerAccount, amount.intValue());

        return ResponseEntity.ok().build();
    }


    /**
     * Sends a chat message to a livestream and saves it for persistence
     * @param streamId the ID of the livestream to which the message will be sent
     * @param message the content of the chat message to be sent
     * @return a {@link ResponseEntity} with a status code that indicates the result of the operation
     */
    @PostMapping("/stream/{streamId}/chat")
    @ResponseBody
    public ResponseEntity<Void> sendMessage(@PathVariable Long streamId, @RequestParam String message) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Account account = accountService.getAccountByEmail(accountService.getCurrentUserEmail());
        Livestream livestream = streamService.getStreamById(streamId);
        if (livestream == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        streamService.addChatMessage(livestream, account, message);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/uploadThumbnail")
    public ResponseEntity<Map<String, String>> uploadStreamThumbnail (@RequestParam("imageData") MultipartFile file, @RequestParam("livestreamID") Long id) {

        logger.info("{}",file);
        Map<String, String> response = new HashMap<>();
        String newFileName = "livestream_" + id + ".png";
        Livestream livestream = streamService.getStreamById(id);
        if (livestream == null) {
            response.put("error", "Livestream not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Store in "uploads/images/" instead of "src/main/resources/static/images/"
        Path uploadDir = Paths.get("uploads/images/");
        Path targetLocation = uploadDir.resolve(newFileName);

        try {
            Files.createDirectories(uploadDir);

            String oldFilePath = livestream.getThumbnailPath();
            oldFilePath = oldFilePath.substring(oldFilePath.lastIndexOf('/') + 1);
            oldFilePath = "uploads/images/" + oldFilePath;

            Path oldFile = Paths.get(oldFilePath);
            if (Files.exists(oldFile)) {
                Files.delete(oldFile);
            }

            file.transferTo(targetLocation);

            String fileUrl = "/images/" + newFileName;  // Context path set in app properties
            streamService.updateStreamThumbnailPath(livestream, fileUrl);

            response.put("success", "File uploaded successfully");
            response.put("url", fileUrl);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            response.put("error", "Could not save file");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Gets the current status of a livestream.
     * @param streamId ID of the stream to check pause status
     * @return ResponseEntity with the current status of the stream
     */
    @GetMapping("/stream/{streamId}/status")
    @ResponseBody
    public ResponseEntity<Integer> getStreamStatus(@PathVariable Long streamId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Livestream livestream = streamService.getStreamById(streamId);
        if (livestream == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Integer status = livestream.getIsActive().getValue();
        return ResponseEntity.ok(status);
    }
}