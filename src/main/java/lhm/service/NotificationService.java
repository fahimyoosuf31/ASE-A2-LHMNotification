package lhm.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lhm.channel.EmailChannel;
import lhm.channel.NotificationChannel;
import lhm.channel.SMSChannel;
import lhm.model.DeliveryStatus;
import lhm.model.Notification;
import lhm.model.NotificationPurpose;
import lhm.model.Practitioner;
import lhm.model.Recipient;

/**
 * The system class for the Send Notification use case. It coordinates the steps
 * of the sequence diagram (A1 Task 3) and enforces the OCL business rules BR1-BR12.
 */
public class NotificationService {

    private final Map<Integer, Recipient> recipients = new HashMap<>();
    private final List<Notification> notificationLog = new ArrayList<>();
    private NotificationPurpose selectedPurpose;

    /** Adds a recipient to the system (used for seed data). */
    public void registerRecipient(Recipient recipient) {
        recipients.put(recipient.getRecipientId(), recipient);
    }

    public Recipient selectRecipient(int recipientId) {
        Recipient r = recipients.get(recipientId);
        if (r == null) {
            System.out.println("Error: recipient not found.");
        }
        return r;
    }

    public void chooseNotificationPurpose(NotificationPurpose purpose) {
        this.selectedPurpose = purpose;
    }

    public NotificationPurpose getSelectedPurpose() {
        return selectedPurpose;
    }

    public NotificationChannel selectDeliveryChannel(String channelType) {
        if ("SMS".equalsIgnoreCase(channelType)) {
            return new SMSChannel();
        } else if ("EMAIL".equalsIgnoreCase(channelType)) {
            return new EmailChannel();
        }
        System.out.println("Error: unknown delivery channel.");
        return null;
    }

    public boolean validateContactDetails(Recipient recipient) {
        return recipient != null && recipient.validateContactDetails();
    }

    public boolean sendNotification(Practitioner sender, Recipient recipient,
                                    Notification notification, NotificationChannel channel) {

        // BR1 (pre): sender must be an authorised practitioner
        if (sender == null || !sender.canSendNotification()) {
            System.out.println("Error: practitioner is not allowed to send notifications.");
            return false;
        }
        // BR2 (pre): recipient, notification and channel must exist
        if (recipient == null || notification == null || channel == null) {
            System.out.println("Error: missing recipient, notification or channel.");
            return false;
        }
        // BR3 and BR4 (pre): valid contact details and a non-empty message
        if (!notification.validateMessage() || !validateContactDetails(recipient)) {
            System.out.println("Error: invalid message or contact details.");
            return false;
        }
        // BR5 (pre): the channel must be available
        if (!channel.isAvailable()) {
            System.out.println("Error: delivery channel is unavailable.");
            return false;
        }

        // BR11 (pre): a notification can only be sent once
        if (notification.getStatus() != DeliveryStatus.PENDING) {
            System.out.println("Error: notification has already been processed.");
            return false;
        }

        notification.assignParticipants(sender, recipient);    // BR12: one sender, one recipient
        notification.setChannel(channel);                      // BR10: exactly one channel

        // BR6: retry up to Notification.MAX_ATTEMPTS times
        boolean delivered = false;
        while (notification.getAttempts() < Notification.MAX_ATTEMPTS && !delivered) {
            System.out.println("Attempt " + (notification.getAttempts() + 1)
                    + " of " + Notification.MAX_ATTEMPTS);
            delivered = notification.deliver(recipient);
        }

        // BR7 and BR8 (post): final status is SENT or FAILED
        DeliveryStatus status = delivered ? DeliveryStatus.SENT : DeliveryStatus.FAILED;
        notification.updateStatus(status);
        // BR9 (post): the notification is recorded
        recordDeliveryStatus(notification, status);

        // Run-time postcondition check: fail loudly if a rule was broken
        if (notification.getStatus() == DeliveryStatus.PENDING
                || !notificationLog.contains(notification)) {
            throw new IllegalStateException("Postcondition violated.");
        }
        return delivered;
    }

    public void recordDeliveryStatus(Notification notification, DeliveryStatus status) {
        notificationLog.add(notification);
        System.out.println("Recorded: notification " + notification.getNotificationId()
                + " -> " + status);
    }

    /** Read-only view, so other classes cannot change the log (ENCAPSULATION). */
    public List<Notification> getNotificationLog() {
        return Collections.unmodifiableList(notificationLog);
    }
}
