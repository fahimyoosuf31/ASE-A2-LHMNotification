package lhm.service;

import static org.junit.jupiter.api.Assertions.*;

import lhm.channel.EmailChannel;
import lhm.channel.FakeChannel;
import lhm.channel.NotificationChannel;
import lhm.channel.SMSChannel;
import lhm.data.SeedData;
import lhm.model.Client;
import lhm.model.DeliveryStatus;
import lhm.model.GeneralNotification;
import lhm.model.Notification;
import lhm.model.NotificationPurpose;
import lhm.model.Practitioner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Integration-style tests for the Send Notification use case.
 * Each test is labelled with the OCL rule (BR1-BR12) it verifies.
 */
class NotificationServiceTest {

    private NotificationService service;
    private Practitioner doctor;
    private Client john;

    @BeforeEach
    void setUp() {
        service = new NotificationService();
        SeedData.load(service);
        doctor = SeedData.authorisedPractitioner();
        john = SeedData.clientWithFullDetails();
    }

    // ---- main success scenario ----
    @Test
    void successfulEmailIsSentAndRecorded() {                   // BR7, BR8, BR9
        Notification n = new GeneralNotification(1, "Hello");
        boolean result = service.sendNotification(doctor, john, n, new EmailChannel());

        assertTrue(result);
        assertEquals(DeliveryStatus.SENT, n.getStatus());
        assertTrue(service.getNotificationLog().contains(n));
        assertEquals(1, n.getAttempts());
    }

    @Test
    void successfulSmsIsSent() {
        Notification n = new GeneralNotification(1, "Hello");
        assertTrue(service.sendNotification(doctor, john, n, new SMSChannel()));
        assertEquals(DeliveryStatus.SENT, n.getStatus());
    }

    @Test
    void notificationCanBeSentToAnotherPractitioner() {         // "Other Practitioner" actor
        Notification n = new GeneralNotification(1, "Please review the case.");
        assertTrue(service.sendNotification(doctor, SeedData.unauthorisedPractitioner(), n,
                new EmailChannel()));
    }

    // ---- preconditions ----
    @Test
    void unauthorisedPractitionerCannotSend() {                 // BR1
        Notification n = new GeneralNotification(1, "Hello");
        assertFalse(service.sendNotification(SeedData.unauthorisedPractitioner(), john, n,
                new EmailChannel()));
        assertEquals(DeliveryStatus.PENDING, n.getStatus());
        assertEquals(0, n.getAttempts());
    }

    @Test
    void nullSenderIsRejected() {                               // BR1
        Notification n = new GeneralNotification(1, "Hello");
        assertFalse(service.sendNotification(null, john, n, new EmailChannel()));
    }

    @Test
    void missingRecipientIsRejected() {                         // BR2
        Notification n = new GeneralNotification(1, "Hello");
        assertFalse(service.sendNotification(doctor, null, n, new EmailChannel()));
        assertEquals(DeliveryStatus.PENDING, n.getStatus());
    }

    @Test
    void unknownRecipientIdIsNotFound() {                       // BR2
        assertNull(service.selectRecipient(999));
    }

    @Test
    void knownRecipientIdIsFound() {
        assertEquals(john.getRecipientId(), service.selectRecipient(101).getRecipientId());
    }

    @Test
    void recipientWithNoContactDetailsIsRejected() {            // BR3
        Notification n = new GeneralNotification(1, "Hello");
        assertFalse(service.sendNotification(doctor, SeedData.clientWithNoContactDetails(), n,
                new EmailChannel()));
        assertEquals(DeliveryStatus.PENDING, n.getStatus());
    }

    @Test
    void emptyMessageIsRejected() {                             // BR4
        Notification n = new GeneralNotification(1, "");
        assertFalse(service.sendNotification(doctor, john, n, new EmailChannel()));
        assertEquals(DeliveryStatus.PENDING, n.getStatus());
        assertEquals(0, n.getAttempts());
    }

    @Test
    void unavailableChannelIsRejected() {                       // BR5
        Notification n = new GeneralNotification(1, "Hello");
        assertFalse(service.sendNotification(doctor, john, n, new FakeChannel(false, 0)));
        assertEquals(DeliveryStatus.PENDING, n.getStatus());
        assertEquals(0, n.getAttempts());
    }

    @Test
    void rejectedNotificationIsNotRecorded() {
        Notification n = new GeneralNotification(1, "");
        service.sendNotification(doctor, john, n, new EmailChannel());
        assertFalse(service.getNotificationLog().contains(n));
    }

    // ---- retry and failure (BR6, BR7, BR8) ----
    @Test
    void deliveryFailureRetriesThreeTimesThenFails() {          // BR6, BR7
        Notification n = new GeneralNotification(1, "Hello");
        FakeChannel channel = new FakeChannel(true, Integer.MAX_VALUE);

        assertFalse(service.sendNotification(doctor, john, n, channel));
        assertEquals(3, n.getAttempts());
        assertEquals(3, channel.getSendCalls());
        assertEquals(DeliveryStatus.FAILED, n.getStatus());
        assertTrue(service.getNotificationLog().contains(n));   // BR9: failures are recorded too
    }

    @Test
    void deliverySucceedsOnSecondAttempt() {                    // BR6, BR8
        Notification n = new GeneralNotification(1, "Hello");
        FakeChannel channel = new FakeChannel(true, 1);

        assertTrue(service.sendNotification(doctor, john, n, channel));
        assertEquals(2, n.getAttempts());
        assertEquals(DeliveryStatus.SENT, n.getStatus());
    }

    @Test
    void deliverySucceedsOnThirdAttempt() {                     // BR6, BR8
        Notification n = new GeneralNotification(1, "Hello");
        assertTrue(service.sendNotification(doctor, john, n, new FakeChannel(true, 2)));
        assertEquals(3, n.getAttempts());
        assertEquals(DeliveryStatus.SENT, n.getStatus());
    }

    @Test
    void smsToClientWithoutPhoneFailsAfterThreeAttempts() {     // BR6, BR7
        Notification n = new GeneralNotification(1, "Hello");
        assertFalse(service.sendNotification(doctor, SeedData.clientWithoutPhone(), n,
                new SMSChannel()));
        assertEquals(3, n.getAttempts());
        assertEquals(DeliveryStatus.FAILED, n.getStatus());
    }

    // ---- postconditions and multiplicity ----
    @Test
    void sentNotificationAlwaysEndsSentOrFailed() {             // BR7
        Notification ok = new GeneralNotification(1, "Hello");
        Notification bad = new GeneralNotification(2, "Hello");
        service.sendNotification(doctor, john, ok, new EmailChannel());
        service.sendNotification(doctor, john, bad, new FakeChannel(true, Integer.MAX_VALUE));

        assertNotEquals(DeliveryStatus.PENDING, ok.getStatus());
        assertNotEquals(DeliveryStatus.PENDING, bad.getStatus());
    }

    @Test
    void sentNotificationHasExactlyOneChannel() {               // BR10
        Notification n = new GeneralNotification(1, "Hello");
        NotificationChannel channel = new EmailChannel();
        service.sendNotification(doctor, john, n, channel);
        assertSame(channel, n.getChannel());
    }

    @Test
    void logGrowsOnePerProcessedNotification() {                // BR9 (multiplicity 1..0..*)
        service.sendNotification(doctor, john, new GeneralNotification(1, "A"), new EmailChannel());
        service.sendNotification(doctor, john, new GeneralNotification(2, "B"), new SMSChannel());
        assertEquals(2, service.getNotificationLog().size());
    }

    @Test
    void processedNotificationCannotBeSentAgain() {             // BR11
        Notification n = new GeneralNotification(1, "Hello");
        assertTrue(service.sendNotification(doctor, john, n, new EmailChannel()));
        assertFalse(service.sendNotification(doctor, john, n, new EmailChannel()));
        assertEquals(1, n.getAttempts());
        assertEquals(1, service.getNotificationLog().size());
    }

    @Test
    void sentNotificationHasOneSenderAndOneRecipient() {        // BR12
        Notification n = new GeneralNotification(1, "Hello");
        service.sendNotification(doctor, john, n, new EmailChannel());
        assertSame(doctor, n.getSender());
        assertSame(john, n.getRecipient());
    }

    @Test
    void logCannotBeChangedFromOutside() {                      // encapsulation
        assertThrows(UnsupportedOperationException.class,
                () -> service.getNotificationLog().clear());
    }

    // ---- other service operations ----
    @Test
    void selectDeliveryChannelReturnsTheRightType() {
        assertTrue(service.selectDeliveryChannel("sms") instanceof SMSChannel);
        assertTrue(service.selectDeliveryChannel("EMAIL") instanceof EmailChannel);
    }

    @Test
    void selectDeliveryChannelRejectsUnknownType() {
        assertNull(service.selectDeliveryChannel("PIGEON"));
    }

    @Test
    void choosePurposeIsStored() {
        service.chooseNotificationPurpose(NotificationPurpose.PRESCRIPTION);
        assertEquals(NotificationPurpose.PRESCRIPTION, service.getSelectedPurpose());
    }
}
