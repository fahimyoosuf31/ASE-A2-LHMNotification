package lhm.channel;

import static org.junit.jupiter.api.Assertions.*;

import lhm.data.SeedData;
import lhm.model.GeneralNotification;
import lhm.model.Notification;
import org.junit.jupiter.api.Test;

/** Tests for the two concrete channels (the Bridge implementors). */
class ChannelTest {

    private final Notification notification = new GeneralNotification(1, "Hello");

    @Test
    void smsSendsToValidPhone() {
        assertTrue(new SMSChannel().send(notification, SeedData.clientWithFullDetails()));
    }

    @Test
    void smsFailsWithoutPhone() {
        assertFalse(new SMSChannel().send(notification, SeedData.clientWithoutPhone()));
    }

    @Test
    void emailSendsToValidAddress() {
        assertTrue(new EmailChannel().send(notification, SeedData.clientWithFullDetails()));
    }

    @Test
    void emailFailsWithInvalidAddress() {
        assertFalse(new EmailChannel().send(notification, SeedData.clientWithNoContactDetails()));
    }

    @Test
    void channelsAreAvailable() {
        assertTrue(new SMSChannel().isAvailable());
        assertTrue(new EmailChannel().isAvailable());
    }

    @Test
    void bothChannelsCanBeUsedThroughTheInterface() {           // polymorphism
        NotificationChannel[] channels = { new SMSChannel(), new EmailChannel() };
        for (NotificationChannel c : channels) {
            assertTrue(c.send(notification, SeedData.clientWithFullDetails()));
        }
    }
}
