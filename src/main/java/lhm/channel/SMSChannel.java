package lhm.channel;

import lhm.model.Notification;
import lhm.model.Recipient;

/** Concrete implementor: simulates sending an SMS. */
public class SMSChannel implements NotificationChannel {

    @Override
    public boolean send(Notification notification, Recipient recipient) {
        if (recipient.getPhoneNumber() == null || recipient.getPhoneNumber().isBlank()) {
            System.out.println("SMS failed: invalid phone number.");
            return false;
        }
        System.out.println("Simulating SMS to: " + recipient.getPhoneNumber());
        System.out.println("Message: " + notification.formatMessage());
        return true;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}
