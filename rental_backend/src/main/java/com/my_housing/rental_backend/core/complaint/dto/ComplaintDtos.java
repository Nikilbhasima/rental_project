package com.my_housing.rental_backend.core.complaint.dto;

import com.my_housing.rental_backend.enums.ComplaintCategory;
import com.my_housing.rental_backend.enums.ComplaintStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public final class ComplaintDtos {
    private ComplaintDtos() {}

    public record ComplaintUpdateResponse(Long id, ComplaintStatus status, String note, Instant date) {}

    /** A complaint with the names the screens need (works for both tenant and owner views). */
    public record ComplaintViewResponse(Long id, Long tenantId, Long tenancyId, ComplaintCategory category,
                                        String title, String description, ComplaintStatus status, Instant createdAt,
                                        List<ComplaintUpdateResponse> updates,
                                        String tenantName, String tenantPhone,
                                        String roomName, String flatName, String houseName) {}

    public record ComplaintInput(
            @NotNull(message = "Choose a room.") Long tenancyId,
            @NotNull(message = "Choose a category.") ComplaintCategory category,
            @NotBlank(message = "Enter a short title, at least 3 characters.")
            @Size(min = 3, max = 100, message = "The title can be up to 100 characters.") String title,
            @NotBlank(message = "Describe the problem in at least 10 characters.")
            @Size(min = 10, max = 1000, message = "The description can be up to 1000 characters.") String description
    ) {}

    public record UpdateComplaintStatusRequest(
            @NotNull(message = "Choose a status.") ComplaintStatus status,
            @Size(max = 300, message = "The note can be up to 300 characters.") String note
    ) {}
}
