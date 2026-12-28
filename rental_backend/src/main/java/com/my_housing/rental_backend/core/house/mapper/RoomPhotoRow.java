package com.my_housing.rental_backend.core.house.mapper;

import lombok.Getter;
import lombok.Setter;

/** One room_photos row as read by MyBatis. */
@Getter
@Setter
public class RoomPhotoRow {
    private Long roomId;
    private String photoUrl;
}
