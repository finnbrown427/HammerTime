package nz.ac.canterbury.seng302.homehelper.configs;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.RoomService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * This class is used to create a default account if one does not exist
 */
@Profile("app | staging")
@Configuration
@EnableAsync
@Transactional
public class AppStartupConfig implements ApplicationRunner {

    Logger logger = LoggerFactory.getLogger(AppStartupConfig.class);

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

    private static final int NUM_RECORDS = 5;
    private static final int NUM_PUBLIC_RECORDS = 50;
    private static final int NUM_ROOMS_PER_RECORD = 5;
    private static final int NUM_TASKS_PER_RECORD = 25;
    private static final int LARGE_TASK_COUNT = 45;
    private final int NUM_TAGS_PER_RECORD = 5;


    /**
     * Creates a default account if one does not exist
     * @param args command line arguments (required for override but never used)
     */
    @Override
    public void run(ApplicationArguments args) {
        Account account1 = addDefaultAccount("john@example.com", "john", "j", "P4$$word", "ROLE_CONFIRMED");
        Account account2 = addDefaultAccount("jane@example.com", "jane", "j", "P4$$word", "ROLE_CONFIRMED");
        addDefaultAccount("bob@example.com", "bob", "b", "P4$$word", "ROLE_UNCONFIRMED");

        addTestData(account1);
        addTestData(account2);
//        addTestPublicData(account1);
//        addTestPublicData(account2);
    }

    /**
     * Adds a default account if one does not exist
     * @param email the email address of the account
     * @param firstName the first name of the account
     * @param lastName the last name of the account
     * @param password the password of the account
     * @param role the role to give the account
     */
    private Account addDefaultAccount(String email, String firstName, String lastName, String password, String role) {
        if (!accountService.accountExists(email)) {
            Account account = new Account(email, firstName, lastName, password);
            account.grantAuthority(role);
            accountService.addAccount(account);
            if (role.equals("ROLE_CONFIRMED")) {
                String confirmationCode = account.getConfirmationCode();
                Model model = null;
                accountService.confirmAccount(account, confirmationCode, model);
            }
            return account;
        }
        return null;
    }

    private void addTestPublicData(Account account) {
        List<String> recordNames = Arrays.asList("Public Renovation", "Public Upgrade", "Public Room Remodel", "Public Makeover", "Public Conversion");
        List<String> roomNames = Arrays.asList("Kitchen", "Bathroom", "Living Room", "Bedroom", "Garage");
        List<String> taskDescriptions = Arrays.asList("Paint walls", "Install new flooring", "Replace cabinets", "Upgrade lighting", "Add new furniture");
        List<String> taskNames = Arrays.asList("Painting", "Flooring", "Cabinets", "Lighting", "Furniture");
        List<LocalDate> localDate = Arrays.asList(LocalDate.parse("2026-11-12"), LocalDate.parse("2027-11-12"), LocalDate.parse("2027-08-02"), LocalDate.parse("2028-01-01"), LocalDate.parse("2029-01-01"), LocalDate.parse("2029-05-01"));

        List<String> tagNames = Arrays.asList("project", "rebuild", "upgrade", "demolition", "starter", "A REALLLLLLLLLYYYYYYY LOOOONNGGG Tag", "another really long tag that takes up a lot of space", "This is a task that should take up lots of space because big one");
        List<Tag> tags = new ArrayList<>();
        for (String tagName : tagNames) {
            Tag tag = tagService.getTag(tagName);
            tags.add(tag);
        }

        Random random = new Random();

        for (int i = 0; i < NUM_PUBLIC_RECORDS; i++) {
            RenovationRecord renovationRecord = new RenovationRecord(recordNames.get(random.nextInt(recordNames.size())), "Renovation Record Description Goes Here", new ArrayList<>(), account, List.of());
            renovationRecord.setIsPublic(true);
            LocalDate baseDate = LocalDate.now().minusDays(1); // yesterday
            LocalDateTime dateTime = baseDate.atStartOfDay()
                    .plusHours(random.nextInt(24))
                    .plusMinutes(random.nextInt(60))
                    .plusSeconds(random.nextInt(60));
            renovationRecord.setCreatedTimestamp(dateTime);
            List<Room> rooms = new ArrayList<>();
            List<Task> tasks = new ArrayList<>();
            for (int j = 0; j < NUM_ROOMS_PER_RECORD; j++) {
                Room room = new Room();
                room.setName(roomNames.get(random.nextInt(roomNames.size())));
                room.setRenovationRecord(renovationRecord);
                rooms.add(room);
            }

            for (int k = 0; k < NUM_TASKS_PER_RECORD; k++) {
                Task task = new Task();
                task.setName(taskNames.get(random.nextInt(taskDescriptions.size())));
                task.setDescription(taskDescriptions.get(random.nextInt(taskDescriptions.size())));
                task.setRenovationRecord(renovationRecord);
                task.setRooms(rooms);
                task.setDate(localDate.get(random.nextInt(localDate.size())));
                tasks.add(task);
            }

            for (Room room : rooms) {
                room.setTasks(tasks);
            }

            renovationRecord.setRooms(rooms);
            renovationRecord.setTasks(tasks);

            renovationRecordService.save(renovationRecord);

            int numTags = random.nextInt(NUM_TAGS_PER_RECORD)+1;
            for (int l = 0; l < numTags; l++) {
                renovationRecordService.addTagToRenovationRecord(renovationRecord.getId(), tags.get(random.nextInt(tags.size())));
            }

            for (Room room : rooms) {
                roomService.saveRoom(room);
            }
            for (Task task : tasks) {
                taskService.saveTask(task);
            }
            for (Room room : rooms) {
                roomService.saveRoom(room);
            }
        }
    }

    private void addTestData(Account account) {
        List<String> recordNames = Arrays.asList("Kitchen Renovation", "Bathroom Upgrade", "Living Room Remodel", "Bedroom Makeover", "Garage Conversion");
        List<String> roomNames = Arrays.asList("Kitchen", "Bathroom", "Living Room", "Bedroom", "Garage");
        List<String> taskDescriptions = Arrays.asList(
                "Paint all interior walls with a moisture-resistant primer followed by two coats of matte-finish color.",
                "Install luxury vinyl plank flooring, ensuring all subfloor imperfections are corrected before laying.",
                "Dismantle and replace old wooden cabinets with modern, soft-close modular units.",
                "Upgrade ceiling and wall lighting to energy-efficient LED fixtures with dimming capabilities.",
                "Assemble and arrange new Scandinavian-style furniture pieces to maximize space and usability."
        );
        List<String> taskNames = Arrays.asList("Painting", "Flooring", "Cabinets", "Lighting", "Furniture");
        List<LocalDate> localDates = Arrays.asList(
                LocalDate.parse("2026-11-12"),
                LocalDate.parse("2027-11-12"),
                LocalDate.parse("2027-08-02"),
                LocalDate.parse("2028-01-01"),
                LocalDate.parse("2029-01-01"),
                LocalDate.parse("2029-05-01")
        );

        List<String> tagNames = Arrays.asList("project", "rebuild", "upgrade", "demolition", "starter", "A REALLLLLLLLLYYYYYYY LOOOONNGGG Tag", "another really long tag that takes up a lot of space", "This is a task that should take up lots of space because big one");
        List<Tag> tags = new ArrayList<>();
        for (String tagName : tagNames) {
            Tag tag = tagService.getTag(tagName);
            tags.add(tag);
        }

        Random random = new Random();

        for (int i = 0; i < NUM_RECORDS; i++) {
            RenovationRecord renovationRecord = new RenovationRecord(
                    recordNames.get(i % recordNames.size()),
                    "Renovation Record Description Goes Here",
                    new ArrayList<>(),
                    account,
                    List.of()
            );

            List<Room> rooms = new ArrayList<>();
            List<Task> tasks = new ArrayList<>();

            for (int j = 0; j < NUM_ROOMS_PER_RECORD; j++) {
                Room room = new Room();
                room.setName(roomNames.get(j % roomNames.size()));
                room.setRenovationRecord(renovationRecord);
                rooms.add(room);
            }

            int taskCount = random.nextBoolean()
                    ? NUM_TASKS_PER_RECORD
                    : LARGE_TASK_COUNT;

            logger.info("Adding {} tasks to renovation record with name {}", taskCount, renovationRecord.getName());
            for (int k = 0; k < taskCount; k++) {
                Task task = new Task();
                task.setName(taskNames.get(k % taskNames.size()) + " Task #" + (k + 1));
                task.setDescription(taskDescriptions.get(k % taskDescriptions.size()));
                task.setDate(localDates.get(k % localDates.size()));
                task.setRooms(rooms);
                task.setRenovationRecord(renovationRecord);
                tasks.add(task);
            }

            for (Room room : rooms) {
                room.setTasks(tasks);
            }

            renovationRecord.setRooms(rooms);
            renovationRecord.setTasks(tasks);


            renovationRecordService.save(renovationRecord);

            int numTags = random.nextInt(NUM_TAGS_PER_RECORD)+1;
            for (int l = 0; l < numTags; l++) {
                renovationRecordService.addTagToRenovationRecord(renovationRecord.getId(), tags.get(random.nextInt(tags.size())));
            }

            for (Room room : rooms) {
                roomService.saveRoom(room);
            }
            for (Task task : tasks) {
                taskService.saveTask(task);
            }
        }
    }
}