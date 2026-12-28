package com.my_housing.rental_backend;

import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.core.file.service.FileStorageService;
import com.my_housing.rental_backend.core.flat.dto.FlatDtos;
import com.my_housing.rental_backend.core.house.mapper.FlatRow;
import com.my_housing.rental_backend.core.house.mapper.HouseStructureMapper;
import com.my_housing.rental_backend.core.house.mapper.RoomPhotoRow;
import com.my_housing.rental_backend.core.house.mapper.RoomRow;
import com.my_housing.rental_backend.core.house.service.HouseService;
import com.my_housing.rental_backend.core.house.service.HouseStructureService;
import com.my_housing.rental_backend.enums.RoomStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HouseStructureServiceTest {

    @Mock HouseStructureMapper mapper;
    @Mock HouseService houseService;
    @Mock FileStorageService fileStorageService;

    private HouseStructureService service;

    @BeforeEach
    void setUp() {
        service = new HouseStructureService(mapper, houseService, fileStorageService);
    }

    /** Mirror FileStorageService: stored paths are relative, responses absolute. */
    private void stubAbsoluteUrls() {
        when(fileStorageService.toAbsoluteUrls(any()))
                .thenAnswer(inv -> ((List<String>) inv.getArgument(0)).stream()
                        .map(p -> p == null ? null : "http://localhost:8081" + p).toList());
        when(fileStorageService.toAbsoluteUrl(any()))
                .thenAnswer(inv -> {
                    String p = inv.getArgument(0);
                    return p == null ? null : "http://localhost:8081" + p;
                });
    }

    private FlatRow flat(long id, long houseId, String name) {
        FlatRow row = new FlatRow();
        row.setId(id);
        row.setHouseId(houseId);
        row.setName(name);
        return row;
    }

    private RoomRow room(long id, long flatId, String name, long rent) {
        RoomRow row = new RoomRow();
        row.setId(id);
        row.setFlatId(flatId);
        row.setName(name);
        row.setDescription("desc " + name);
        row.setMonthlyRent(rent);
        row.setStatus(RoomStatus.VACANT);
        return row;
    }

    private RoomPhotoRow photo(long roomId, String url) {
        RoomPhotoRow row = new RoomPhotoRow();
        row.setRoomId(roomId);
        row.setPhotoUrl(url);
        return row;
    }

    @Test
    void listFlatsWithRooms_groupsRoomsAndPhotosUnderTheirFlat() {
        stubAbsoluteUrls();
        RoomRow rented = room(3L, 2L, "Room 2", 2000L);
        rented.setStatus(RoomStatus.RENTED);
        rented.setTenantId(9L);
        rented.setTenantFullName("Ram Bahadur");
        rented.setTenantPhone("9800000000");
        rented.setTenantEmail("ram@example.com");
        rented.setTenantMoveInDate(LocalDate.of(2026, 1, 5));
        rented.setTenantAdvancePaid(5000L);
        rented.setTenantCitizenshipCardUrl("/uploads/citizenship/card.jpg");

        when(mapper.findFlatsByHouseId(1L)).thenReturn(List.of(
                flat(1L, 1L, "Flat 1"), flat(2L, 1L, "Flat 2"), flat(3L, 1L, "Flat 3")));
        when(mapper.findRoomsByHouseId(1L)).thenReturn(List.of(
                room(2L, 1L, "Room 1", 1000L), rented));
        when(mapper.findPhotosByHouseId(1L)).thenReturn(List.of(
                photo(2L, "/uploads/rooms/a.jpg"), photo(2L, "/uploads/rooms/b.jpg"),
                photo(3L, "/uploads/rooms/c.jpg")));

        List<FlatDtos.FlatWithRoomsResponse> result = service.listFlatsWithRooms(1L);

        assertThat(result).hasSize(3);
        assertThat(result.get(0).getName()).isEqualTo("Flat 1");
        assertThat(result.get(0).getHouseId()).isEqualTo(1L);
        assertThat(result.get(0).getRooms()).hasSize(1);
        assertThat(result.get(0).getRooms().get(0).name()).isEqualTo("Room 1");
        assertThat(result.get(0).getRooms().get(0).monthlyRent()).isEqualTo(1000L);
        assertThat(result.get(0).getRooms().get(0).status()).isEqualTo(RoomStatus.VACANT);
        assertThat(result.get(0).getRooms().get(0).tenant()).isNull();
        assertThat(result.get(0).getRooms().get(0).photos())
                .containsExactly("http://localhost:8081/uploads/rooms/a.jpg",
                        "http://localhost:8081/uploads/rooms/b.jpg");

        assertThat(result.get(1).getRooms()).hasSize(1);
        var tenant = result.get(1).getRooms().get(0).tenant();
        assertThat(tenant).isNotNull();
        assertThat(tenant.id()).isEqualTo(9L);
        assertThat(tenant.fullName()).isEqualTo("Ram Bahadur");
        assertThat(tenant.moveInDate()).isEqualTo(LocalDate.of(2026, 1, 5));
        assertThat(tenant.advancePaid()).isEqualTo(5000L);
        assertThat(tenant.citizenshipCardUrl())
                .isEqualTo("http://localhost:8081/uploads/citizenship/card.jpg");
        assertThat(result.get(1).getRooms().get(0).photos())
                .containsExactly("http://localhost:8081/uploads/rooms/c.jpg");

        // Flat with no rooms still appears, with an empty list.
        assertThat(result.get(2).getRooms()).isEmpty();
    }

    @Test
    void listFlatsWithRooms_houseNotVisible_throwsBeforeQuerying() {
        when(houseService.requireVisible(99L)).thenThrow(new NotFoundException("House not found."));

        assertThatThrownBy(() -> service.listFlatsWithRooms(99L))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(mapper);
    }

    @Test
    void listFlatsWithRooms_noFlats_returnsEmptyWithoutExtraQueries() {
        when(mapper.findFlatsByHouseId(1L)).thenReturn(List.of());

        assertThat(service.listFlatsWithRooms(1L)).isEmpty();

        verify(mapper, never()).findRoomsByHouseId(any());
        verify(mapper, never()).findPhotosByHouseId(any());
    }

    @Test
    void listFlatsWithRooms_flatsButNoRooms_skipsPhotoQuery() {
        when(mapper.findFlatsByHouseId(1L)).thenReturn(List.of(flat(1L, 1L, "Flat 1")));
        when(mapper.findRoomsByHouseId(1L)).thenReturn(List.of());

        List<FlatDtos.FlatWithRoomsResponse> result = service.listFlatsWithRooms(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRooms()).isEmpty();
        verify(mapper, never()).findPhotosByHouseId(any());
    }
}
