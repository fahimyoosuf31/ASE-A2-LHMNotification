package lhm.model;

import java.time.LocalDateTime;
import lhm.channel.NotificationChannel;

/**
 * Bridge pattern ABSTRACTION. A notification holds a reference to a
 * NotificationChannel (the IMPLEMENTOR) and delegates delivery to it.
 */
public abstract class Notification {

    /** OCL BR6: a notification is never delivered more than this many times. */
    public static final int MAX_ATTEMPTS = 3;

    private final int notificationId;
    private final String message;
    private final NotificationPurpose purpose;
    private DeliveryStatus status = DeliveryStatus.PENDING;
    private final LocalDateTime createdAt = LocalDateTime.now();
    private int attempts = 0;
    protected NotificationChannel channel;
    private Practitioner sender;      // A1 association: 1 Practitioner sends 0..* Notifications
    private Recipient recipient;      // A1 association: 1 Recipient receives 0..* Notifications

    protected Notification(int notificationId, String message, NotificationPurpose purpose) {
        this.notificationId = notificationId;
        this.message = message;
        this.purpose = purpose;
    }

    /** OCL BR4: the message must not be null or blank. */
    public boolean validateMessage() {
        return message != null && !message.isBlank();
    }

    public void updateStatus(DeliveryStatus status) {
        this.status = status;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    /** OCL BR12: links the notification to its one sender and one recipient. */
    public void assignParticipants(Practitioner sender, Recipient recipient) {
        this.sender = sender;
        this.recipient = recipient;
    }

    public Practitioner getSender() { return sender; }
    public Recipient getRecipient() { return recipient; }

    /** The "bridge": the notification hands the actual sending to its channel. */
    public boolean deliver(Recipient recipient) {
        if (attempts >= MAX_ATTEMPTS) {                       // BR6
            throw new IllegalStateException("Maximum delivery attempts reached.");
        }
        attempts++;
        return channel.send(this, recipient);
    }

    public int getAttempts() { return attempts; }

    /** Each refined abstraction formats its own message (POLYMORPHISM). */
    public abstract String formatMessage();

    public int getNotificationId() { return notificationId; }
    public String getMessage() { return message; }
    public NotificationPurpose getPurpose() { return purpose; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
