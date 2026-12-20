package lhm.channel;

import lhm.model.Notification;
import lhm.model.Recipient;

/**
 * Test double for NotificationChannel. Fails the first {@code failuresBeforeSuccess}
 * sends (use Integer.MAX_VALUE to always fail). Proves the Bridge pattern: any
 * class implementing the interface can replace SMS or Email without changing Notification.
 */
public class FakeChannel implements NotificationChannel {
    private final boolean available;
    private final int failuresBeforeSuccess;
    private int sendCalls = 0;

    public FakeChannel(boolean available, int failuresBeforeSuccess) {
        this.available = available;
        this.failuresBeforeSuccess = failuresBeforeSuccess;
    }

    @Override
    public boolean send(Notification notification, Recipient recipient) {
        sendCalls++;
        return sendCalls > failuresBeforeSuccess;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    public int getSendCalls() { return sendCalls; }
}
