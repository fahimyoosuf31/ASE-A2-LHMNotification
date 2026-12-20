package lhm.model;

public class GeneralNotification extends Notification {

    public GeneralNotification(int id, String message) {
        super(id, message, NotificationPurpose.GENERAL);
    }

    @Override
    public String formatMessage() {
        return "[GENERAL] " + getMessage();
    }
}
