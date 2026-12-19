package ma.mohammed.affectation.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    @Query("select a from Assignment a where (:from is null or a.date >= :from) and (:to is null or a.date <= :to) "
         + "order by a.date desc, a.time desc, a.id desc")
    List<Assignment> search(@Param("from") LocalDate from, @Param("to") LocalDate to);

    long countByDriverId(Long driverId);
    long countByVehicleId(Long vehicleId);
    long countByPersonId(Long personId);

    /** Affectations actives qui utilisent déjà ce chauffeur ou cette voiture le même jour. */
    @Query("select a from Assignment a where a.date = :date and a.status <> ma.mohammed.affectation.domain.AssignmentStatus.ANNULEE "
         + "and a.status <> ma.mohammed.affectation.domain.AssignmentStatus.TERMINEE "
         + "and (a.driver.id = :driverId or a.vehicle.id = :vehicleId) and (:excludeId is null or a.id <> :excludeId)")
    List<Assignment> sameDay(@Param("date") LocalDate date, @Param("driverId") Long driverId,
                             @Param("vehicleId") Long vehicleId, @Param("excludeId") Long excludeId);
}
