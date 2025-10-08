package nz.ac.canterbury.seng302.homehelper.configs;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * This class creates default test data for development and staging profiles.
 * Used ChatGPT to generate the test data.
 */
@Profile("app | staging | production")
@Configuration
@EnableAsync
@Transactional
public class AppStartupConfig implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(AppStartupConfig.class);

    private final Set<String> usedRecordNames = new HashSet<>();
    private static final int PUBLIC_RECORDS_PER_USER = 50;
    private static final int PRIVATE_RECORDS_PER_USER = 50;
    private static final int MIN_TASKS = 30;
    private static final int MAX_TASKS = 50;
    private static final int MIN_ROOMS = 2;
    private static final int MAX_ROOMS = 6;
    private static final int MIN_TAGS = 1;
    private static final int MAX_TAGS = 5;

    private final List<String> recordNames = Arrays.asList(
            "Modern Kitchen Revamp", "En-suite Bath Upgrade", "Spacious Living Area Remodel", "Cozy Bedroom Makeover",
            "Garage Storage Overhaul", "Attic Conversion to Office", "Basement Home Theater Setup", "Outdoor Patio Expansion",
            "Master Suite Transformation", "Guest Bathroom Refresh", "Open-plan Loft Renovation", "Custom Walk-in Closet Installation",
            "Solar Roof Installation", "Home Gym Construction", "Pantry Organization Upgrade", "Mudroom Entry Conversion",
            "Sunroom Enclosure Build", "Game Room Arcade Setup", "Wine Cellar Climate Control", "Garage Door Replacement",
            "Basement Waterproofing Project", "Front Porch Restoration", "Exterior Facade Painting", "Master Bathroom Spa Remodel",
            "Minimalist Studio Redesign", "Smart Home Office Integration", "Family Playroom Revitalization", "Eco-friendly Kitchen Retrofit",
            "Rustic Cabin Interior Refresh", "Urban Loft Industrial Makeover", "Luxury Bathroom Retile and Remodel", "Vintage Style Dining Room Upgrade"
    );

    private final List<String> roomNames = Arrays.asList(
            "Kitchen", "Bathroom", "Living Room", "Bedroom", "Garage", "Dining Room",
            "Office", "Basement", "Attic", "Patio", "Closet", "Hallway", "Laundry Room",
            "Sunroom", "Home Gym", "Pantry", "Mudroom", "Game Room", "Wine Cellar", "Front Porch"
    );

    /**
     * Map of task title to its exact description to ensure consistency.
     */
    private final Map<String, String> taskMap = Map.ofEntries(
            Map.entry("Paint Walls", "Apply two coats of paint to all interior walls."),
            Map.entry("Install Cabinets", "Remove existing cabinets and install new soft-close units with hardware."),
            Map.entry("Replace Flooring", "Fix subfloor imperfections then lay luxury vinyl plank flooring across the entire room."),
            Map.entry("Upgrade Lighting", "Upgrade ceiling and wall fixtures to energy-efficient LEDs with dimmers."),
            Map.entry("Landscape Garden", "Plant shrubs and install mulch in the front yard area."),
            Map.entry("Install Insulation", "Add R-13 insulation to attic walls and ceilings for better thermal performance."),
            Map.entry("Retile Shower", "Remove old tile and re-tile the shower stall with slip-resistant porcelain."),
            Map.entry("Assemble Furniture", "Assemble and arrange Scandinavian-style furniture for optimal use of space."),
            Map.entry("Mount TV", "Mount a 55-inch TV securely on the living room wall and conceal wires."),
            Map.entry("Install Smart Thermostat", "Install a Wi-Fi enabled thermostat and configure programming schedules."),
            Map.entry("Refinish Hardwood Floors", "Sand, stain, and seal hardwood floors to a matte finish."),
            Map.entry("Repair Drywall", "Patch holes and smooth drywall joints before painting."),
            Map.entry("Replace Windows", "Replace all window units with double-glazed frames for insulation."),
            Map.entry("Seal Garage Floor", "Seal and epoxy the garage floor for durability and easy cleaning."),
            Map.entry("Build Deck", "Construct a timber deck with railings and composite decking boards."),
            Map.entry("Paint Trim", "Prime and paint all trim around doors and windows."),
            Map.entry("Sand and Stain Deck", "Sand and stain the outdoor deck, then seal for weather protection."),
            Map.entry("Install Kitchen Backsplash", "Install a decorative tile backsplash behind the kitchen counters."),
            Map.entry("Install Mosaic Backsplash", "Install mosaic tile backsplash behind kitchen counters with grout sealing."),
            Map.entry("Upgrade Bathroom Fixtures", "Upgrade the sink, faucet, and showerhead fixtures in the bathroom."),
            Map.entry("Install New Doors", "Install solid-core interior doors with new hardware knobs and hinges."),
            Map.entry("Install Solar Panels", "Install photovoltaic solar panels on the roof with proper mounting and wiring."),
            Map.entry("Upgrade HVAC", "Replace old HVAC unit with a high-efficiency model and configure thermostat controls."),
            Map.entry("Lay Carpet", "Install plush wall-to-wall carpet with moisture-resistant underlay."),
            Map.entry("Install Smart Locks", "Fit keyless smart lock system on main entry doors and integrate with home network."),
            Map.entry("Install Security System", "Install motion sensors, cameras, and alarm system connected to monitoring service."),
            Map.entry("Build Pergola", "Construct a wooden pergola in the backyard with weather-treated beams."),
            Map.entry("Install French Doors", "Install double French doors with glass panes and adjustable blinds."),
            Map.entry("Refinish Bathroom Vanity", "Sand, repaint, and seal the bathroom vanity cabinets and countertop."),
            Map.entry("Install Skylights", "Cut roof openings and install skylight windows with flashing and seals."),
            Map.entry("Install Ceiling Fan", "Mount ceiling fan in bedroom and connect to existing wiring."),
            Map.entry("Replace Bulbs", "Replace all light bulbs with energy-efficient LED bulbs."),
            Map.entry("Clean Gutters", "Clean and clear gutters of debris and check for damage."),
            Map.entry("Paint Exterior", "Apply exterior-grade paint to all external walls and trim."),
            Map.entry("Power Wash Deck", "Power wash the deck surface to remove dirt and mildew."),
            Map.entry("Seal Driveway", "Apply sealant to concrete driveway to protect against weather.")
    );

    private final List<LocalDate> possibleDates = Arrays.asList(
            LocalDate.now().plusDays(1),
            LocalDate.now().plusDays(2),
            LocalDate.now().plusDays(5),
            LocalDate.now().plusDays(10),
            LocalDate.now().plusMonths(1),
            LocalDate.now().plusMonths(3)
    );

    private final List<String> tagNames = Arrays.asList(
            "maintenance", "urgent", "electrical", "plumbing", "painting", "flooring", "carpentry",
            "lighting", "landscaping", "decor", "insulation", "tiles", "roofing", "garden", "security",
            "smart-home", "sustainability", "hvac", "roofing", "patio", "gym", "pantry", "mudroom",
            "waterproofing", "cleaning", "storage", "power-wash"
    );

    @Autowired
    private AccountService accountService;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private TagService tagService;

    @Autowired
    private StreamService streamService;

    @Autowired
    private TransactionService transactionService;
    @Autowired
    private AccountRepository accountRepository;

    @Override
    public void run(ApplicationArguments args) {
        Account account1 = addDefaultAccount("john@example.com", "john", "j", "P4$$word", "ROLE_CONFIRMED", "johnnyboy88", null, false);
        account1.setWalletBalance(10000);
        Account account2 = addDefaultAccount("jane@example.com", "jane", "j", "P4$$word", "ROLE_CONFIRMED", "janesmith99", null, false);
        account2.setWalletBalance(10000);
        addDefaultAccount("bob@example.com", "bob", "b", "P4$$word", "ROLE_UNCONFIRMED", "bobslayer44", null, false);

        addTestData(account1, false);
        addTestData(account2, false);
        addTestData(account1, true);
        addTestData(account2, true);

        initSubscriberAccounts(account1, account2);
        initMockTransactions(account1, account2);
        initStudentAccounts();

        Account bigfootAccount = addDefaultAccount("big@foot.com", "Big", "Foot", "P4$$word", "ROLE_CONFIRMED", "bigfoot123", "/images/bigfoot.png", true);
        addTestData(bigfootAccount, true);
        addSensicalStreamData(bigfootAccount);
    }

    /**
     * Seeds a set of demo accounts with public profiles and varied subscriber counts.
     * Adds account1, account2, and several default accounts to a list,
     * marks them as public, and assigns each account a deterministic number of subscribers
     * (e.g. 0, 5, 10, 20, 25) for testing/demo purposes.
     *
     * @param account1 first account to include
     * @param account2 second account to include
     */
    public void initSubscriberAccounts(Account account1, Account account2) {
        List<Account> all = Stream.of(
                account1, account2,
                addDefaultAccount("alice@example.com","Alice","Brown","P4$$word","ROLE_CONFIRMED","aliceb23",
                        "/images/example_stream_thumbnails/Bigfoot_Arrested_at_Airport_Sings.png", true),
                addDefaultAccount("bobbio@example.com","Bob","Miller","P4$$word","ROLE_CONFIRMED","bobmiller42",
                        "/images/example_stream_thumbnails/Bigfoot_Clocking.png", true),
                addDefaultAccount("chris@example.com","Chris","Johnson","P4$$word","ROLE_CONFIRMED","chrisj77",
                        "/images/example_stream_thumbnails/Bigfoot_Coders_Only_Plans_Spike.png", true),
                addDefaultAccount("david@example.com","David","Lee","P4$$word","ROLE_CONFIRMED","dlee33",
                        "/images/example_stream_thumbnails/Bigfoot_Budget.png", true),
                addDefaultAccount("ella@example.com","Ella","Taylor","P4$$word","ROLE_CONFIRMED","ellat98",
                        "/images/example_stream_thumbnails/Bigfoot_DIY.png", true),
                addDefaultAccount("frank@example.com","Frank","Anderson","P4$$word","ROLE_CONFIRMED","frankyA12",
                        "/images/example_stream_thumbnails/Bigfoot_Chatting.png", true),
                addDefaultAccount("grace@example.com","Grace","Moore","P4$$word","ROLE_CONFIRMED","gracemoore9",
                        "/images/example_stream_thumbnails/Bigfoot_DIY_2.png", true),
                addDefaultAccount("harry@example.com","Harry","King","P4$$word","ROLE_CONFIRMED","hking44",
                        "/images/example_stream_thumbnails/Bigfoot_DIY_3.png", true),
                addDefaultAccount("isla@example.com","Isla","Young","P4$$word","ROLE_CONFIRMED","islayy",
                        "/images/example_stream_thumbnails/Bigfoot_DIY_4.png", true),
                addDefaultAccount("jack@example.com","Jack","Walker","P4$$word","ROLE_CONFIRMED","jackwalk88",
                        "/images/example_stream_thumbnails/Bigfoot_EEFFOC.png", true),
                addDefaultAccount("kate@example.com","Kate","Hall","P4$$word","ROLE_CONFIRMED","katiehall11",
                        "/images/example_stream_thumbnails/Bigfoot_HeSaid.png", true),
                addDefaultAccount("liam@example.com","Liam","Harris","P4$$word","ROLE_CONFIRMED","liamh22",
                        "/images/example_stream_thumbnails/Bigfoot_Hosts_Podcast_Roasts_Guest.png", true),
                addDefaultAccount("mia@example.com","Mia","Nelson","P4$$word","ROLE_CONFIRMED","mianelson01",
                        "/images/example_stream_thumbnails/Bigfoot_Material_Spotlight.png", true),
                addDefaultAccount("noah@example.com","Noah","Baker","P4$$word","ROLE_CONFIRMED","noahb55",
                        "/images/example_stream_thumbnails/Bigfoot_Hosts_Yeti_Podcast.png", true),
                addDefaultAccount("olivia@example.com","Olivia","Scott","P4$$word","ROLE_CONFIRMED","oliviasc99",
                        "/images/example_stream_thumbnails/Bigfoot_Livestream_Mute_Confusion.png", true),
                addDefaultAccount("paul@example.com","Paul","Adams","P4$$word","ROLE_CONFIRMED","pauladams31",
                        "/images/example_stream_thumbnails/Bigfoot_NeedSumMilk.png", true),
                addDefaultAccount("quinn@example.com","Quinn","Mitchell","P4$$word","ROLE_CONFIRMED","quinnm8",
                        "/images/example_stream_thumbnails/Bigfoot_Prefers_Claude_Over_Gemini.png", true),
                addDefaultAccount("ruby@example.com","Ruby","Campbell","P4$$word","ROLE_CONFIRMED","rubyc_73",
                        "/images/example_stream_thumbnails/Bigfoot_RightBehindMe.png", true),
                addDefaultAccount("sam@example.com","Sam","Wright","P4$$word","ROLE_CONFIRMED","samwrightx",
                        "/images/example_stream_thumbnails/Bigfoot_s_HTML_Frustration.png", true),
                addDefaultAccount("tina@example.com","Tina","Stewart","P4$$word","ROLE_CONFIRMED","tinastew4",
                        "/images/example_stream_thumbnails/Bigfoot_s_Leaky_Hallway_Rant.png", true),
                addDefaultAccount("aaron@example.com","Aaron","Reed","P4$$word","ROLE_CONFIRMED","aaronreed7", null, true),
                addDefaultAccount("brianna@example.com","Brianna","Cole","P4$$word","ROLE_CONFIRMED","briannacole", null, true),
                addDefaultAccount("chloe@example.com","Chloe","Ng","P4$$word","ROLE_CONFIRMED","chloeng", null, true),
                addDefaultAccount("daniel@example.com","Daniel","Turner","P4$$word","ROLE_CONFIRMED","danturner90", null, true),
                addDefaultAccount("emma@example.com","Emma","Lewis","P4$$word","ROLE_CONFIRMED","emmalewis", null, true),
                addDefaultAccount("frank@example.com","Frank","Young","P4$$word","ROLE_CONFIRMED","franky1", null, true),
                addDefaultAccount("victor@example.com","Victor","Hayes","P4$$word","ROLE_CONFIRMED","victorhayes", null, true),
                addDefaultAccount("wendy@example.com","Wendy","Park","P4$$word","ROLE_CONFIRMED","wendypark", null, true),
                addDefaultAccount("xavier@example.com","Xavier","Lopez","P4$$word","ROLE_CONFIRMED","xlopez", null, true),
                addDefaultAccount("yasmine@example.com","Yasmine","Khan","P4$$word","ROLE_CONFIRMED","yasminek", null, true),
                addDefaultAccount("zach@example.com","Zach","Morris","P4$$word","ROLE_CONFIRMED","zachmorris", null, true),
                addDefaultAccount("oliver@example.com","Oliver","Frost","P4$$word","ROLE_CONFIRMED","oliverfrost", null, true),
                addDefaultAccount("peter@example.com","Peter","Griffin","P4$$word","ROLE_CONFIRMED","petergriff77", null, true),
                addDefaultAccount("sophie@example.com","Sophie","Evans","P4$$word","ROLE_CONFIRMED","sophieev99", null, true),
                addDefaultAccount("lucas@example.com","Lucas","Nguyen","P4$$word","ROLE_CONFIRMED","lucasng13", null, true),
                addDefaultAccount("hannah@example.com","Hannah","Bell","P4$$word","ROLE_CONFIRMED","hannahbell", null, true),
                addDefaultAccount("ethan@example.com","Ethan","Clark","P4$$word","ROLE_CONFIRMED","ethanclark8", null, true),
                addDefaultAccount("zoe@example.com","Zoe","Murray","P4$$word","ROLE_CONFIRMED","zoemurray", null, true),
                addDefaultAccount("mark@example.com","Mark","Gray","P4$$word","ROLE_CONFIRMED","markgrayx", null, true),
                addDefaultAccount("nina@example.com","Nina","Hunt","P4$$word","ROLE_CONFIRMED","ninahunt9", null, true),
                addDefaultAccount("brad@example.com","Brad","Hill","P4$$word","ROLE_CONFIRMED","bradhill23", null, true),
                addDefaultAccount("claire@example.com","Claire","Wood","P4$$word","ROLE_CONFIRMED","clairewood", null, true),
                addDefaultAccount("george@example.com","George","Ward","P4$$word","ROLE_CONFIRMED","georgeward1", null, true),
                addDefaultAccount("ivy@example.com","Ivy","Stone","P4$$word","ROLE_CONFIRMED","ivystone88", null, true),
                addDefaultAccount("kevin@example.com","Kevin","Fox","P4$$word","ROLE_CONFIRMED","kevinfox3", null, true),
                addDefaultAccount("laura@example.com","Laura","Shaw","P4$$word","ROLE_CONFIRMED","laurashaw", null, true),
                addDefaultAccount("max@example.com","Max","Coleman","P4$$word","ROLE_CONFIRMED","maxcoleman", null, true),
                addDefaultAccount("nathan@example.com","Nathan","Price","P4$$word","ROLE_CONFIRMED","nateprice", null, true),
                addDefaultAccount("olga@example.com","Olga","Diaz","P4$$word","ROLE_CONFIRMED","olgadiaz", null, true),
                addDefaultAccount("paige@example.com","Paige","Fisher","P4$$word","ROLE_CONFIRMED","paigefish", null, true),
                addDefaultAccount("rachel@example.com","Rachel","Lawson","P4$$word","ROLE_CONFIRMED","rachellaw", null, true),
                addDefaultAccount("steve@example.com","Steve","Knight","P4$$word","ROLE_CONFIRMED","steveknight", null, true),
                addDefaultAccount("terry@example.com","Terry","Bishop","P4$$word","ROLE_CONFIRMED","terryb99", null, true),
                addDefaultAccount("ursula@example.com","Ursula","Sharp","P4$$word","ROLE_CONFIRMED","ursulasharp", null, true),
                addDefaultAccount("victoria@example.com","Victoria","Lane","P4$$word","ROLE_CONFIRMED","victorial", null, true),
                addDefaultAccount("will@example.com","Will","Dixon","P4$$word","ROLE_CONFIRMED","willdixon", null, true),
                addDefaultAccount("xena@example.com","Xena","Abbott","P4$$word","ROLE_CONFIRMED","xenaabbott", null, true),
                addDefaultAccount("yasmin@example.com","Yasmin","Craig","P4$$word","ROLE_CONFIRMED","yasminc", null, true),
                addDefaultAccount("zeke@example.com","Zeke","Baldwin","P4$$word","ROLE_CONFIRMED","zekebald", null, true),
                addDefaultAccount("mason@example.com","Mason","Knight","P4$$word","ROLE_CONFIRMED","masonk", null, true),
                addDefaultAccount("julia@example.com","Julia","Dawson","P4$$word","ROLE_CONFIRMED","juliadawson", null, true),
                addDefaultAccount("felix@example.com","Felix","Sims","P4$$word","ROLE_CONFIRMED","felixsims", null, true),
                addDefaultAccount("adrian@example.com","Adrian","Ford","P4$$word","ROLE_CONFIRMED","adrianford", null, true),
                addDefaultAccount("bella@example.com","Bella","Hart","P4$$word","ROLE_CONFIRMED","bellahart", null, true),
                addDefaultAccount("carter@example.com","Carter","Reeves","P4$$word","ROLE_CONFIRMED","carterreeves", null, true),
                addDefaultAccount("daisy@example.com","Daisy","Sutton","P4$$word","ROLE_CONFIRMED","daisysutton", null, true),
                addDefaultAccount("elliot@example.com","Elliot","West","P4$$word","ROLE_CONFIRMED","elliotwest", null, true),
                addDefaultAccount("faith@example.com","Faith","Owen","P4$$word","ROLE_CONFIRMED","faithowen", null, true),
                addDefaultAccount("gavin@example.com","Gavin","Burke","P4$$word","ROLE_CONFIRMED","gavinburke", null, true),
                addDefaultAccount("hazel@example.com","Hazel","Rhodes","P4$$word","ROLE_CONFIRMED","hazelrhodes", null, true),
                addDefaultAccount("ian@example.com","Ian","Walsh","P4$$word","ROLE_CONFIRMED","ianwalsh", null, true),
                addDefaultAccount("jasmine@example.com","Jasmine","Perry","P4$$word","ROLE_CONFIRMED","jasmineperry", null, true),
                addDefaultAccount("kyle@example.com","Kyle","Douglas","P4$$word","ROLE_CONFIRMED","kyledouglas", null, true),
                addDefaultAccount("leah@example.com","Leah","Fleming","P4$$word","ROLE_CONFIRMED","leahfleming", null, true),
                addDefaultAccount("maria@example.com","Maria","Chapman","P4$$word","ROLE_CONFIRMED","mariachap", null, true),
                addDefaultAccount("nora@example.com","Nora","Sanders","P4$$word","ROLE_CONFIRMED","norasanders", null, true),
                addDefaultAccount("oscar@example.com","Oscar","Reid","P4$$word","ROLE_CONFIRMED","oscarreid", null, true),
                addDefaultAccount("piper@example.com","Piper","Austin","P4$$word","ROLE_CONFIRMED","piperaustin", null, true),
                addDefaultAccount("ryan@example.com","Ryan","Stevens","P4$$word","ROLE_CONFIRMED","ryanstevens", null, true),
                addDefaultAccount("scarlett@example.com","Scarlett","Dean","P4$$word","ROLE_CONFIRMED","scarlettdean", null, true),
                addDefaultAccount("tyler@example.com","Tyler","Poole","P4$$word","ROLE_CONFIRMED","tylerpoole", null, true),
                addDefaultAccount("violet@example.com","Violet","Banks","P4$$word","ROLE_CONFIRMED","violetbanks", null, true),
                addDefaultAccount("alfie@example.com","Alfie","Parker","P4$$word","ROLE_CONFIRMED","alfieparker", null, true),
                addDefaultAccount("beatrice@example.com","Beatrice","Reed","P4$$word","ROLE_CONFIRMED","beareed", null, true),
                addDefaultAccount("caleb@example.com","Caleb","Knight","P4$$word","ROLE_CONFIRMED","calebk", null, true),
                addDefaultAccount("delilah@example.com","Delilah","Foster","P4$$word","ROLE_CONFIRMED","delilahf", null, true),
                addDefaultAccount("edward@example.com","Edward","Moss","P4$$word","ROLE_CONFIRMED","edmoss", null, true),
                addDefaultAccount("frida@example.com","Frida","Quinn","P4$$word","ROLE_CONFIRMED","fridaq", null, true),
                addDefaultAccount("gabriel@example.com","Gabriel","Snow","P4$$word","ROLE_CONFIRMED","gabesnow", null, true),
                addDefaultAccount("harriet@example.com","Harriet","Coleman","P4$$word","ROLE_CONFIRMED","harrietc", null, true),
                addDefaultAccount("isaac@example.com","Isaac","Barrett","P4$$word","ROLE_CONFIRMED","isaacb", null, true),
                addDefaultAccount("josh@example.com","Josh","Nolan","P4$$word","ROLE_CONFIRMED","joshnolan", null, true),
                addDefaultAccount("katie@example.com","Katie","Sharp","P4$$word","ROLE_CONFIRMED","katiesharp", null, true),
                addDefaultAccount("louis@example.com","Louis","Bennett","P4$$word","ROLE_CONFIRMED","louisb", null, true),
                addDefaultAccount("maggie@example.com","Maggie","Pearce","P4$$word","ROLE_CONFIRMED","maggiep", null, true),
                addDefaultAccount("niko@example.com","Niko","Fraser","P4$$word","ROLE_CONFIRMED","nikof", null, true),
                addDefaultAccount("opal@example.com","Opal","Vaughn","P4$$word","ROLE_CONFIRMED","opalv", null, true),
                addDefaultAccount("phoebe@example.com","Phoebe","Blake","P4$$word","ROLE_CONFIRMED","phoebeb", null, true),
                addDefaultAccount("quentin@example.com","Quentin","Rhodes","P4$$word","ROLE_CONFIRMED","quentinr", null, true),
                addDefaultAccount("rosie@example.com","Rosie","Ellis","P4$$word","ROLE_CONFIRMED","rosiee", null, true),
                addDefaultAccount("sebastian@example.com","Sebastian","Long","P4$$word","ROLE_CONFIRMED","seblong", null, true)
        ).filter(Objects::nonNull).toList();

        all.forEach(a -> a.setIsPrivate(false));

        int[] buckets = {0, 5, 10, 20, 25};

        // Iterate through account list and apply varied subscriber accounts
        for (Account target : all) {
            int bucket = Math.floorMod(target.getUsername().hashCode(), buckets.length);
            int desired = Math.min(buckets[bucket], all.size() - 1);

            List<Account> candidates = new ArrayList<>(all);
            candidates.remove(target);

            int offset = Math.floorMod(target.getEmail().hashCode(), candidates.size());
            Collections.rotate(candidates, offset);

            for (int i = 0; i < desired; i++) {
                Account subscriber = candidates.get(i);
                linkSubscription(subscriber, target);
            }
        }

    }

    public void initStudentAccounts() {
        List<Account> all = Stream.of(
                addDefaultAccount("lbu57@uclive.ac.nz","Luke","Burton","1","ROLE_CONFIRMED","lbu57", null, true),
                addDefaultAccount("lja128@uclive.ac.nz","Lydia","Jackson","1","ROLE_CONFIRMED","lja128", null, true),
                addDefaultAccount("cme110@uclive.ac.nz","Calan","Meechang","1","ROLE_CONFIRMED","cme110", null, true),
                addDefaultAccount("dhl28@uclive.ac.nz","Dong","Lee","1","ROLE_CONFIRMED","dhl28", null, true),
                addDefaultAccount("for21@uclive.ac.nz","Fergus","Ord","1","ROLE_CONFIRMED","for21", null, true),
                addDefaultAccount("epl31@uclive.ac.nz","Ethan","Plieger","1","ROLE_CONFIRMED","epl31", null, true),
                addDefaultAccount("mga138@uclive.ac.nz","Martyn","Gascoigne","1","ROLE_CONFIRMED","mga138", null, true),
                addDefaultAccount("hbo51@uclive.ac.nz","Hannah","Botting","1","ROLE_CONFIRMED","hbo51", null, true),
                addDefaultAccount("yki25@uclive.ac.nz","Yoonjae","Kim","1","ROLE_CONFIRMED","yki25", null, true),
                addDefaultAccount("the82@uclive.ac.nz","Tannin","Heeley","1","ROLE_CONFIRMED","the82", null, true),
                addDefaultAccount("spa257@uclive.ac.nz","Suyeon","Park","1","ROLE_CONFIRMED","spa257", null, true),
                addDefaultAccount("fke20@uclive.ac.nz","Finley","Keating","1","ROLE_CONFIRMED","fke20", null, true),
                addDefaultAccount("psa94@uclive.ac.nz","Penelope","Sampson","1","ROLE_CONFIRMED","psa94", null, true),
                addDefaultAccount("scu39@uclive.ac.nz","Samuel","Cummins","1","ROLE_CONFIRMED","scu39", null, true),
                addDefaultAccount("cbr159@uclive.ac.nz","Cole","Bramwell","1","ROLE_CONFIRMED","cbr159", null, true),
                addDefaultAccount("cta108@uclive.ac.nz","Caitlin","Tam","1","ROLE_CONFIRMED","cta108", null, true),
                addDefaultAccount("jsh249@uclive.ac.nz","Jacob","Sheridan","1","ROLE_CONFIRMED","jsh249", null, true),
                addDefaultAccount("wst44@uclive.ac.nz","Wen","Thong","1","ROLE_CONFIRMED","wst44", null, true),
                addDefaultAccount("asi160@uclive.ac.nz","Abilash","Sivasith","1","ROLE_CONFIRMED","asi160", null, true),
                addDefaultAccount("kir21@uclive.ac.nz","Katherine","Irving Seguel","1","ROLE_CONFIRMED","kir21", null, true),
                addDefaultAccount("awi218@uclive.ac.nz","Alexander","Wilson","1","ROLE_CONFIRMED","awi218", null, true),
                addDefaultAccount("oba43@uclive.ac.nz","Oliver","Barclay","1","ROLE_CONFIRMED","oba43", null, true),
                addDefaultAccount("jpe85@uclive.ac.nz","Jacobus","Etsebeth","1","ROLE_CONFIRMED","jpe85", null, true),
                addDefaultAccount("dco119@uclive.ac.nz","Dylan","Costello","1","ROLE_CONFIRMED","dco119", null, true),
                addDefaultAccount("lha189@uclive.ac.nz","Luke","Hallett","1","ROLE_CONFIRMED","lha189", null, true),
                addDefaultAccount("tgu39@uclive.ac.nz","Takudzwanashe","Gumbo","1","ROLE_CONFIRMED","tgu39", null, true),
                addDefaultAccount("bir17@uclive.ac.nz","Benjamin","Irvine","1","ROLE_CONFIRMED","bir17", null, true),
                addDefaultAccount("cea73@uclive.ac.nz","Conor","Eager","1","ROLE_CONFIRMED","cea73", null, true),
                addDefaultAccount("wti17@uclive.ac.nz","William","Tingey","1","ROLE_CONFIRMED","wti17", null, true),
                addDefaultAccount("mru50@uclive.ac.nz","Max","Russell","1","ROLE_CONFIRMED","mru50", null, true),
                addDefaultAccount("lmu58@uclive.ac.nz","Levi","Murdoch","1","ROLE_CONFIRMED","lmu58", null, true),
                addDefaultAccount("msh254@uclive.ac.nz","Max","Shi","1","ROLE_CONFIRMED","msh254", null, true),
                addDefaultAccount("nsm96@uclive.ac.nz","Nathan","Smith","1","ROLE_CONFIRMED","nsm96", null, true),
                addDefaultAccount("fbr42@uclive.ac.nz","Finn","Brown","1","ROLE_CONFIRMED","fbr42", null, true),
                addDefaultAccount("dsp64@uclive.ac.nz","Dylan","Spackman","1","ROLE_CONFIRMED","dsp64", null, true),
                addDefaultAccount("gho74@uclive.ac.nz","Gordon","Homewood","1","ROLE_CONFIRMED","gho74", null, true),
                addDefaultAccount("sco207@uclive.ac.nz","Sophia","Copley","1","ROLE_CONFIRMED","sco207", null, true),
                addDefaultAccount("jku46@uclive.ac.nz","Jack","Kuruvilla","1","ROLE_CONFIRMED","jku46", null, true),
                addDefaultAccount("chi125@uclive.ac.nz","Corey","Hines","1","ROLE_CONFIRMED","chi125", null, true),
                addDefaultAccount("msc196@uclive.ac.nz","Matthew","Schwartfeger","1","ROLE_CONFIRMED","msc196", null, true),
                addDefaultAccount("jli395@uclive.ac.nz","James","Li","1","ROLE_CONFIRMED","jli395", null, true),
                addDefaultAccount("mwi158@uclive.ac.nz","Matthew","Wills","1","ROLE_CONFIRMED","mwi158", null, true),
                addDefaultAccount("hpe45@uclive.ac.nz","Heather","Peter","1","ROLE_CONFIRMED","hpe45", null, true),
                addDefaultAccount("yzh428@uclive.ac.nz","Yuhao","Zhang","1","ROLE_CONFIRMED","yzh428", null, true),
                addDefaultAccount("ach331@uclive.ac.nz","Abhisekh","Chand","1","ROLE_CONFIRMED","ach331", null, true),
                addDefaultAccount("jgu73@uclive.ac.nz","Jack","Guard","1","ROLE_CONFIRMED","jgu73", null, true),
                addDefaultAccount("jlc185@uclive.ac.nz","Jake","Connolly","1","ROLE_CONFIRMED","jlc185", null, true),
                addDefaultAccount("rha206@uclive.ac.nz","Ryan","Hamilton","1","ROLE_CONFIRMED","rha206", null, true),
                addDefaultAccount("rdu46@uclive.ac.nz","Rafe","Dunlop","1","ROLE_CONFIRMED","rdu46", null, true),
                addDefaultAccount("mot30@uclive.ac.nz","Mason","Ott","1","ROLE_CONFIRMED","mot30", null, true),
                addDefaultAccount("tpa128@uclive.ac.nz","Theodore","Parker","1","ROLE_CONFIRMED","tpa128", null, true),
                addDefaultAccount("sre114@uclive.ac.nz","Sean","Reitsma","1","ROLE_CONFIRMED","sre114", null, true),
                addDefaultAccount("mpe133@uclive.ac.nz","Mitchell","Perrin","1","ROLE_CONFIRMED","mpe133", null, true),
                addDefaultAccount("pam135@uclive.ac.nz","Puteri Meor Ahmad","Isharra","1","ROLE_CONFIRMED","pam135", null, true),
                addDefaultAccount("wtu20@uclive.ac.nz","William","Turner","1","ROLE_CONFIRMED","wtu20", null, true),
                addDefaultAccount("dmo118@uclive.ac.nz","Devana","Monguchi","1","ROLE_CONFIRMED","dmo118", null, true),
                addDefaultAccount("ach336@uclive.ac.nz","Alexander","Cheals","1","ROLE_CONFIRMED","ach336", null, true),
                addDefaultAccount("nsr36@uclive.ac.nz","Krishna","Sridhar","1","ROLE_CONFIRMED","nsr36", null, true),
                addDefaultAccount("drk35@uclive.ac.nz","Du","Kim","1","ROLE_CONFIRMED","drk35", null, true),
                addDefaultAccount("cwi153@uclive.ac.nz","Callum","Wishart","1","ROLE_CONFIRMED","cwi153", null, true),
                addDefaultAccount("mle150@uclive.ac.nz","Morgan","Lee","1","ROLE_CONFIRMED","mle150", null, true),
                addDefaultAccount("lar93@uclive.ac.nz","Luke","Armstrong","1","ROLE_CONFIRMED","lar93", null, true),
                addDefaultAccount("hmn38@uclive.ac.nz","Ha","Nguyen","1","ROLE_CONFIRMED","hmn38", null, true),
                addDefaultAccount("hto34@uclive.ac.nz","Hayden","Topperwien","1","ROLE_CONFIRMED","hto34", null, true),
                addDefaultAccount("yfa50@uclive.ac.nz","Yuvraj","Fagotra","1","ROLE_CONFIRMED","yfa50", null, true),
                addDefaultAccount("dwi79@uclive.ac.nz","David","Williamson","1","ROLE_CONFIRMED","dwi79", null, true),
                addDefaultAccount("ima97@uclive.ac.nz","Isaac","Macdonald","1","ROLE_CONFIRMED","ima97", null, true),
                addDefaultAccount("hgr82@uclive.ac.nz","Hannah","Grace","1","ROLE_CONFIRMED","hgr82", null, true),
                addDefaultAccount("amc510@uclive.ac.nz","Angus","McDougall","1","ROLE_CONFIRMED","amc510", null, true),
                addDefaultAccount("aka257@uclive.ac.nz","Akash","Kadavil Shaju","1","ROLE_CONFIRMED","aka257", null, true),
                addDefaultAccount("ara269@uclive.ac.nz","Arien","Rassoul Khomeini","1","ROLE_CONFIRMED","ara269", null, true),
                addDefaultAccount("ale155@uclive.ac.nz","Anh","Le","1","ROLE_CONFIRMED","ale155", null, true),
                addDefaultAccount("sbe119@uclive.ac.nz","Samuel","Beattie","1","ROLE_CONFIRMED","sbe119", null, true),
                addDefaultAccount("jmi157@uclive.ac.nz","Jake","Miller","1","ROLE_CONFIRMED","jmi157", null, true),
                addDefaultAccount("lme79@uclive.ac.nz","Lewis","Meates","1","ROLE_CONFIRMED","lme79", null, true),
                addDefaultAccount("jcl186@uclive.ac.nz","Julia","Clade","1","ROLE_CONFIRMED","jcl186", null, true),
                addDefaultAccount("fbl24@uclive.ac.nz","Felix","Blanchard","1","ROLE_CONFIRMED","fbl24", null, true),
                addDefaultAccount("cco139@uclive.ac.nz","Caleb","Cooper","1","ROLE_CONFIRMED","cco139", null, true),
                addDefaultAccount("tho116@uclive.ac.nz","Tyla","Holmes","1","ROLE_CONFIRMED","tho116", null, true),
                addDefaultAccount("sle159@uclive.ac.nz","Steven","Leishman","1","ROLE_CONFIRMED","sle159", null, true),
                addDefaultAccount("anm76@uclive.ac.nz","Amiele","Miguel","1","ROLE_CONFIRMED","anm76", null, true),
                addDefaultAccount("amc525@uclive.ac.nz","Alexandra","McLauchlan","1","ROLE_CONFIRMED","amc525", null, true),
                addDefaultAccount("jmu96@uclive.ac.nz","Justin","Muirhead","1","ROLE_CONFIRMED","jmu96", null, true),
                addDefaultAccount("aur20@uclive.ac.nz","Alejandro","Urli","1","ROLE_CONFIRMED","aur20", null, true),
                addDefaultAccount("rto52@uclive.ac.nz","Rinlada","Tolley","1","ROLE_CONFIRMED","rto52", null, true),
                addDefaultAccount("lst89@uclive.ac.nz","Luke","Stynes","1","ROLE_CONFIRMED","lst89", null, true),
                addDefaultAccount("miguel.morales@canterbury.ac.nz","Miguel","Morales","1","ROLE_CONFIRMED","mmorales", null, true),
                addDefaultAccount("matthew.minish@pg.canterbury.ac.nz","Matthew","Minish","1","ROLE_CONFIRMED","mminish", null, true),
                addDefaultAccount("pja135@uclive.ac.nz","Paratene","Jackson","1","ROLE_CONFIRMED","pja135", null, true),
                addDefaultAccount("ihi17@uclive.ac.nz","Bella","Hill","1","ROLE_CONFIRMED","ihi17", null, true),
                addDefaultAccount("fabian.gilson@canterbury.ac.nz","Fabian","Gilson","1","ROLE_CONFIRMED","fgilson", null, true),
                addDefaultAccount("april.clarke@pg.canterbury.ac.nz","April","Clarke","1","ROLE_CONFIRMED","aclarke", null, true),
                addDefaultAccount("marina.filipovic@canterbury.ac.nz","Marina","Filipovic","1","ROLE_CONFIRMED","mfilipovic", null, true),
                addDefaultAccount("rca128@uclive.ac.nz","Ruby","Campbell-Stokes","1","ROLE_CONFIRMED","rca128", null, true),
                addDefaultAccount("nfa44@uclive.ac.nz","Niel","Alombro","1","ROLE_CONFIRMED","nfa44", null, true)

        ).filter(Objects::nonNull).toList();

        Account streamer = accountService.getAccountByEmail("kai@cent.co.nz");

        for (Account target : all) {
            accountService.subscribe(target, streamer);
        }
    }


    /**
     * Ensure both sides of the relationship are kept in sync and avoid duplicates/self-subs.
     * */
    private void linkSubscription(Account subscriber, Account target) {
        if (subscriber == null || target == null || subscriber == target) return;

        if (!target.getSubscribers().contains(subscriber)) {
            target.getSubscribers().add(subscriber);
        }
        if (!subscriber.getSubscribedAccounts().contains(target)) {
            subscriber.getSubscribedAccounts().add(target);
        }
    }

    public void initMockTransactions(Account account1, Account account2) {
        Account user = account1 != null ? account1 : accountService.getAccountByEmail("john@example.com");
        Account other = account2 != null ? account2 : accountService.getAccountByEmail("jane@example.com");

        if (user == null || other == null) {
            logger.warn("Default accounts not available, skipping mock transactions");
            return;
        }

        createMockTransactions(user, other);
    }

    /**
     * A temporary method to create mock transactions to display on the html for visual debugging
     * @param userAccount the current user's account
     * @param other another account just for creating these transactions
     */
    public void createMockTransactions(Account userAccount, Account other) {
        // Makes transactions across a period of time to check date filter
        Transaction t1 = transactionService.makeTopUpTransaction(userAccount, 15000L);
        t1.setTransactionDateTime(LocalDateTime.now().minusHours(1));
        transactionService.saveTransaction(t1);

        Transaction t2 = transactionService.makeTopUpTransaction(userAccount, 25000L);
        t2.setTransactionDateTime(LocalDateTime.now().minusHours(2));
        transactionService.saveTransaction(t2);

        Transaction t3 = transactionService.makeDonationTransaction(userAccount, other, 65L, "You deserve it!");
        t3.setTransactionDateTime(LocalDateTime.now().minusHours(3));
        transactionService.saveTransaction(t3);

        Transaction t4 = transactionService.makeDonationTransaction(userAccount, other, 105L, "You rock!!");
        t4.setTransactionDateTime(LocalDateTime.now().minusHours(4));
        transactionService.saveTransaction(t4);

        Transaction t5 = transactionService.makeDonationTransaction(other, userAccount, 1000L, "You love it!");
        t5.setTransactionDateTime(LocalDateTime.now().minusHours(5));
        transactionService.saveTransaction(t5);

        createTransactionWithDate(userAccount, other, 750L, "Amazing work!", -2);
        createTransactionWithDate(userAccount, other, 125L, "Keep it up!", -5);
        createTopUpWithDate(userAccount, 5000L, -7);

        createTransactionWithDate(other, userAccount, 200L, "Great content!", -10);
        createTransactionWithDate(userAccount, other, 500L, "Thanks for the tips", -14);
        createTopUpWithDate(other, 3000L, -16);
        createTransactionWithDate(other, userAccount, 300L, "Awesome tutorial!", -20);
        createTransactionWithDate(userAccount, other, 800L, "Well deserved", -25);

        createTransactionWithDate(other, userAccount, 150L, "Fantastic stream!", -35);
        createTopUpWithDate(userAccount, 8000L, -40);
        createTransactionWithDate(userAccount, other, 900L, "Love your work", -45);
        createTransactionWithDate(other, userAccount, 250L, "Best renovation tips!", -50);
        createTopUpWithDate(other, 4500L, -55);

        createTransactionWithDate(userAccount, other, 110L, "Inspiring content", -65);
        createTransactionWithDate(other, userAccount, 180L, "Helped me so much!", -70);
        createTopUpWithDate(userAccount, 6000L, -75);
        createTransactionWithDate(userAccount, other, 950L, "Quality stream", -80);
        createTransactionWithDate(other, userAccount, 220L, "Amazing DIY tips!", -85);

        createTopUpWithDate(other, 7500L, -95);
        createTransactionWithDate(userAccount, other, 850L, "Thank you for your generous support and contribution. Your donation helps us continue our mission to make a positive impact in the community and support those in need. We truly appreciate your kindness and commitment to our cause. Together, we can accomplish great things and bring hope to many.", -100);
        createTransactionWithDate(other, userAccount, 160L, "Your tutorials are the best!", -110);
        createTopUpWithDate(userAccount, 12000L, -120);
        createTransactionWithDate(userAccount, other, 700L, "Keep creating!", -130);
        createTransactionWithDate(other, userAccount, 280L, "Learned so much from you", -140);

        createTopUpWithDate(userAccount, 9500L, -180);
        createTransactionWithDate(userAccount, other, 120L, "Early supporter here!", -190);
        createTransactionWithDate(other, userAccount, 190L, "Been following since the start", -200);

        for (int i = 0; i < 5; i++) {
            // Spread over past weeks
            createTransactionWithDate(userAccount, other, 300L, "Keep up the good work!", -2);
            createTopUpWithDate(userAccount, 750L, -4);

            createTransactionWithDate(other, userAccount, 205L, "Really useful tips!", -6);
            createTopUpWithDate(other, 600L, -7);

            createTransactionWithDate(userAccount, other, 500L, "Loved the tutorial!", -10);
            createTransactionWithDate(other, userAccount, 400L, "That was helpful!", -12);

            createTopUpWithDate(userAccount, 900L, -14);
            createTransactionWithDate(other, userAccount, 350L, "Awesome advice!", -18);

            // Older donations
            createTransactionWithDate(userAccount, other, 450L, "Always appreciate your content", -25);
            createTopUpWithDate(other, 120L, -30);

            createTransactionWithDate(userAccount, other, 600L, "Thanks again!", -40);
            createTransactionWithDate(other, userAccount, 550L, "This really helped me!", -50);
        }

        Transaction recent1 = transactionService.makeTopUpTransaction(userAccount, 400L);
        recent1.setTransactionDateTime(LocalDateTime.now().minusMinutes(30));
        transactionService.saveTransaction(recent1);

        Transaction recent2 = transactionService.makeTopUpTransaction(other, 600L);
        recent2.setTransactionDateTime(LocalDateTime.now().minusMinutes(15));
        transactionService.saveTransaction(recent2);

        Transaction recent3 = transactionService.makeDonationTransaction(other, userAccount, 550L, "Much appreciated!");
        recent3.setTransactionDateTime(LocalDateTime.now().minusMinutes(5));
        transactionService.saveTransaction(recent3);
    }

    /**
     * Creates a donation transaction with a specific date offset from today
     * @param from the account making the donation
     * @param to the account receiving the donation
     * @param amount the donation amount in cents
     * @param message the donation message
     * @param daysOffset negative number representing days in the past
     */
    private void createTransactionWithDate(Account from, Account to, long amount, String message, int daysOffset) {
        Transaction transaction = transactionService.makeDonationTransaction(from, to, amount, message);
        if (transaction != null) {
            // set the transaction date to specified offset
            LocalDateTime targetDate = LocalDateTime.now().plusDays(daysOffset);
            transaction.setTransactionDateTime(targetDate);
            transactionService.saveTransaction(transaction);
        }
    }

    /**
     * Creates a top-up transaction with a specific date offset from today
     * @param account the account to top up
     * @param amount the top-up amount in cents
     * @param daysOffset negative number representing days in the past
     */
    private void createTopUpWithDate(Account account, long amount, int daysOffset) {
        Transaction transaction = transactionService.makeTopUpTransaction(account, amount);
        if (transaction != null) {
            // set the transaction date to specified offset
            LocalDateTime targetDate = LocalDateTime.now().plusDays(daysOffset);
            transaction.setTransactionDateTime(targetDate);
            transactionService.saveTransaction(transaction);
        }
    }

    /**
     * Adds mock livestream data for testing purposes.
     * @param account the account to associate with the streams
     */
    public void addSensicalStreamData(Account account) {
        if (streamService.getCountOfMockStreams() > 0) {
            logger.info("Streams already exist, skipping stream data generation");
            return;
        }

        List<RenovationRecord> records = renovationRecordService.getPublicRecordsByAccountId(account.getId());
        List<Task> recordTasks = records.getFirst().getTasks();

        List<Livestream> streams = new ArrayList<>(List.of(
                createMockStream("Example Budget Breakdown Stream", "Budget Breakdown", "/videos/Bigfoot_Budget_Breakdown.mp4", "/images/example_stream_thumbnails/Bigfoot_Budget.png", account, records.getFirst()),
                createMockStream("Example Just Chatting Stream", "Just Chatting", "/videos/Bigfoot_Just_Chatting.mp4", "/images/example_stream_thumbnails/Bigfoot_Chatting.png", account),
                createMockStream("Example Just Chatting Stream", "Just Chatting", "/videos/Bigfoot_Just_Chatting_1.mp4", "/images/example_stream_thumbnails/Bigfoot_RightBehindMe.png", account),
                createMockStream("Example Just Chatting Stream", "Just Chatting", "/videos/Bigfoot_Hosts_Podcast_Roasts_Guest.mp4", "/images/example_stream_thumbnails/Bigfoot_Hosts_Podcast_Roasts_Guest.png", account),
                createMockStream("Example Just Chatting Stream", "Just Chatting", "/videos/Bigfoot_Prefers_Claude_Over_Gemini.mp4", "/images/example_stream_thumbnails/Bigfoot_Prefers_Claude_Over_Gemini.png", account),
                createMockStream("Example Material Spotlight Stream", "Material Spotlight", "/videos/Bigfoot_Material_Spotlight.mp4", "/images/example_stream_thumbnails/Bigfoot_Material_Spotlight.png", account, records.getFirst()),
                createMockStream("Example Material Spotlight Stream", "Material Spotlight", "/videos/Bigfoot_Material_Spotlight_1.mp4", "/images/example_stream_thumbnails/Bigfoot_EEFFOC.png", account, records.getFirst()),
                createMockStream("Example Other Stream", "Other", "/videos/Bigfoot_Other.mp4", "/images/example_stream_thumbnails/Bigfoot_Other.png", account),
                createMockStream("Example Other Stream", "Other", "/videos/Bigfoot_Other_1.mp4", "/images/example_stream_thumbnails/Bigfoot_Clocking.png", account),
                createMockStream("Example Style Showcase Stream", "Style Showcase", "/videos/Bigfoot_Style_Showcase.mp4", "/images/example_stream_thumbnails/Bigfoot_Style_Showcase.png", account, records.getFirst(), recordTasks.subList(0, 5)),
                createMockStream("Example DIY Stream", "Troubleshooting Clinic", "/videos/Bigfoot_Coders_Only_Plans_Spike.mp4", "/images/example_stream_thumbnails/Bigfoot_Coders_Only_Plans_Spike.png", account),
                createMockStream("Example DIY Stream", "Troubleshooting Clinic", "/videos/Bigfoot_Coders_Only_Plans_Spike.mp4", "/images/example_stream_thumbnails/Bigfoot_Coders_Only_Plans_Spike.png", account),
                createMockStream("Example Material Spotlight Stream", "Material Spotlight", "/videos/Bigfoot_Coders_Only_Plans_Spike.mp4", "/images/example_stream_thumbnails/Bigfoot_Coders_Only_Plans_Spike.png", account),
                createMockStream("Example Other Stream", "Other", "/videos/Bigfoot_s_Snowboarding_Mishap.mp4", "/images/example_stream_thumbnails/Bigfoot_s_Snowboarding_Mishap.png", account),
                createMockStream("Example Progress Check-In Stream", "Progress Check-In", "/videos/Bigfoot_s_DIY_Disaster_Yeti_s_Excavator_Mayhem.mp4", "/images/example_stream_thumbnails/Bigfoot_s_DIY_Disaster_Yeti_s_Excavator_Mayhem.png", account),
                createMockStream("Example Progress Check-In Stream", "Progress Check-In", "/videos/Bigfoot_s_HTML_Frustration.mp4", "/images/example_stream_thumbnails/Bigfoot_s_HTML_Frustration.png", account),
                createMockStream("Example Progress Check-In Stream", "Progress Check-In", "/videos/Bigfoot_Hosts_Yeti_Podcast.mp4", "/images/example_stream_thumbnails/Bigfoot_Hosts_Yeti_Podcast.png", account),
                createMockStream("Example Progress Check-In Stream", "Progress Check-In", "/videos/Bigfoot_Arrested_at_Airport_Sings.mp4", "/images/example_stream_thumbnails/Bigfoot_Arrested_at_Airport_Sings.png", account)
        ));
        int j = 1;
        int k = 1;
        for (int i = 1; i <= 30; i++) {
            streams.addAll(
                    List.of(
                            createMockStream("Example DIY Stream " + j++, "DIY Tutorial", "/videos/Bigfoot_DIY_1.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY.png", account),
                            createMockStream("Example DIY Stream "+ j++, "DIY Tutorial", "/videos/Bigfoot_DIY_2.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY_2.png", account, records.getFirst(), recordTasks.subList(0, 5)),
                            createMockStream("Example DIY Stream "+ j++, "DIY Tutorial", "/videos/Bigfoot_DIY_3.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY_3.png", account),
                            createMockStream("Example DIY Stream "+ j++, "DIY Tutorial", "/videos/Bigfoot_DIY_4.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY_4.png", account, records.getFirst(), recordTasks.subList(0, 5)),
                            createMockStream("Example Troubleshooting Stream " + k++, "Troubleshooting Clinic", "/videos/Bigfoot_Troubleshooting.mp4", "/images/example_stream_thumbnails/Bigfoot_Troubleshooting.png", account),
                            createMockStream("Example Troubleshooting Stream " + k++, "Troubleshooting Clinic", "/videos/Bigfoot_s_Leaky_Hallway_Rant.mp4", "/images/example_stream_thumbnails/Bigfoot_s_Leaky_Hallway_Rant.png", account),
                            createMockStream("Example Troubleshooting Stream "+ k++, "Troubleshooting Clinic", "/videos/Bigfoot_s_Office_Prank_Revealed.mp4", "/images/example_stream_thumbnails/Bigfoot_s_Office_Prank_Revealed.png", account),
                            createMockStream("Example Troubleshooting Stream "+ k++, "Troubleshooting Clinic", "/videos/Bigfoot_s_Shed_Renovation_Gone_Wrong.mp4", "/images/example_stream_thumbnails/Bigfoot_s_Shed_Renovation_Gone_Wrong.png", account)

                    )
            );
        }
        streams.add(createMockStream("Example Troubleshooting Stream", "Troubleshooting Clinic", "/videos/Bigfoot_Troubleshooting_1.mp4", "/images/example_stream_thumbnails/Bigfoot_HeSaid.png", account));
        streams.add(createMockStream("Example DIY Stream", "DIY Tutorial", "/videos/Bigfoot_Livestream_Mute_Confusion.mp4", "/images/example_stream_thumbnails/Bigfoot_Livestream_Mute_Confusion.png", account));
        streams.add(createMockStream("Example DIY Stream", "DIY Tutorial", "/videos/Bigfoot_DIY_5.mp4", "/images/example_stream_thumbnails/Bigfoot_NeedSumMilk.png", account));

        streams.forEach(streamService::initialiseStream);
    }

    /**
     * Creates a mock livestream without a renovation record.
     * @param title the title of the livestream
     * @param category the category of the livestream
     * @param videoPath the path to the mock video file
     * @param thumbnailPath the path to the thumbnail image
     * @param account the account associated with the livestream
     * @return a Livestream object with mock data
     */
    private Livestream createMockStream(String title, String category, String videoPath, String thumbnailPath, Account account) {
        Livestream stream = new Livestream(title, "This is a test livestream for renovation records. This video was generated by Google Veo.", category, null, account, List.of(), null, true);
        return addMockStreamAttributes(videoPath, thumbnailPath, account, stream);
    }

    /**
     * Generating mock chat messages for a given livestream and streamer. ChatGPT was used to help generate the messages.
     * @param livestream the livestream to generate messages for
     * @param streamer the account of the streamer
     * @return a list of ChatMessage objects
     */
    private List<ChatMessage> generateMockChatMessages(Livestream livestream, Account streamer) {
        Random random = new Random();
        List<ChatMessage> messages = new ArrayList<>();

        List<String> possibleEmails = List.of(
                "john@example.com", "jane@example.comn", "gordohomewood@gmail.com", "finnbrown427@gmail.com", "mike.oxford@example.com",
                "alice.myglocktrim@example.com", "sophia.thomas@example.com", "alexander.jackson@example.com", "benjamin.harris@example.com",
                "bobbio@example.com", "ella@example.com", "jack@example.com", "noah@example.com", "kate@example.com"
        );

        List<Account> possibleViewers = new ArrayList<>();
//        for (String email : possibleEmails) {
//            Account testAccount = accountService.getAccountByEmail(email);
//            if (testAccount != null) {
//                possibleViewers.add(testAccount);
//            }
//        }
        for (String email : possibleEmails) {
            Account testAccount = accountService.getAccountByEmail(email);
            if (testAccount != null) {
                possibleViewers.add(testAccount);
            }
        }


            // Viewer messages
        List<String> viewerMessages = List.of(
                "This is looking awesome!", "Wow that tool setup tho 🔥", "Love the design choices.",
                "How much did that cost?", "Subbed!", "Can't wait to see the finished product.",
                "Haha that mistake had me dying 😂", "Try adding more light near the corner!",
                "This is super helpful, thanks!", "When will the deck be done?", "That’s pro work right there.",
                "Use clamps for that piece!", "This is inspiring!"
        );

        // Streamer messages
        List<String> streamerMessages = List.of(
                "Hey everyone, welcome to the stream!",
                "We’re just getting started on the project today.",
                "This part is always tricky, bear with me.",
                "Good question! I’ll cover that in a sec.",
                "Haha yeah that didn’t go as planned 😂",
                "Thanks for all the support, y’all!",
                "We’ll wrap up soon, appreciate you hanging out."
        );

        int totalMessages = 5 + random.nextInt(16); // 5–20 messages

        // Spread timestamps evenly across ~2 days
        LocalDateTime baseTime = LocalDateTime.now().minusDays(2);
        long secondsStep = (2 * 24 * 60 * 60) / totalMessages;

        for (int i = 0; i < totalMessages; i++) {
            boolean fromStreamer = random.nextInt(5) == 0; // ~20% streamer messages
            String content = fromStreamer
                    ? streamerMessages.get(random.nextInt(streamerMessages.size()))
                    : viewerMessages.get(random.nextInt(viewerMessages.size()));

            Account sender;
            if (fromStreamer) {
                sender = streamer;
            } else {
                sender = possibleViewers.get(random.nextInt(possibleViewers.size()));
            }

            ChatMessage msg = new ChatMessage(livestream, sender, content);
            msg.setCreatedAt(baseTime.plusSeconds(i * secondsStep));

            messages.add(msg);
        }

        return messages;
    }

    /**
     * Creates a mock livestream with a renovation record.
     * @param title the title of the livestream
     * @param category the category of the livestream
     * @param videoPath the path to the mock video file
     * @param thumbnailPath the path to the thumbnail image
     * @param account the account associated with the livestream
     * @param record the renovation record associated with the livestream
     * @return a Livestream object with mock data
     */
    private Livestream createMockStream(String title, String category, String videoPath, String thumbnailPath, Account account, RenovationRecord record) {
        Livestream stream = new Livestream(title, "This is a test livestream for renovation records.", category, record, account, List.of(), null, true);
        return addMockStreamAttributes(videoPath, thumbnailPath, account, stream);
    }

    /**
     * Adds common mock attributes to a Livestream object.
     * @param videoPath the path to the mock video file
     * @param thumbnailPath the path to the thumbnail image
     * @param account the account associated with the livestream
     * @param stream the Livestream object to add attributes to
     * @return the Livestream object with added attributes
     */
    private Livestream addMockStreamAttributes(String videoPath, String thumbnailPath, Account account, Livestream stream) {
        stream.setMockFilePath(videoPath);
        stream.setThumbnailPath(thumbnailPath);
        stream.setIsMockData(true);
        stream.setIsActive(LivestreamState.ACTIVE);
        List<ChatMessage> messages = generateMockChatMessages(stream, account);
        stream.getMessages().addAll(messages);
        return stream;
    }

    /**
     * Creates a mock livestream with tasks.
     * @param title the title of the livestream
     * @param category the category of the livestream
     * @param videoPath the path to the mock video file
     * @param thumbnailPath the path to the thumbnail image
     * @param account the account associated with the livestream
     * @param record the renovation record associated with the livestream
     * @param tasks the list of tasks associated with the livestream
     * @return a Livestream object with mock data
     */
    public Livestream createMockStream(String title, String category, String videoPath, String thumbnailPath, Account account, RenovationRecord record, List<Task> tasks) {
        Livestream stream = new Livestream(title, "This is a test livestream for renovation records.", category, record, account, tasks, null, true);
        stream.setMockFilePath(videoPath);
        stream.setThumbnailPath(thumbnailPath);
        stream.setIsMockData(true);
        stream.setIsActive(LivestreamState.ACTIVE);
        return stream;
    }


    /**
     * Adds a default account if it does not already exist.
     * @param email email to use
     * @param firstName first name to use
     * @param lastName last name to use
     * @param password password to use
     * @param role role to assign to the account
     * @param username username to use
     * @param profilePictureUrl profile picture URL to use, can be null
     * @param shouldBeMock whether this account is a mock account for demo purposes
     * @return the created Account object, or null if the account already exists
     */
    private Account addDefaultAccount(String email, String firstName, String lastName, String password, String role, String username, String profilePictureUrl, boolean shouldBeMock) {
        if (!accountService.accountExists(email)) {
            Account account = new Account(email, firstName, lastName, password, username, shouldBeMock);
            account.grantAuthority(role);
            account.setIsPrivate(false);
            if (profilePictureUrl != null) {
                account.setProfilePicture(profilePictureUrl);
            }
            accountService.addAccount(account);
            if ("ROLE_CONFIRMED".equals(role)) {
                accountService.confirmAccount(account, account.getConfirmationCode(), null);
            }
            return account;
        }
        return accountService.getAccountByEmail(email);
    }

    /**
     * Create test data with cohesive topics for either public or private records.
     */
    private void addTestData(Account account, boolean isPublic) {
        if (account == null) {
            logger.info("Account is null likely as it already exists, skipping data generation");
            return;
        }

        long numberExistingRecords = renovationRecordService.countByAccountAndIsPublic(account, isPublic);
        if (numberExistingRecords > 0) {
            logger.info("Account {} already has {} {} records", account.getEmail(), numberExistingRecords, isPublic ? "public" : "private");
            return;
        }

        Random random = new Random();
        int recordCount = isPublic ? PUBLIC_RECORDS_PER_USER : PRIVATE_RECORDS_PER_USER;

        // Pre-fetch Tag entities
        List<Tag> tagsPool = tagNames.stream()
                .map(tagService::getTag)
                .collect(Collectors.toList());

        for (int i = 0; i < recordCount; i++) {
            String base = recordNames.get(random.nextInt(recordNames.size()));
            String name = base;
            int uniqueifier = 1;

            while (usedRecordNames.contains(name)) {
                name = base + " - " + uniqueifier++;
            }
            usedRecordNames.add(name);

            String topicKey = Arrays.stream(base.toLowerCase().split("\\W+"))
                    .filter(w -> roomNames.stream().anyMatch(r -> r.toLowerCase().contains(w)))
                    .findFirst()
                    .orElse("");

            String description = String.format("Auto-generated %s for %s tasks.",
                    isPublic ? "public record" : "private record", base.toLowerCase());

            RenovationRecord record = new RenovationRecord(name, description, new ArrayList<>(), account, List.of());
            record.setIsPublic(isPublic);
            record.setCreatedTimestamp(
                    LocalDateTime.now()
                            .minusDays(random.nextInt(30))
                            .minusHours(random.nextInt(24))
                            .minusMinutes(random.nextInt(60))
            );

            // Rooms matching topic
            List<String> matchedRoomNames = roomNames.stream()
                    .filter(r -> r.toLowerCase().contains(topicKey))
                    .collect(Collectors.toList());
            if (matchedRoomNames.isEmpty()) {
                matchedRoomNames = new ArrayList<>(roomNames);
            }

            int numRooms = MIN_ROOMS + random.nextInt(MAX_ROOMS - MIN_ROOMS + 1);
            // Ensure more than one room type
            if (matchedRoomNames.size() == 1 && numRooms > 1) {
                List<String> others = new ArrayList<>(roomNames);
                others.remove(matchedRoomNames.get(0));
                matchedRoomNames.add(others.get(random.nextInt(others.size())));
            }

            List<Room> rooms = new ArrayList<>();
            for (int r = 0; r < numRooms; r++) {
                String rm = matchedRoomNames.get(random.nextInt(matchedRoomNames.size()));
                Room room = new Room();
                room.setName(rm);
                room.setRenovationRecord(record);
                rooms.add(room);
            }

            // Tasks: select from taskMap to ensure title-description match
            List<String> allTitles = new ArrayList<>(taskMap.keySet());
            List<String> matchedTitles = allTitles.stream()
                    .filter(t -> t.toLowerCase().contains(topicKey))
                    .collect(Collectors.toList());
            if (matchedTitles.isEmpty()) matchedTitles = allTitles;

            int taskCount = MIN_TASKS + random.nextInt(MAX_TASKS - MIN_TASKS + 1);
            List<Task> tasks = new ArrayList<>();
            for (int t = 0; t < taskCount; t++) {
                String title = matchedTitles.get(random.nextInt(matchedTitles.size()));
                Task task = new Task();
                task.setName(title);
                task.setDescription(taskMap.get(title));
                if (random.nextBoolean()) {
                    task.setDate(possibleDates.get(random.nextInt(possibleDates.size())));
                }
                if (random.nextBoolean()) {
                    task.setRooms(rooms);
                }
                task.setRenovationRecord(record);
                tasks.add(task);
            }

            record.setRooms(rooms);
            record.setTasks(tasks);
            renovationRecordService.save(record);

            // Tags matching topic
            List<Tag> matchedTags = tagsPool.stream()
                    .filter(t -> t.getName().toLowerCase().contains(topicKey))
                    .collect(Collectors.toList());
            if (matchedTags.isEmpty()) matchedTags = tagsPool;

            int numTags = MIN_TAGS + random.nextInt(MAX_TAGS - MIN_TAGS + 1);
            for (int tg = 0; tg < numTags; tg++) {
                renovationRecordService.addTagToRenovationRecord(
                        record.getId(), matchedTags.get(random.nextInt(matchedTags.size())));
            }

            // Persist rooms & tasks
            rooms.forEach(roomService::saveRoom);
            tasks.forEach(taskService::saveTask);

            logger.debug("Created {} '{}' with {} rooms, {} tasks, {} tags", isPublic ? "public record" : "private record", name, rooms.size(), tasks.size(), numTags);
        }
    }
}