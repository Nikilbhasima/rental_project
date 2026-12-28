package com.my_housing.rental_backend.core.house.mapper;

import lombok.Getter;
import lombok.Setter;

/** One flat row as read by MyBatis (aliases in HouseStructureMapper.xml match these setters). */
@Getter
@Setter
public class FlatRow {
    private Long id;
    private Long houseId;
    private String name;
}
