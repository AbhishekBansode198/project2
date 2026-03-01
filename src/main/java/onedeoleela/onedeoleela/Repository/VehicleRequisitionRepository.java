package onedeoleela.onedeoleela.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import onedeoleela.onedeoleela.Entity.VehicleRequisition;
import java.util.Optional;

public interface VehicleRequisitionRepository
        extends JpaRepository<VehicleRequisition, Long> {

    VehicleRequisition findTopByOrderByIdDesc();
    Optional<VehicleRequisition> findByRequisitionNo(String requisitionNo);
}