package onedeoleela.onedeoleela.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import onedeoleela.onedeoleela.Entity.VehicleRequisition;
import onedeoleela.onedeoleela.Entity.RequisitionStatus;
import onedeoleela.onedeoleela.Repository.VehicleRequisitionRepository;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class VehicleRequisitionService {

    @Autowired
    private VehicleRequisitionRepository repository;

    // ================= CREATE =================
    public VehicleRequisition createRequisition(VehicleRequisition req) {

        // Auto Requisition Number
        req.setRequisitionNo(generateReqNo());

        // ✅ Use user date if provided
        if (req.getRequisitionDate() == null) {
            req.setRequisitionDate(LocalDate.now());
        }

        // ✅ Use user time if provided
        if (req.getRequisitionTime() == null) {
            req.setRequisitionTime(LocalTime.now());
        }

        // ✅ Default ENUM Status
        if (req.getStatus() == null) {
            req.setStatus(RequisitionStatus.PENDING);
        }

        return repository.save(req);
    }

    // ================= UPDATE STATUS =================
    public VehicleRequisition updateStatus(Long id, RequisitionStatus status) {

        VehicleRequisition req = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Requisition not found"));

        req.setStatus(status);

        return repository.save(req);
    }

    // ================= AUTO REQ NO =================
    private String generateReqNo() {

        VehicleRequisition last =
                repository.findTopByOrderByIdDesc();

        int nextNumber = 1;

        if (last != null && last.getRequisitionNo() != null) {

            String[] parts = last.getRequisitionNo().split("-");

            nextNumber = Integer.parseInt(parts[2]) + 1;
        }

        int year = LocalDate.now().getYear();

        return String.format("VR-%d-%04d", year, nextNumber);
    }
}