package ma.mohammed.affectation.service;

import ma.mohammed.affectation.domain.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Voitures, chauffeurs et personnel. */
@Service
@Transactional
public class FleetService {
    private final VehicleRepository vehicles;
    private final DriverRepository drivers;
    private final PersonRepository persons;
    private final AssignmentRepository assignments;

    public FleetService(VehicleRepository vehicles, DriverRepository drivers, PersonRepository persons,
                        AssignmentRepository assignments) {
        this.vehicles = vehicles;
        this.drivers = drivers;
        this.persons = persons;
        this.assignments = assignments;
    }

    // --- voitures ---
    @Transactional(readOnly = true)
    public List<Vehicle> vehicles() { return vehicles.findAll(Sort.by("plate")); }

    public Vehicle saveVehicle(Long id, Vehicle v) {
        v.setPlate(v.getPlate().trim().toUpperCase());
        boolean taken = id == null ? vehicles.existsByPlateIgnoreCase(v.getPlate())
                                   : vehicles.existsByPlateIgnoreCaseAndIdNot(v.getPlate(), id);
        if (taken) throw new ConflictException("Une voiture avec l'immatriculation " + v.getPlate() + " existe déjà.");
        if (id != null && !vehicles.existsById(id)) throw new NotFoundException("Voiture introuvable");
        v.setId(id);
        return vehicles.save(v);
    }

    public void deleteVehicle(Long id) {
        if (assignments.countByVehicleId(id) > 0) {
            throw new ConflictException("Cette voiture a des affectations. Marque-la plutôt « hors service ».");
        }
        vehicles.deleteById(id);
    }

    // --- chauffeurs ---
    @Transactional(readOnly = true)
    public List<Driver> drivers() { return drivers.findAll(Sort.by("name")); }

    public Driver saveDriver(Long id, Driver d) {
        if (id != null && !drivers.existsById(id)) throw new NotFoundException("Chauffeur introuvable");
        d.setId(id);
        d.setName(d.getName().trim());
        return drivers.save(d);
    }

    public void deleteDriver(Long id) {
        if (assignments.countByDriverId(id) > 0) {
            throw new ConflictException("Ce chauffeur a des affectations. Marque-le plutôt « inactif ».");
        }
        drivers.deleteById(id);
    }

    // --- personnel ---
    @Transactional(readOnly = true)
    public List<Person> persons() { return persons.findAll(Sort.by("name")); }

    public Person savePerson(Long id, Person p) {
        if (id != null && !persons.existsById(id)) throw new NotFoundException("Personne introuvable");
        p.setId(id);
        p.setName(p.getName().trim());
        return persons.save(p);
    }

    public void deletePerson(Long id) {
        if (assignments.countByPersonId(id) > 0) {
            throw new ConflictException("Cette personne a des affectations. Supprime d'abord ses affectations.");
        }
        persons.deleteById(id);
    }
}
