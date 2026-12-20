package lhm;

import java.time.LocalDate;
import lhm.channel.NotificationChannel;
import lhm.data.SeedData;
import lhm.model.AppointmentNotification;
import lhm.model.GeneralNotification;
import lhm.model.Notification;
import lhm.model.Practitioner;
import lhm.model.PrescriptionNotification;
import lhm.model.Recipient;
import lhm.service.NotificationService;

/** Console demo of the Send Notification use case. Each scenario shows one or more OCL rules. */
public class LHMNotification {

    public static void main(String[] args) {
        NotificationService service = new NotificationService();
        SeedData.load(service);

        Practitioner doctor = SeedData.authorisedPractitioner();

        System.out.println("--- Scenario 1: appointment reminder by email (success) ---");
        Notification n1 = new AppointmentNotification(1, "Your appointment is tomorrow.",
                LocalDate.of(2026, 12, 20));
        service.sendNotification(doctor, service.selectRecipient(101), n1,
                service.selectDeliveryChannel("EMAIL"));
        System.out.println("Status: " + n1.getStatus());
        System.out.println("Attempts: " + n1.getAttempts());
        System.out.println("Sender: " + n1.getSender().getName()
                + ", Recipient: " + n1.getRecipient().getName());
        System.out.println("Channel: " + n1.getChannel().getClass().getSimpleName());
        System.out.println("In log: " + service.getNotificationLog().contains(n1));

        System.out.println("\n--- Scenario 2: empty message (rejected) ---");
        Notification n2 = new GeneralNotification(2, "");
        service.sendNotification(doctor, service.selectRecipient(101), n2,
                service.selectDeliveryChannel("EMAIL"));
        System.out.println("Status: " + n2.getStatus());

        System.out.println("\n--- Scenario 3: SMS to client with no phone (3 attempts, then FAILED) ---");
        Notification n3 = new GeneralNotification(3, "Please call the clinic.");
        service.sendNotification(doctor, service.selectRecipient(102), n3,
                service.selectDeliveryChannel("SMS"));
        System.out.println("Status: " + n3.getStatus());

        System.out.println("\n--- Scenario 4: unauthorised practitioner (rejected) ---");
        Notification n4 = new GeneralNotification(4, "Hello.");
        service.sendNotification(SeedData.unauthorisedPractitioner(), service.selectRecipient(101),
                n4, service.selectDeliveryChannel("EMAIL"));
        System.out.println("Status: " + n4.getStatus());

        System.out.println("\n--- Scenario 5: recipient that does not exist (rejected) ---");
        Notification n5 = new GeneralNotification(5, "Hello.");
        service.sendNotification(doctor, service.selectRecipient(999), n5,
                service.selectDeliveryChannel("EMAIL"));
        System.out.println("Status: " + n5.getStatus());

        System.out.println("\n--- Scenario 6: client with no contact details (rejected) ---");
        Notification n6 = new GeneralNotification(6, "Hello.");
        service.sendNotification(doctor, service.selectRecipient(103), n6,
                service.selectDeliveryChannel("EMAIL"));
        System.out.println("Status: " + n6.getStatus());

        System.out.println("\n--- Scenario 7: delivery channel unavailable (rejected) ---");
        NotificationChannel offlineChannel = new NotificationChannel() {
            @Override
            public boolean send(Notification notification, Recipient recipient) {
                return false;
            }

            @Override
            public boolean isAvailable() {
                return false;
            }
        };
        Notification n7 = new GeneralNotification(7, "Hello.");
        service.sendNotification(doctor, service.selectRecipient(101), n7, offlineChannel);
        System.out.println("Status: " + n7.getStatus());

        System.out.println("\n--- Scenario 8: sending notification 1 again (rejected) ---");
        service.sendNotification(doctor, service.selectRecipient(101), n1,
                service.selectDeliveryChannel("EMAIL"));
        System.out.println("Status: " + n1.getStatus() + ", Attempts: " + n1.getAttempts());

        System.out.println("\n--- Scenario 9: prescription notification by SMS to a practitioner ---");
        Notification n9 = new PrescriptionNotification(9, "The prescription is ready.", 5501);
        service.sendNotification(doctor, service.selectRecipient(2), n9,
                service.selectDeliveryChannel("SMS"));
        System.out.println("Status: " + n9.getStatus());

        System.out.println("\n--- Notification log ---");
        for (Notification n : service.getNotificationLog()) {
            System.out.println("Notification " + n.getNotificationId() + ": " + n.getStatus());
        }
        System.out.println("Total recorded: " + service.getNotificationLog().size());
    }
}