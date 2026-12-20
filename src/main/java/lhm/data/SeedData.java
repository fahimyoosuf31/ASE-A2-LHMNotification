package lhm.data;

import lhm.model.Client;
import lhm.model.Practitioner;
import lhm.service.NotificationService;

/** Sample (seed) data used by the demo program and by the unit tests. */
public final class SeedData {

    private SeedData() { }

    public static Practitioner authorisedPractitioner() {
        return new Practitioner(1, "Dr. Sara Khan", "sara.khan@lhm.com",
                "0501234567", "Cardiology", true);
    }

    public static Practitioner unauthorisedPractitioner() {
        return new Practitioner(2, "Dr. Omar Ali", "omar.ali@lhm.com",
                "0507654321", "Radiology", false);
    }

    public static Client clientWithFullDetails() {
        return new Client(101, "John Smith", "john.smith@mail.com", "0509876543");
    }

    public static Client clientWithoutPhone() {
        return new Client(102, "Mary Jones", "mary.jones@mail.com", "");
    }

    public static Client clientWithNoContactDetails() {
        return new Client(103, "Alex Brown", "", "");
    }

    /** Registers all sample people in the given service. */
    public static void load(NotificationService service) {
        service.registerRecipient(authorisedPractitioner());
        service.registerRecipient(unauthorisedPractitioner());
        service.registerRecipient(clientWithFullDetails());
        service.registerRecipient(clientWithoutPhone());
        service.registerRecipient(clientWithNoContactDetails());
    }
}
