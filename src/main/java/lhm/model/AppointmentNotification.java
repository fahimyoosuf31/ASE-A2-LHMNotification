package lhm.model;

import java.time.LocalDate;

public class AppointmentNotification extends Notification {
    private final LocalDate appointmentDate;

    public AppointmentNotification(int id, String message, LocalDate appointmentDate) {
        super(id, message, NotificationPurpose.APPOINTMENT);
        this.appointmentDate = appointmentDate;
    }

    @Override
    public String formatMessage() {
        return "[APPOINTMENT] " + getMessage() + " (Date: " + appointmentDate + ")";
    }

    public LocalDate getAppointmentDate() { return appointmentDate; }
}


