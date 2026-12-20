package lhm.model;

/** A patient of LHM (LHM calls patients "clients"). Inherits everything from Recipient. */
public class Client extends Recipient {
    public Client(int recipientId, String name, String email, String phoneNumber) {
        super(recipientId, name, email, phoneNumber);
    }
}
