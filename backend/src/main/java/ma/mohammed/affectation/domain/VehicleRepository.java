package ma.mohammed.affectation.domain;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    boolean existsByPlateIgnoreCaseAndIdNot(String plate, Long id);
    boolean existsByPlateIgnoreCase(String plate);
}
