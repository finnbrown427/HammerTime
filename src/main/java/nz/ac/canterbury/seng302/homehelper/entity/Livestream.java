package nz.ac.canterbury.seng302.homehelper.entity;


import jakarta.persistence.*;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity class reflecting an entry of stream title, description and genre
 * along with its relevant links to records and users
 */
@Entity
public class Livestream {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stream_id")
    private Long id;

    @Column(nullable = false, length = ValidationLimits.MAX_STREAM_TITLE_LENGTH)
    private String streamTitle;

    @Column(nullable = false, length = ValidationLimits.MAX_STREAM_DESCRIPTION_LENGTH)
    private String streamDescription;

    @Column(nullable = false)
    private String streamGenre;

    @ManyToOne
    @JoinColumn(name = "renovation_record_id")
    private RenovationRecord renovationRecord;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    @ManyToMany
    @JoinTable(
            name = "livestream_tasks",
            joinColumns = @JoinColumn(name = "stream_id"),
            inverseJoinColumns = @JoinColumn(name = "task_id")
    )
    private List<Task> tasks;

    @Column(name = "start_time")
    private Long startTime;

    @Column
    private LivestreamState isActive;

    @Column(name = "mock_file_path")
    private String mockFilePath;

    @Column(name = "thumbnail_path")
    private String thumbnailPath;

    @Column(name = "is_mock_data")
    private boolean isMockData;

    @Column(name = "stream_tab_open")
    private boolean streamTabOpen = false;

    @Column
    private Long timeOfPause;

    @Column(name = "donations_enabled")
    private  boolean donationsEnabled;

    @Column
    private boolean isErrored = false;

    @OneToMany(mappedBy = "livestream", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChatMessage> messages = new ArrayList<>();

    /**
     * JPA required no-args constructor
     */
    public Livestream() {}

    public Livestream(String title, String description, String genre, RenovationRecord record, Account account, List<Task> tasks, Long startTime, boolean donationsEnabled) {
        this.streamTitle = title;
        this.streamDescription = description;
        this.streamGenre = genre;
        this.renovationRecord = record;
        this.account = account;
        this.tasks = tasks;
        this.isActive = LivestreamState.PENDING;
        this.isMockData = false;
        this.thumbnailPath = "/images/default-thumbnail.jpeg";
        this.startTime = startTime;
        this.donationsEnabled = donationsEnabled;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getStreamTitle() {
        return streamTitle;
    }

    public void setStreamTitle(String streamTitle) {
        this.streamTitle = streamTitle;
    }

    public String getStreamDescription() {
        return streamDescription;
    }

    public void setStreamDescription(String streamDescription) {
        this.streamDescription = streamDescription;
    }

    public String getStreamGenre() {
        return streamGenre;
    }

    public void setStreamGenre(String streamGenre) {
        this.streamGenre = streamGenre;
    }

    public RenovationRecord getRenovationRecord() {
        return renovationRecord;
    }

    public void setRenovationRecord(RenovationRecord renovationRecord) {
        this.renovationRecord = renovationRecord;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public LivestreamState getIsActive() {
        return isActive;
    }

    public void setIsActive(LivestreamState newState) {
        this.isActive = newState;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    public String getMockFilePath() {
        return mockFilePath;
    }

    public void setMockFilePath(String mockFilePath) {
        this.mockFilePath = mockFilePath;
    }

    public String getThumbnailPath() {
        return thumbnailPath;
    }

    public void setThumbnailPath(String thumbnailPath) {
        this.thumbnailPath = thumbnailPath;
    }

    public boolean getIsMockData() {
        return isMockData;
    }

    public void setIsMockData(boolean mockData) {
        isMockData = mockData;
    }

    public boolean getStreamTabOpen() {
        return streamTabOpen;
    }

    public void setStreamTabOpen(boolean streamTabOpen) {
        this.streamTabOpen = streamTabOpen;
    }

    public Long getTimeOfPause() {
        return timeOfPause;
    }

    public void setTimeOfPause(Long timeOfPause) {
        this.timeOfPause = timeOfPause;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public boolean isErrored() {
        return isErrored;
    }

    public void setErrored(boolean errored) {
        this.isErrored = errored;
    }

    public boolean isDonationsEnabled() {
        return donationsEnabled;
    }

    public void setDonationsEnabled(boolean donationsEnabled) {
        this.donationsEnabled = donationsEnabled;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<ChatMessage> messages) {
        this.messages = messages;
    }
}
