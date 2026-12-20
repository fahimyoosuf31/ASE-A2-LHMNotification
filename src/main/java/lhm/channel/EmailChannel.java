package lhm.channel;

import lhm.model.Notification;
import lhm.model.Recipient;

/** Concrete implementor: simulates sending an email. */
public class EmailChannel implements NotificationChannel {

    @Override
    public boolean send(Notification notification, Recipient recipient) {
        if (recipient.getEmail() == null || !recipient.getEmail().contains("@")) {
            System.out.println("Email failed: invalid email address.");
            return false;
        }
        System.out.println("Simulating Email to: " + recipient.getEmail());
        System.out.println("Message: " + notification.formatMessage());
        return true;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}
