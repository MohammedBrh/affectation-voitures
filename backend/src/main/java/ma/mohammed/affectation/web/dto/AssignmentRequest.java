package ma.mohammed.affectation.web.dto;

import ma.mohammed.affectation.domain.AssignmentStatus;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Création / modification d'une affectation.
 * Soit personId (personne enregistrée), soit guestName (personne hors société saisie librement).
 */
public class AssignmentRequest {
    private Long personId;
    @Size(max = 100) private String guestName;
    @Size(max = 30) private String guestPhone;
    @Size(max = 100) private String guestOrganisation;
    /** Enregistrer aussi la personne externe dans la liste du personnel. */
    private boolean saveGuest;
    @NotNull private Long driverId;
    @NotNull private Long vehicleId;
    @NotNull private LocalDate date;
    private LocalTime time;
    @Size(max = 200) private String pickup;
    @Size(max = 200) private String destination;
    @Size(max = 500) private String notes;
    private AssignmentStatus status;

    public Long getPersonId() { return personId; }
    public void setPersonId(Long v) { personId = v; }
    public String getGuestName() { return guestName; }
    public void setGuestName(String v) { guestName = v; }
    public String getGuestPhone() { return guestPhone; }
    public void setGuestPhone(String v) { guestPhone = v; }
    public String getGuestOrganisation() { return guestOrganisation; }
    public void setGuestOrganisation(String v) { guestOrganisation = v; }
    public boolean isSaveGuest() { return saveGuest; }
    public void setSaveGuest(boolean v) { saveGuest = v; }
    public Long getDriverId() { return driverId; }
    public void setDriverId(Long v) { driverId = v; }
    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long v) { vehicleId = v; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate v) { date = v; }
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime v) { time = v; }
    public String getPickup() { return pickup; }
    public void setPickup(String v) { pickup = v; }
    public String getDestination() { return destination; }
    public void setDestination(String v) { destination = v; }
    public String getNotes() { return notes; }
    public void setNotes(String v) { notes = v; }
    public AssignmentStatus getStatus() { return status; }
    public void setStatus(AssignmentStatus v) { status = v; }
}
