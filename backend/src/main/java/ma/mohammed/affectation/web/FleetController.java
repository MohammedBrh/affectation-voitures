package ma.mohammed.affectation.web;

import ma.mohammed.affectation.domain.Driver;
import ma.mohammed.affectation.domain.Person;
import ma.mohammed.affectation.domain.Vehicle;
import ma.mohammed.affectation.service.FleetService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api")
public class FleetController {
    private final FleetService fleet;

    public FleetController(FleetService fleet) { this.fleet = fleet; }

    @GetMapping("/vehicles") public List<Vehicle> vehicles() { return fleet.vehicles(); }
    @PostMapping("/vehicles") @ResponseStatus(HttpStatus.CREATED)
    public Vehicle createVehicle(@Valid @RequestBody Vehicle v) { return fleet.saveVehicle(null, v); }
    @PutMapping("/vehicles/{id}") public Vehicle updateVehicle(@PathVariable Long id, @Valid @RequestBody Vehicle v) { return fleet.saveVehicle(id, v); }
    @DeleteMapping("/vehicles/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVehicle(@PathVariable Long id) { fleet.deleteVehicle(id); }

    @GetMapping("/drivers") public List<Driver> drivers() { return fleet.drivers(); }
    @PostMapping("/drivers") @ResponseStatus(HttpStatus.CREATED)
    public Driver createDriver(@Valid @RequestBody Driver d) { return fleet.saveDriver(null, d); }
    @PutMapping("/drivers/{id}") public Driver updateDriver(@PathVariable Long id, @Valid @RequestBody Driver d) { return fleet.saveDriver(id, d); }
    @DeleteMapping("/drivers/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDriver(@PathVariable Long id) { fleet.deleteDriver(id); }

    @GetMapping("/persons") public List<Person> persons() { return fleet.persons(); }
    @PostMapping("/persons") @ResponseStatus(HttpStatus.CREATED)
    public Person createPerson(@Valid @RequestBody Person p) { return fleet.savePerson(null, p); }
    @PutMapping("/persons/{id}") public Person updatePerson(@PathVariable Long id, @Valid @RequestBody Person p) { return fleet.savePerson(id, p); }
    @DeleteMapping("/persons/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePerson(@PathVariable Long id) { fleet.deletePerson(id); }
}
