package com.my_housing.rental_backend.core.member.dto;

import com.my_housing.rental_backend.enums.MemberType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public final class MemberDtos {
    private MemberDtos() {}

    public record MemberRequest(
            @NotBlank(message = "Enter the member's name.") String fullName,
            @NotNull(message = "Choose family member or friend.") MemberType type,
            String relationship,
            String phone,
            LocalDate dateOfBirth,
            String occupation
    ) {}

    public record MemberResponse(Long id, Long tenantId, String fullName, MemberType type, String relationship,
                                 String phone, LocalDate dateOfBirth, String occupation) {}
}
