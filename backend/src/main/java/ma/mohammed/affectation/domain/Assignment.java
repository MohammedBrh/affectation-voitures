package ma.mohammed.affectation.domain;

import javax.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Affectation : une personne (enregistrée ou saisie librement) transportée
 * par un chauffeur avec une voiture, à une date et une heure.
 */
@Entity
@Table(name = "assignment", indexes = @Index(name = "idx_assignment_date", columnList = "date"))
public class Assignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Personne enregistrée (null si nom saisi librement). */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "person_id")
    private Person person;

    /** Personne hors société saisie directement dans l'affectation. */
    @Column(length = 100) private String guestName;
    @Column(length = 30) private String guestPhone;
    @Column(length = 100) private String guestOrganisation;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "driver_id", nullable = false)
    private Driver driver;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(nullable = false)
    private LocalDate date;
    private LocalTime time;

    @Column(length = 200) private String pickup;
    @Column(length = 200) private String destination;
    @Column(length = 500) private String notes;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private AssignmentStatus status = AssignmentStatus.PLANIFIEE;

    @Enumerated(EnumType.STRING) @Column(length = 20)
    private NotificationStatus notificationStatus;
    @Column(length = 500) private String notificationInfo;
    private Instant notifiedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    // --- accès pratiques (personne enregistrée ou saisie libre) ---
    public String personName() { return person != null ? person.getName() : guestName; }
    public String personPhone() { return person != null ? person.getPhone() : guestPhone; }
    public boolean personExternal() { return person == null || person.isExternal(); }
    public String personOrganisation() { return person != null ? person.getDepartment() : guestOrganisation; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Person getPerson() { return person; }
    public void setPerson(Person person) { this.person = person; }
    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }
    public String getGuestPhone() { return guestPhone; }
    public void setGuestPhone(String guestPhone) { this.guestPhone = guestPhone; }
    public String getGuestOrganisation() { return guestOrganisation; }
    public void setGuestOrganisation(String guestOrganisation) { this.guestOrganisation = guestOrganisation; }
    public Driver getDriver() { return driver; }
    public void setDriver(Driver driver) { this.driver = driver; }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }
    public String getPickup() { return pickup; }
    public void setPickup(String pickup) { this.pickup = pickup; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public AssignmentStatus getStatus() { return status; }
    public void setStatus(AssignmentStatus status) { this.status = status; }
    public NotificationStatus getNotificationStatus() { return notificationStatus; }
    public void setNotificationStatus(NotificationStatus notificationStatus) { this.notificationStatus = notificationStatus; }
    public String getNotificationInfo() { return notificationInfo; }
    public void setNotificationInfo(String notificationInfo) { this.notificationInfo = notificationInfo; }
    public Instant getNotifiedAt() { return notifiedAt; }
    public void setNotifiedAt(Instant notifiedAt) { this.notifiedAt = notifiedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
