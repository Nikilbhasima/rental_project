package com.my_housing.rental_backend;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.core.payment.service.PaymentService;
import com.my_housing.rental_backend.core.room.entity.Room;
import com.my_housing.rental_backend.core.room.repo.RoomRepository;
import com.my_housing.rental_backend.core.room.service.RoomService;
import com.my_housing.rental_backend.core.tenancy.dto.TenancyDtos;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.core.tenancy.service.TenancyService;
import com.my_housing.rental_backend.core.tenant.service.TenantService;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.enums.RoomStatus;
import com.my_housing.rental_backend.core.flat.entity.Flat;
import com.my_housing.rental_backend.core.house.entity.House;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenancyServiceTest {

    @Mock TenancyRepository tenancyRepository;
    @Mock RoomRepository roomRepository;
    @Mock TenantService tenantService;
    @Mock RoomService roomService;
    @Mock PaymentService paymentService;

    private TenancyService service;
    private User tenant;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-11-24T00:00:00Z"), ZoneOffset.UTC);
        service = new TenancyService(tenancyRepository, roomRepository, tenantService, roomService, paymentService, clock);
        tenant = User.builder().id(42L).enabled(true).build();
    }

    private Room room(long id, long flatId, long houseId, RoomStatus status) {
        House house = House.builder().id(houseId).name("H" + houseId).build();
        Flat flat = Flat.builder().id(flatId).house(house).name("F" + flatId).build();
        return Room.builder().id(id).flat(flat).name("Room " + id).monthlyRent(10000L).status(status).build();
    }

    @Test
    void assignRooms_rejectsRentedRoom() {
        when(tenantService.requireTenant(42L)).thenReturn(tenant);
        when(roomService.requireVisible(1L)).thenReturn(room(1L, 10L, 100L, RoomStatus.RENTED));

        assertThatThrownBy(() -> service.assignRooms(42L, "2026-11-01",
                List.of(new TenancyDtos.RoomAssignment(1L, 10000L))))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already rented");
        verify(tenancyRepository, never()).save(any());
    }

    @Test
    void assignRooms_rejectsRoomsFromTwoHouses() {
        when(tenantService.requireTenant(42L)).thenReturn(tenant);
        when(roomService.requireVisible(1L)).thenReturn(room(1L, 10L, 100L, RoomStatus.VACANT));
        when(roomService.requireVisible(2L)).thenReturn(room(2L, 20L, 200L, RoomStatus.VACANT));
        when(tenancyRepository.findByTenantAndEndDateIsNullOrderByStartDateDescIdDesc(tenant)).thenReturn(List.of());

        assertThatThrownBy(() -> service.assignRooms(42L, "2026-11-01", List.of(
                new TenancyDtos.RoomAssignment(1L, 0L),
                new TenancyDtos.RoomAssignment(2L, 0L))))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("only one house");
        verify(tenancyRepository, never()).save(any());
    }

    @Test
    void assignRooms_assignsVacantRoomsInOneHouse() {
        when(tenantService.requireTenant(42L)).thenReturn(tenant);
        Room r1 = room(1L, 10L, 100L, RoomStatus.VACANT);
        Room r2 = room(2L, 11L, 100L, RoomStatus.VACANT);
        when(roomService.requireVisible(1L)).thenReturn(r1);
        when(roomService.requireVisible(2L)).thenReturn(r2);
        when(tenancyRepository.findByTenantAndEndDateIsNullOrderByStartDateDescIdDesc(tenant)).thenReturn(List.of());

        var result = service.assignRooms(42L, "2026-11-01", List.of(
                new TenancyDtos.RoomAssignment(1L, 10000L),
                new TenancyDtos.RoomAssignment(2L, 20000L)));

        org.assertj.core.api.Assertions.assertThat(result.assigned()).isEqualTo(2);
        org.assertj.core.api.Assertions.assertThat(r1.getStatus()).isEqualTo(RoomStatus.RENTED);
        org.assertj.core.api.Assertions.assertThat(r2.getStatus()).isEqualTo(RoomStatus.RENTED);
        verify(tenancyRepository, org.mockito.Mockito.times(2)).save(any());
        // Monthly payment rows (pro-rated first month + advance applied) are created at assign time.
        verify(paymentService, org.mockito.Mockito.times(2)).ensureRentRows(any());
        verify(paymentService, org.mockito.Mockito.times(2)).logAdvanceReceived(any(), any(), any());
    }
}
