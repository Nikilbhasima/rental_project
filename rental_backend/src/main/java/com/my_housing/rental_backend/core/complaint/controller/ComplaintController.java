package com.my_housing.rental_backend.core.complaint.controller;

import com.my_housing.rental_backend.config.response.MessageParameter;
import com.my_housing.rental_backend.core.complaint.dto.ComplaintDtos;
import com.my_housing.rental_backend.core.complaint.service.ComplaintService;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.enums.RoleName;
import com.my_housing.rental_backend.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;
    private final CurrentUser currentUser;

    /** Tenant sees their own; owner sees all. */
    @GetMapping
    @MessageParameter(message = "Complaints fetched successfully")
    List<ComplaintDtos.ComplaintViewResponse> list() {
        User user = currentUser.require();
        if (currentUser.hasRole(user, RoleName.OWNER) || currentUser.isSuperAdmin(user)) {
            return complaintService.getAllComplaints();
        }
        return complaintService.getMyComplaints(user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @MessageParameter(message = "Complaint added successfully")
    ComplaintDtos.ComplaintViewResponse create(@Valid @RequestBody ComplaintDtos.ComplaintInput input) {
        return complaintService.addComplaint(currentUser.require(), input);
    }

    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void updateStatus(@PathVariable Long id,
                      @Valid @RequestBody ComplaintDtos.UpdateComplaintStatusRequest req) {
        complaintService.updateStatus(id, req.status(), req.note());
    }
}
