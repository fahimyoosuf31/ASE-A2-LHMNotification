package lhm.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import lhm.channel.FakeChannel;
import lhm.data.SeedData;
import org.junit.jupiter.api.Test;

/** Tests for Notification and its four refined types (BR4, BR6, polymorphism, Bridge). */
class NotificationTest {

    @Test
    void newNotificationIsPending() {
        Notification n = new GeneralNotification(1, "Hello");
        assertEquals(DeliveryStatus.PENDING, n.getStatus());
        assertEquals(0, n.getAttempts());
    }

    @Test
    void emptyMessageIsInvalid() {                               // BR4
        assertFalse(new GeneralNotification(1, "").validateMessage());
    }

    @Test
    void blankMessageIsInvalid() {                               // BR4
        assertFalse(new GeneralNotification(1, "   ").validateMessage());
    }

    @Test
    void nullMessageIsInvalid() {                                // BR4
        assertFalse(new GeneralNotification(1, null).validateMessage());
    }

    @Test
    void normalMessageIsValid() {                                // BR4
        assertTrue(new GeneralNotification(1, "Hello").validateMessage());
    }

    @Test
    void eachNotificationTypeFormatsItsOwnMessage() {            // polymorphism
        Notification a = new AppointmentNotification(1, "Reminder", LocalDate.of(2026, 12, 20));
        Notification t = new TreatmentUpdateNotification(2, "Update", 7);
        Notification p = new PrescriptionNotification(3, "Ready", 9);
        Notification g = new GeneralNotification(4, "Info");

        assertTrue(a.formatMessage().startsWith("[APPOINTMENT]"));
        assertTrue(a.formatMessage().contains("2026-12-20"));
        assertTrue(t.formatMessage().startsWith("[TREATMENT UPDATE]"));
        assertTrue(p.formatMessage().startsWith("[PRESCRIPTION]"));
        assertTrue(g.formatMessage().startsWith("[GENERAL]"));
    }

    @Test
    void purposeMatchesNotificationType() {
        assertEquals(NotificationPurpose.APPOINTMENT,
                new AppointmentNotification(1, "x", LocalDate.now()).getPurpose());
        assertEquals(NotificationPurpose.TREATMENT_UPDATE,
                new TreatmentUpdateNotification(2, "x", 1).getPurpose());
        assertEquals(NotificationPurpose.PRESCRIPTION,
                new PrescriptionNotification(3, "x", 1).getPurpose());
        assertEquals(NotificationPurpose.GENERAL, new GeneralNotification(4, "x").getPurpose());
    }

    @Test
    void deliverDelegatesToTheChannel() {                        // Bridge pattern
        FakeChannel channel = new FakeChannel(true, 0);
        Notification n = new GeneralNotification(1, "Hello");
        n.setChannel(channel);

        assertTrue(n.deliver(SeedData.clientWithFullDetails()));
        assertEquals(1, channel.getSendCalls());
        assertEquals(1, n.getAttempts());
    }

    @Test
    void cannotDeliverMoreThanThreeTimes() {                     // BR6
        Notification n = new GeneralNotification(1, "Hello");
        n.setChannel(new FakeChannel(true, Integer.MAX_VALUE));

        for (int i = 0; i < Notification.MAX_ATTEMPTS; i++) {
            n.deliver(SeedData.clientWithFullDetails());
        }
        assertEquals(3, n.getAttempts());
        assertThrows(IllegalStateException.class,
                () -> n.deliver(SeedData.clientWithFullDetails()));
        assertEquals(3, n.getAttempts());
    }
}
