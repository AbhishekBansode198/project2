package onedeoleela.onedeoleela.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import onedeoleela.onedeoleela.Entity.VehicleRequisition;
import onedeoleela.onedeoleela.Entity.Role;
import onedeoleela.onedeoleela.Entity.RequisitionStatus;
import onedeoleela.onedeoleela.Service.VehicleRequisitionService;
import onedeoleela.onedeoleela.Repository.VehicleRequisitionRepository;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle-requisition")
@CrossOrigin
public class VehicleRequisitionController {

    @Autowired
    private VehicleRequisitionService service;

    @Autowired
    private VehicleRequisitionRepository repository;

    // ================= CREATE =================
    @PostMapping
    public VehicleRequisition create(
            @RequestBody VehicleRequisition req,
            @RequestHeader(value = "department", required = false) String department) {

        if (department == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Department header missing"
            );
        }

        if (!canCreate(department)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access Denied"
            );
        }

        // ✅ Set Department
        req.setDepartment(department);

        // ✅ Set ENUM Status (FIXED)
        req.setStatus(RequisitionStatus.PENDING);

        // ✅ Auto Generate Requisition No
        if (req.getRequisitionNo() == null || req.getRequisitionNo().isEmpty()) {
            req.setRequisitionNo("VR-" + System.currentTimeMillis());
        }

        return service.createRequisition(req);
    }

    // ================= GET ALL =================
    @GetMapping
    public List<VehicleRequisition> getAll() {
        return repository.findAll();
    }

    // ================= UPDATE STATUS =================
    @PutMapping("/{id}/status")
    public VehicleRequisition updateStatus(
            @PathVariable Long id,
            @RequestParam RequisitionStatus status) {

        VehicleRequisition req = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Requisition not found"));

        req.setStatus(status);
        return repository.save(req);
    }

    // ================= PERMISSION CHECK =================
    private boolean canCreate(String department) {

        try {
            Role role = Role.valueOf(department.toUpperCase());

            return role == Role.PRODUCTION ||
                    role == Role.PURCHASE ||
                    role == Role.POWDER_COATING ||
                    role == Role.COORDINATOR ||
                    role == Role.SITE_SUPERVISOR ||
                    role == Role.ADMIN;

        } catch (Exception e) {
            return false;
        }
    }
}