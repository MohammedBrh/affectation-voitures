package ma.mohammed.affectation.service;

import ma.mohammed.affectation.domain.*;
import ma.mohammed.affectation.notify.MessageBuilder;
import ma.mohammed.affectation.notify.NotificationService;
import ma.mohammed.affectation.notify.PhoneNumbers;
import ma.mohammed.affectation.notify.SendResult;
import ma.mohammed.affectation.web.dto.AssignmentRequest;
import ma.mohammed.affectation.web.dto.AssignmentView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class AssignmentService {
    private final AssignmentRepository assignments;
    private final PersonRepository persons;
    private final DriverRepository drivers;
    private final VehicleRepository vehicles;
    private final SettingsService settings;
    private final NotificationService notifier;

    public AssignmentService(AssignmentRepository assignments, PersonRepository persons, DriverRepository drivers,
                             VehicleRepository vehicles, SettingsService settings, NotificationService notifier) {
        this.assignments = assignments;
        this.persons = persons;
        this.drivers = drivers;
        this.vehicles = vehicles;
        this.settings = settings;
        this.notifier = notifier;
    }

    @Transactional(readOnly = true)
    public List<AssignmentView> list(LocalDate from, LocalDate to) {
        AppSettings s = settings.get();
        return assignments.search(from, to).stream().map(a -> view(a, s, false)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AssignmentView get(Long id) {
        return view(find(id), settings.get(), true);
    }

    @Transactional
    public AssignmentView create(AssignmentRequest r) {
        Assignment a = new Assignment();
        apply(a, r);
        a = assignments.save(a);
        AppSettings s = settings.get();
        notifyDriver(a, s, s.isNotifyDriverOnAssign());
        return view(a, s, true);
    }

    @Transactional
    public AssignmentView update(Long id, AssignmentRequest r) {
        Assignment a = find(id);
        Long oldDriver = a.getDriver().getId();
        apply(a, r);
        AppSettings s = settings.get();
        boolean driverChanged = !Objects.equals(oldDriver, a.getDriver().getId());
        // Nouveau chauffeur = nouvelle affectation pour lui ; sinon on suit le réglage « à la modification ».
        if (a.getStatus() != AssignmentStatus.ANNULEE) {
            notifyDriver(a, s, driverChanged ? s.isNotifyDriverOnAssign() : s.isNotifyDriverOnUpdate());
        }
        return view(a, s, true);
    }

    @Transactional
    public AssignmentView setStatus(Long id, AssignmentStatus status) {
        Assignment a = find(id);
        a.setStatus(status);
        return view(a, settings.get(), false);
    }

    /** Renvoi manuel de la notification au chauffeur (bouton du tableau de bord). */
    @Transactional
    public AssignmentView renotify(Long id) {
        Assignment a = find(id);
        AppSettings s = settings.get();
        notifyDriver(a, s, true);
        return view(a, s, false);
    }

    @Transactional
    public void delete(Long id) {
        assignments.delete(find(id));
    }

    private void notifyDriver(Assignment a, AppSettings s, boolean enabled) {
        if (!enabled) {
            if (a.getNotificationStatus() == null) {
                a.setNotificationStatus(NotificationStatus.DESACTIVEE);
                a.setNotificationInfo("Notification automatique désactivée dans le back-office");
            }
            return;
        }
        String msg = MessageBuilder.render(s.getDriverTemplate(), MessageBuilder.variables(a, s.getCompanyName()));
        SendResult res = notifier.send(s, a.getDriver().getPhone(), msg);
        a.setNotificationStatus(res.getStatus());
        a.setNotificationInfo(res.getInfo());
        a.setNotifiedAt(Instant.now());
    }

    private void apply(Assignment a, AssignmentRequest r) {
        Driver d = drivers.findById(r.getDriverId()).orElseThrow(() -> new NotFoundException("Chauffeur introuvable"));
        Vehicle v = vehicles.findById(r.getVehicleId()).orElseThrow(() -> new NotFoundException("Voiture introuvable"));
        if (r.getPersonId() != null) {
            a.setPerson(persons.findById(r.getPersonId()).orElseThrow(() -> new NotFoundException("Personne introuvable")));
            a.setGuestName(null);
            a.setGuestPhone(null);
            a.setGuestOrganisation(null);
        } else {
            if (r.getGuestName() == null || r.getGuestName().trim().isEmpty()) {
                throw new IllegalArgumentException("Choisis une personne de la liste ou saisis le nom d'une personne externe.");
            }
            if (r.isSaveGuest()) {
                Person p = new Person();
                p.setName(r.getGuestName().trim());
                p.setPhone(trim(r.getGuestPhone()));
                p.setDepartment(trim(r.getGuestOrganisation()));
                p.setExternal(true);
                a.setPerson(persons.save(p));
                a.setGuestName(null);
                a.setGuestPhone(null);
                a.setGuestOrganisation(null);
            } else {
                a.setPerson(null);
                a.setGuestName(r.getGuestName().trim());
                a.setGuestPhone(trim(r.getGuestPhone()));
                a.setGuestOrganisation(trim(r.getGuestOrganisation()));
            }
        }
        a.setDriver(d);
        a.setVehicle(v);
        a.setDate(r.getDate());
        a.setTime(r.getTime());
        a.setPickup(trim(r.getPickup()));
        a.setDestination(trim(r.getDestination()));
        a.setNotes(trim(r.getNotes()));
        if (r.getStatus() != null) a.setStatus(r.getStatus());
    }

    private AssignmentView view(Assignment a, AppSettings s, boolean withWarnings) {
        AssignmentView v = AssignmentView.base(a);
        Map<String, String> vars = MessageBuilder.variables(a, s.getCompanyName());
        v.personMessage = MessageBuilder.render(s.getPersonTemplate(), vars);
        v.driverMessage = MessageBuilder.render(s.getDriverTemplate(), vars);
        v.personPhoneIntl = PhoneNumbers.international(a.personPhone(), s.getCountryCode());
        v.driverPhoneIntl = PhoneNumbers.international(a.getDriver().getPhone(), s.getCountryCode());
        if (withWarnings && a.getId() != null && a.getStatus() != AssignmentStatus.ANNULEE) {
            for (Assignment o : assignments.sameDay(a.getDate(), a.getDriver().getId(), a.getVehicle().getId(), a.getId())) {
                String when = o.getTime() == null ? "" : " à " + o.getTime();
                if (o.getDriver().getId().equals(a.getDriver().getId())) {
                    v.warnings.add("Le chauffeur " + o.getDriver().getName() + " a déjà une affectation ce jour" + when + " (" + o.personName() + ").");
                }
                if (o.getVehicle().getId().equals(a.getVehicle().getId())) {
                    v.warnings.add("La voiture " + o.getVehicle().getPlate() + " est déjà affectée ce jour" + when + " (" + o.personName() + ").");
                }
            }
            if (!a.getDriver().isActive()) v.warnings.add("Le chauffeur est marqué inactif.");
            if (!a.getVehicle().isActive()) v.warnings.add("La voiture est marquée hors service.");
        }
        return v;
    }

    private Assignment find(Long id) {
        return assignments.findById(id).orElseThrow(() -> new NotFoundException("Affectation introuvable"));
    }

    private static String trim(String s) { return s == null || s.trim().isEmpty() ? null : s.trim(); }
}
