package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;

import java.time.LocalDateTime;

/**
 * Entity class reflecting a chat message sent during a livestream
 */
@Entity
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chat_message_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livestream_id", nullable = false)
    private Livestream livestream;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account sender;

    @Column(name = "content", nullable = false, length = ValidationLimits.MAX_CHAT_MESSAGE_LENGTH)
    private String content;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "donation")
    private boolean donation;

    public ChatMessage() {}

    public ChatMessage(Livestream livestream, Account sender, String content) {
        this(livestream, sender, content, false);
    }
    public ChatMessage(Livestream livestream, Account sender, String content, boolean donation) {
        this.livestream = livestream;
        this.sender = sender;
        this.content = content;
        this.createdAt = LocalDateTime.now();
        this.donation = donation;
    }

    public Long getId() { return id; }
    public Livestream getLivestream() { return livestream; }
    public void setLivestream(Livestream livestream) { this.livestream = livestream; }
    public Account getSender() { return sender; }
    public void setSender(Account sender) { this.sender = sender; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public boolean isDonation() { return donation; }
    public void setDonation(boolean donation) { this.donation = donation; }
}
