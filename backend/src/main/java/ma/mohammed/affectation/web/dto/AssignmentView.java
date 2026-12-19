package ma.mohammed.affectation.web.dto;

import ma.mohammed.affectation.domain.Assignment;
import ma.mohammed.affectation.domain.AssignmentStatus;
import ma.mohammed.affectation.domain.NotificationStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Affectation telle qu'affichée, avec les messages prêts à envoyer et les numéros au format international. */
public class AssignmentView {
    public Long id;
    public LocalDate date;
    public LocalTime time;
    public String pickup;
    public String destination;
    public String notes;
    public AssignmentStatus status;

    public Long personId;
    public String personName;
    public String personPhone;
    /** Numéro international sans « + » (pour wa.me, sms:, tel:). */
    public String personPhoneIntl;
    public boolean personExternal;
    public String personOrganisation;
    /** true si la personne a été saisie librement (hors liste du personnel). */
    public boolean guest;

    public Long driverId;
    public String driverName;
    public String driverPhone;
    public String driverPhoneIntl;

    public Long vehicleId;
    public String vehicleLabel;
    public String vehiclePlate;

    /** Message pour la personne transportée. */
    public String personMessage;
    /** Message pour le chauffeur. */
    public String driverMessage;

    public NotificationStatus notificationStatus;
    public String notificationInfo;
    public Instant notifiedAt;

    /** Avertissements (chauffeur ou voiture déjà pris le même jour...). */
    public List<String> warnings = new ArrayList<>();

    public static AssignmentView base(Assignment a) {
        AssignmentView v = new AssignmentView();
        v.id = a.getId();
        v.date = a.getDate();
        v.time = a.getTime();
        v.pickup = a.getPickup();
        v.destination = a.getDestination();
        v.notes = a.getNotes();
        v.status = a.getStatus();
        v.personId = a.getPerson() == null ? null : a.getPerson().getId();
        v.guest = a.getPerson() == null;
        v.personName = a.personName();
        v.personPhone = a.personPhone();
        v.personExternal = a.personExternal();
        v.personOrganisation = a.personOrganisation();
        v.driverId = a.getDriver().getId();
        v.driverName = a.getDriver().getName();
        v.driverPhone = a.getDriver().getPhone();
        v.vehicleId = a.getVehicle().getId();
        v.vehicleLabel = a.getVehicle().label();
        v.vehiclePlate = a.getVehicle().getPlate();
        v.notificationStatus = a.getNotificationStatus();
        v.notificationInfo = a.getNotificationInfo();
        v.notifiedAt = a.getNotifiedAt();
        return v;
    }
}
