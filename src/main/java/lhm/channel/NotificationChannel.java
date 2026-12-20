package lhm.channel;

import lhm.model.Notification;
import lhm.model.Recipient;

/** Bridge pattern IMPLEMENTOR interface: how a notification is physically delivered. */
public interface NotificationChannel {
    boolean send(Notification notification, Recipient recipient);
    boolean isAvailable();
}
