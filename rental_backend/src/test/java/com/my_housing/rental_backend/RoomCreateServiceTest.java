package com.my_housing.rental_backend;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.core.file.service.FileStorageService;
import com.my_housing.rental_backend.core.flat.entity.Flat;
import com.my_housing.rental_backend.core.flat.service.FlatService;
import com.my_housing.rental_backend.core.payment.repo.PaymentRepository;
import com.my_housing.rental_backend.core.payment.service.PaymentService;
import com.my_housing.rental_backend.core.room.entity.PriceChange;
import com.my_housing.rental_backend.core.room.entity.Room;
import com.my_housing.rental_backend.core.room.repo.PriceChangeRepository;
import com.my_housing.rental_backend.core.room.repo.RoomRepository;
import com.my_housing.rental_backend.core.room.service.RoomService;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.enums.RoomStatus;
import com.my_housing.rental_backend.security.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomCreateServiceTest {

    @Mock RoomRepository roomRepository;
    @Mock PriceChangeRepository priceChangeRepository;
    @Mock TenancyRepository tenancyRepository;
    @Mock PaymentRepository paymentRepository;
    @Mock FlatService flatService;
    @Mock FileStorageService fileStorageService;
    @Mock PaymentService paymentService;
    @Mock CurrentUser currentUser;

    private RoomService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-11-24T00:00:00Z"), ZoneOffset.UTC);
        service = new RoomService(roomRepository, priceChangeRepository, tenancyRepository,
                paymentRepository, flatService, fileStorageService, paymentService, currentUser, clock);
    }

    private MockMultipartFile photo(String name) {
        return new MockMultipartFile("files", name, "image/jpeg", new byte[]{1});
    }

    @Test
    void create_storesPhotosSavesVacantRoomAndRecordsInitialPrice() {
        Flat flat = Flat.builder().id(7L).build();
        when(flatService.requireVisible(7L)).thenReturn(flat);
        when(fileStorageService.storeImage(any(MultipartFile.class), anyString()))
                .thenReturn("/uploads/rooms/1_a.jpg", "/uploads/rooms/2_b.jpg");
        // Response mapping prefixes stored relative paths with app.base-url.
        when(fileStorageService.toAbsoluteUrls(any())).thenAnswer(inv -> {
            List<String> paths = inv.getArgument(0);
            return paths.stream().map(p -> "http://localhost:8081" + p).toList();
        });
        when(roomRepository.save(any(Room.class))).thenAnswer(inv -> inv.getArgument(0));

        var created = service.create(7L, "  Room 101  ", "  Sunny corner room  ", 15000L,
                List.of(photo("a.jpg"), photo("b.jpg")));

        ArgumentCaptor<Room> roomCaptor = ArgumentCaptor.forClass(Room.class);
        verify(roomRepository).save(roomCaptor.capture());
        Room saved = roomCaptor.getValue();
        assertThat(saved.getFlat()).isSameAs(flat);
        assertThat(saved.getName()).isEqualTo("Room 101");
        assertThat(saved.getDescription()).isEqualTo("Sunny corner room");
        assertThat(saved.getMonthlyRent()).isEqualTo(15000L);
        assertThat(saved.getStatus()).isEqualTo(RoomStatus.VACANT);
        assertThat(saved.getPhotos()).containsExactly("/uploads/rooms/1_a.jpg", "/uploads/rooms/2_b.jpg");

        // Response DTO photos are absolute; the entity above stays relative.
        assertThat(created.photos()).containsExactly(
                "http://localhost:8081/uploads/rooms/1_a.jpg", "http://localhost:8081/uploads/rooms/2_b.jpg");
        assertThat(created.status()).isEqualTo(RoomStatus.VACANT);
        assertThat(created.tenant()).isNull();

        ArgumentCaptor<PriceChange> priceCaptor = ArgumentCaptor.forClass(PriceChange.class);
        verify(priceChangeRepository).save(priceCaptor.capture());
        assertThat(priceCaptor.getValue().getOldPrice()).isNull();
        assertThat(priceCaptor.getValue().getNewPrice()).isEqualTo(15000L);
        assertThat(priceCaptor.getValue().getRoom()).isSameAs(saved);
    }

    @Test
    void create_secondPhotoRejected_deletesFirstStoredPhotoAndSavesNothing() {
        when(flatService.requireVisible(7L)).thenReturn(Flat.builder().id(7L).build());
        when(fileStorageService.storeImage(any(MultipartFile.class), anyString()))
                .thenReturn("/uploads/rooms/1_a.jpg")
                .thenThrow(new ConflictException("Only JPG, PNG or WebP images are allowed."));

        assertThatThrownBy(() -> service.create(7L, "Room 101", null, 15000L,
                List.of(photo("a.jpg"), photo("evil.exe"))))
                .isInstanceOf(ConflictException.class);

        verify(fileStorageService).deleteStoredFile("/uploads/rooms/1_a.jpg");
        verify(roomRepository, never()).save(any(Room.class));
        verify(priceChangeRepository, never()).save(any(PriceChange.class));
    }

    @Test
    void create_duplicateRoomName_rejectedBeforeAnyFileIsStored() {
        Flat flat = Flat.builder().id(7L).build();
        when(flatService.requireVisible(7L)).thenReturn(flat);
        when(roomRepository.existsByFlatAndNameIgnoreCase(flat, "Room 101")).thenReturn(true);

        assertThatThrownBy(() -> service.create(7L, "Room 101", null, 15000L, List.of(photo("a.jpg"))))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already has a room named");

        verify(fileStorageService, never()).storeImage(any(), anyString());
        verify(roomRepository, never()).save(any(Room.class));
    }
}
