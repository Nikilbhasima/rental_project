package com.my_housing.rental_backend;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.core.file.service.FileStorageService;
import com.my_housing.rental_backend.core.role.entity.Role;
import com.my_housing.rental_backend.core.role.repo.RoleRepository;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.core.tenant.service.TenantService;
import com.my_housing.rental_backend.core.userInfo.repo.UserRepository;
import com.my_housing.rental_backend.enums.RoleName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantServiceTest {

    @Mock UserRepository userRepository;
    @Mock RoleRepository roleRepository;
    @Mock TenancyRepository tenancyRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock FileStorageService fileStorageService;

    private TenantService service;

    @BeforeEach
    void setUp() {
        service = new TenantService(userRepository, roleRepository, tenancyRepository,
                passwordEncoder, fileStorageService);
    }

    @Test
    void createTenant_assignsDefaultPasswordAndStoresCitizenshipPhoto() {
        MultipartFile citizenshipCard = new MockMultipartFile(
                "image", "citizenship.jpg", "image/jpeg", new byte[]{1, 2, 3});
        Role tenantRole = Role.builder().id(3L).name(RoleName.TENANT).build();

        when(userRepository.existsByPhone("9800000000")).thenReturn(false);
        when(userRepository.existsByEmail("ram@example.com")).thenReturn(false);
        when(userRepository.existsByUsername("ram")).thenReturn(false);
        when(fileStorageService.storeImage(citizenshipCard, "citizenship"))
                .thenReturn("/uploads/citizenship/123_ab12cd34.jpg");
        when(passwordEncoder.encode("password")).thenReturn("bcrypt(password)");
        when(roleRepository.findByName(RoleName.TENANT)).thenReturn(Optional.of(tenantRole));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var created = service.createTenant("98000 00000", " Ram@Example.com ", "ram", citizenshipCard);

        assertThat(created.defaultPassword()).isEqualTo("password");
        assertThat(TenantService.DEFAULT_PASSWORD).isEqualTo("password");
        assertThat(service.makePassword()).isEqualTo("password");

        var tenant = created.user();
        assertThat(tenant.getPassword()).isEqualTo("bcrypt(password)");
        assertThat(tenant.getPhone()).isEqualTo("9800000000");
        assertThat(tenant.getEmail()).isEqualTo("ram@example.com");
        assertThat(tenant.getUsername()).isEqualTo("ram");
        assertThat(tenant.isMustChangePassword()).isTrue();
        assertThat(tenant.isEnabled()).isTrue();
        assertThat(tenant.getCitizenshipCardUrl()).isEqualTo("/uploads/citizenship/123_ab12cd34.jpg");
        assertThat(tenant.getRoles()).extracting(Role::getName).containsExactly(RoleName.TENANT);
        verify(fileStorageService).storeImage(eq(citizenshipCard), eq("citizenship"));
    }

    @Test
    void createTenant_withoutPhotoStoresNoCitizenshipCard() {
        when(userRepository.existsByPhone("9800000000")).thenReturn(false);
        when(userRepository.existsByEmail("ra@example.com")).thenReturn(false);
        when(userRepository.existsByUsername("tenant9800000000")).thenReturn(false);
        when(fileStorageService.storeImage(any(), eq("citizenship"))).thenReturn(null);
        when(passwordEncoder.encode("password")).thenReturn("bcrypt(password)");
        when(roleRepository.findByName(RoleName.TENANT))
                .thenReturn(Optional.of(Role.builder().name(RoleName.TENANT).build()));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // No supplied name and a too-short email local part -> login falls back to "tenant" + phone.
        var created = service.createTenant("9800000000", "ra@example.com", "", null);

        assertThat(created.defaultPassword()).isEqualTo("password");
        assertThat(created.user().getCitizenshipCardUrl()).isNull();
        assertThat(created.user().getUsername()).isEqualTo("tenant9800000000");
    }

    @Test
    void createTenant_rejectsDuplicatePhoneBeforeStoringPhoto() {
        when(userRepository.existsByPhone("9800000000")).thenReturn(true);

        assertThatThrownBy(() -> service.createTenant("9800000000", "ram@example.com", "ram", null))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("phone number already exists");
        verify(fileStorageService, never()).storeImage(any(), any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void createTenant_rejectsInvalidPhoneAndEmail() {
        assertThatThrownBy(() -> service.createTenant("123", "ram@example.com", "ram", null))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("valid phone number");
        assertThatThrownBy(() -> service.createTenant("9800000000", "not-an-email", "ram", null))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("valid email");
        verify(userRepository, never()).save(any());
    }
}
