package com.my_housing.rental_backend.core.house.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MyBatis reads for "a house's flats, each with its rooms" (see HouseStructureMapper.xml).
 * Three flat queries instead of one nested join: rooms/photos are grouped in Java, so the
 * room x photo cartesian product never duplicates rows and the query count stays at 3
 * regardless of how many flats/rooms the house has. Callers must apply ownership/visibility
 * checks first (HouseService.requireVisible).
 */
public interface HouseStructureMapper {

    List<FlatRow> findFlatsByHouseId(@Param("houseId") Long houseId);

    List<RoomRow> findRoomsByHouseId(@Param("houseId") Long houseId);

    List<RoomPhotoRow> findPhotosByHouseId(@Param("houseId") Long houseId);
}
