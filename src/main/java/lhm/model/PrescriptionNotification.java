package lhm.model;

public class PrescriptionNotification extends Notification {
    private final int prescriptionId;

    public PrescriptionNotification(int id, String message, int prescriptionId) {
        super(id, message, NotificationPurpose.PRESCRIPTION);
        this.prescriptionId = prescriptionId;
    }

    @Override
    public String formatMessage() {
        return "[PRESCRIPTION] " + getMessage() + " (Prescription ref: " + prescriptionId + ")";
    }

    public int getPrescriptionId() { return prescriptionId; }
}
