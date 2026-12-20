package lhm.model;

public class TreatmentUpdateNotification extends Notification {
    private final int treatmentId;

    public TreatmentUpdateNotification(int id, String message, int treatmentId) {
        super(id, message, NotificationPurpose.TREATMENT_UPDATE);
        this.treatmentId = treatmentId;
    }

    @Override
    public String formatMessage() {
        return "[TREATMENT UPDATE] " + getMessage() + " (Treatment ref: " + treatmentId + ")";
    }

    public int getTreatmentId() { return treatmentId; }
}
