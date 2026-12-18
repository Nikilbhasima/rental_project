package com.my_housing.rental_backend;

import com.my_housing.rental_backend.core.file.service.FileStorageService;
import com.my_housing.rental_backend.core.flat.service.FlatService;
import com.my_housing.rental_backend.core.payment.entity.Payment;
import com.my_housing.rental_backend.core.payment.repo.PaymentRepository;
import com.my_housing.rental_backend.core.payment.service.PaymentService;
import com.my_housing.rental_backend.core.room.entity.Room;
import com.my_housing.rental_backend.core.room.repo.PriceChangeRepository;
import com.my_housing.rental_backend.core.room.repo.RoomRepository;
import com.my_housing.rental_backend.core.room.service.RoomService;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.security.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomPriceServiceTest {

    @Mock RoomRepository roomRepository;
    @Mock PriceChangeRepository priceChangeRepository;
    @Mock TenancyRepository tenancyRepository;
    @Mock PaymentRepository paymentRepository;
    @Mock FlatService flatService;
    @Mock FileStorageService fileStorageService;
    @Mock PaymentService paymentService;
    @Mock CurrentUser currentUser;

    private RoomService service;
    private Clock clock;

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(Instant.parse("2026-11-24T00:00:00Z"), ZoneOffset.UTC);
        service = new RoomService(roomRepository, priceChangeRepository, tenancyRepository,
                paymentRepository, flatService, fileStorageService, paymentService, currentUser, clock);
    }

    @Test
    void setRoomPrice_unchangedPrice_returnsFalseAndWritesNothing() {
        Room room = Room.builder().id(1L).monthlyRent(12000L).build();

        boolean changed = service.setRoomPrice(room, 12000L);

        assertThat(changed).isFalse();
        verify(priceChangeRepository, never()).save(any());
    }

    @Test
    void setRoomPrice_changed_updatesUnpaidCurrentMonthAndRecordsHistory() {
        Room room = Room.builder().id(1L).monthlyRent(12000L).build();
        Tenancy tenancy = Tenancy.builder().id(9L).room(room).build();
        Payment current = Payment.builder().id(5L).tenancy(tenancy).month("2026-11")
                .rentAmount(12000L).rentPaidAmount(0L).build();
        when(tenancyRepository.findByRoomAndEndDateIsNull(room)).thenReturn(Optional.of(tenancy));
        when(paymentService.currentMonth()).thenReturn("2026-11");
        when(paymentRepository.findByTenancyAndMonth(tenancy, "2026-11")).thenReturn(Optional.of(current));

        boolean changed = service.setRoomPrice(room, 15000L);

        assertThat(changed).isTrue();
        assertThat(room.getMonthlyRent()).isEqualTo(15000L);
        assertThat(current.getRentAmount()).isEqualTo(15000L);
        verify(priceChangeRepository).save(any());
        // ensureRentRows is delegated so missing months are created first
        verify(paymentService).ensureRentRows(tenancy);
    }

    @Test
    void setRoomPrice_paidCurrentMonth_keepsPastAmount() {
        Room room = Room.builder().id(1L).monthlyRent(12000L).build();
        Tenancy tenancy = Tenancy.builder().id(9L).room(room).build();
        Payment current = Payment.builder().id(5L).tenancy(tenancy).month("2026-11")
                .rentAmount(12000L).rentPaidAmount(5000L).build();
        when(tenancyRepository.findByRoomAndEndDateIsNull(room)).thenReturn(Optional.of(tenancy));
        when(paymentService.currentMonth()).thenReturn("2026-11");
        when(paymentRepository.findByTenancyAndMonth(tenancy, "2026-11")).thenReturn(Optional.of(current));

        service.setRoomPrice(room, 15000L);

        assertThat(current.getRentAmount()).isEqualTo(12000L);
    }
}
