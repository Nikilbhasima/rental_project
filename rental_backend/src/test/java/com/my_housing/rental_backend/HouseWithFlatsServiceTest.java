package com.my_housing.rental_backend;

import com.my_housing.rental_backend.core.flat.entity.Flat;
import com.my_housing.rental_backend.core.flat.repo.FlatRepository;
import com.my_housing.rental_backend.core.house.dto.HouseDtos;
import com.my_housing.rental_backend.core.house.entity.House;
import com.my_housing.rental_backend.core.house.repo.HouseRepository;
import com.my_housing.rental_backend.core.house.service.HouseService;
import com.my_housing.rental_backend.core.room.repo.RoomRepository;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.security.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HouseWithFlatsServiceTest {

    @Mock HouseRepository houseRepository;
    @Mock FlatRepository flatRepository;
    @Mock RoomRepository roomRepository;
    @Mock CurrentUser currentUser;
    @Mock User owner;

    private HouseService service;

    @BeforeEach
    void setUp() {
        service = new HouseService(houseRepository, flatRepository, roomRepository, currentUser);
        when(currentUser.require()).thenReturn(owner);
    }

    private Flat flat(long id, House house, String name) {
        return Flat.builder().id(id).house(house).name(name).build();
    }

    @Test
    void listWithFlats_owner_groupsFlatsUnderTheirHouseSortedById() {
        House greenView = House.builder().id(3L).name("Green View House").build();
        House maila = House.builder().id(2L).name("Maila House").build();
        when(currentUser.isSuperAdmin(owner)).thenReturn(false);
        // Deliberately shuffled: grouping + sorting must not depend on repository order.
        when(flatRepository.findAllByHouseOwnerWithHouse(owner)).thenReturn(List.of(
                flat(8L, greenView, "Flat 2"),
                flat(5L, maila, "Flat 2"),
                flat(6L, greenView, "flat 1"),
                flat(2L, maila, "flat 1"),
                flat(7L, greenView, "Flat 3"),
                flat(4L, maila, "2")));

        List<HouseDtos.HouseWithFlatsResponse> result = service.listWithFlats();

        assertThat(result).hasSize(2);

        // House 2 before house 3 (sorted by house id), flats sorted by flat id.
        assertThat(result.get(0).getId()).isEqualTo(2L);
        assertThat(result.get(0).getHouseName()).isEqualTo("Maila House");
        assertThat(result.get(0).getFlats()).extracting(HouseDtos.FlatRefResponse::getId)
                .containsExactly(2L, 4L, 5L);
        assertThat(result.get(0).getFlats()).extracting(HouseDtos.FlatRefResponse::getFlatName)
                .containsExactly("flat 1", "2", "Flat 2");

        assertThat(result.get(1).getId()).isEqualTo(3L);
        assertThat(result.get(1).getHouseName()).isEqualTo("Green View House");
        assertThat(result.get(1).getFlats()).extracting(HouseDtos.FlatRefResponse::getId)
                .containsExactly(6L, 7L, 8L);
        assertThat(result.get(1).getFlats()).extracting(HouseDtos.FlatRefResponse::getFlatName)
                .containsExactly("flat 1", "Flat 3", "Flat 2");
    }

    @Test
    void listWithFlats_superAdmin_seesAllFlatsGrouped() {
        House monu = House.builder().id(6L).name("Monu ko Ghar").build();
        when(currentUser.isSuperAdmin(owner)).thenReturn(true);
        when(flatRepository.findAll()).thenReturn(List.of(flat(9L, monu, "1")));

        List<HouseDtos.HouseWithFlatsResponse> result = service.listWithFlats();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getHouseName()).isEqualTo("Monu ko Ghar");
        assertThat(result.get(0).getFlats()).hasSize(1);
    }

    @Test
    void listWithFlats_noFlats_returnsEmptyList() {
        when(currentUser.isSuperAdmin(owner)).thenReturn(false);
        when(flatRepository.findAllByHouseOwnerWithHouse(owner)).thenReturn(List.of());

        assertThat(service.listWithFlats()).isEmpty();
    }
}
