package lhm.model;

/** A practitioner: can receive notifications (as a Recipient) and send them if authorised. */
public class Practitioner extends Recipient {
    private final String speciality;
    private final boolean authorised;

    public Practitioner(int recipientId, String name, String email, String phoneNumber,
                        String speciality, boolean authorised) {
        super(recipientId, name, email, phoneNumber);
        this.speciality = speciality;
        this.authorised = authorised;
    }

    public boolean canSendNotification() {
        return authorised;
    }

    public String getSpeciality() { return speciality; }
}
