package com.my_housing.rental_backend.core.house.mapper;

import com.my_housing.rental_backend.enums.RoomStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * One room row as read by MyBatis, with the current tenant's fields flattened in
 * (all null when the room is vacant). Photos are read separately (see RoomPhotoRow)
 * so a room with many photos still yields exactly one row here.
 */
@Getter
@Setter
public class RoomRow {
    private Long id;
    private Long flatId;
    private String name;
    private String description;
    private Long monthlyRent;
    private RoomStatus status;

    private Long tenantId;
    private String tenantFullName;
    private String tenantPhone;
    private String tenantEmail;
    private LocalDate tenantMoveInDate;
    private Long tenantAdvancePaid;
    private String tenantCitizenshipCardUrl;
}
