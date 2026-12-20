package lhm.model;

/**
 * Abstract parent of everyone who can receive a notification.
 * Shows ABSTRACTION (cannot be instantiated), ENCAPSULATION (private fields,
 * public getters) and INHERITANCE (Client and Practitioner extend it).
 */
public abstract class Recipient {
    private final int recipientId;
    private final String name;
    private final String email;
    private final String phoneNumber;

    protected Recipient(int recipientId, String name, String email, String phoneNumber) {
        this.recipientId = recipientId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public String getContactDetails() {
        return "Email: " + email + ", Phone: " + phoneNumber;
    }

    /** Valid when there is a plausible email address or a non-blank phone number. */
    public boolean validateContactDetails() {
        boolean emailOk = email != null && email.contains("@");
        boolean phoneOk = phoneNumber != null && !phoneNumber.isBlank();
        return emailOk || phoneOk;
    }

    public int getRecipientId() { return recipientId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
}
