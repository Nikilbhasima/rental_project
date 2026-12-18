package com.my_housing.rental_backend.core.complaint.service;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.core.complaint.dto.ComplaintDtos;
import com.my_housing.rental_backend.core.complaint.entity.Complaint;
import com.my_housing.rental_backend.core.complaint.entity.ComplaintUpdate;
import com.my_housing.rental_backend.core.complaint.repo.ComplaintRepository;
import com.my_housing.rental_backend.core.complaint.repo.ComplaintUpdateRepository;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.enums.ComplaintStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/** Complaints: tenants create them about their room; the owner updates status (tenant sees the timeline). */
@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final ComplaintUpdateRepository complaintUpdateRepository;
    private final TenancyRepository tenancyRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<ComplaintDtos.ComplaintViewResponse> getMyComplaints(User tenant) {
        return complaintRepository.findByTenantWithDetails(tenant).stream()
                .sorted(Comparator.comparing(Complaint::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .map(this::toView)
                .toList();
    }

    /** Owner: every complaint. Unresolved first, newest first within each status. */
    @Transactional(readOnly = true)
    public List<ComplaintDtos.ComplaintViewResponse> getAllComplaints() {
        return complaintRepository.findAllWithDetails().stream()
                .sorted(Comparator
                        .comparingInt((Complaint c) -> c.getStatus().ordinal())
                        .thenComparing(Complaint::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toView)
                .toList();
    }

    @Transactional
    public ComplaintDtos.ComplaintViewResponse addComplaint(User tenant, ComplaintDtos.ComplaintInput input) {
        Tenancy tenancy = tenancyRepository.findByIdAndTenant(input.tenancyId(), tenant)
                .orElseThrow(() -> new NotFoundException("Not found."));
        if (!tenancy.isActive()) {
            throw new ConflictException("You no longer rent this room.");
        }
        Complaint saved = complaintRepository.save(Complaint.builder()
                .tenant(tenant).tenancy(tenancy).category(input.category())
                .title(input.title().trim()).description(input.description().trim())
                .status(ComplaintStatus.PENDING).build());
        return complaintRepository.findByIdWithDetails(saved.getId()).map(this::toView).orElseGet(() -> toView(saved));
    }

    /** Owner: changes the status. The optional note is shown to the tenant. */
    @Transactional
    public void updateStatus(Long complaintId, ComplaintStatus status, String note) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new NotFoundException("This complaint no longer exists."));
        if (status == null) throw new ConflictException("Choose a status.");
        if (complaint.getStatus() == status) {
            throw new ConflictException("This complaint is already " + status.name().toLowerCase().replace('_', ' ') + ".");
        }
        String cleanNote = note == null ? "" : note.trim();
        if (cleanNote.length() > 300) throw new ConflictException("The note can be up to 300 characters.");
        complaintUpdateRepository.save(ComplaintUpdate.builder()
                .complaint(complaint).status(status)
                .note(cleanNote.isBlank() ? null : cleanNote)
                .date(Instant.now(clock)).build());
        complaint.setStatus(status);
    }

    public ComplaintDtos.ComplaintViewResponse toView(Complaint c) {
        Tenancy tenancy = c.getTenancy();
        var room = tenancy.getRoom();
        var flat = room.getFlat();
        var house = flat.getHouse();
        User tenant = c.getTenant();
        List<ComplaintDtos.ComplaintUpdateResponse> updates = c.getUpdates() == null ? List.of()
                : c.getUpdates().stream()
                        .sorted(Comparator.comparing(ComplaintUpdate::getId))
                        .map(u -> new ComplaintDtos.ComplaintUpdateResponse(u.getId(), u.getStatus(), u.getNote(), u.getDate()))
                        .toList();
        return new ComplaintDtos.ComplaintViewResponse(c.getId(), tenant.getId(), tenancy.getId(), c.getCategory(),
                c.getTitle(), c.getDescription(), c.getStatus(), c.getCreatedAt(), updates,
                tenant.getFullName() != null ? tenant.getFullName() : "Name not added yet",
                tenant.getPhone() == null ? "" : tenant.getPhone(),
                room.getName(), flat.getName(), house.getName());
    }
}
