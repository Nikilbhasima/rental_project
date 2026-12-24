package com.my_housing.rental_backend;

import com.my_housing.rental_backend.config.response.CustomMessageSource;
import com.my_housing.rental_backend.config.response.MyResponseInterceptor;
import com.my_housing.rental_backend.core.file.service.FileStorageService;
import com.my_housing.rental_backend.core.role.repo.RoleRepository;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.core.tenant.service.TenantService;
import com.my_housing.rental_backend.core.user.controller.UserController;
import com.my_housing.rental_backend.core.user.dto.UserRequestDto;
import com.my_housing.rental_backend.core.user.service.UserService;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.core.userInfo.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies the exact form-data shape sent by oid_frontend's {@code registerTenant()}
 * ({@code oid_frontend/src/features/tenants/tenantApi.ts}): one multipart form with
 * plain fields {@code phone}/{@code username}/{@code email} plus the {@code image}
 * file field, and that the returned image path is absolute (app.base-url prefixed).
 */
class UserControllerTest {

    private UserService userService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);

        // Real TenantService mapping, with FileStorageService stubbed to prefix
        // app.base-url the way the real one does (http://localhost:8081).
        FileStorageService fileStorageService = mock(FileStorageService.class);
        when(fileStorageService.toAbsoluteUrl(any())).thenAnswer(inv -> {
            String stored = inv.getArgument(0);
            return stored == null ? null : "http://localhost:8081" + stored;
        });
        TenantService tenantService = new TenantService(
                mock(UserRepository.class), mock(RoleRepository.class), mock(TenancyRepository.class),
                mock(PasswordEncoder.class), fileStorageService);

        // Register MyResponseInterceptor explicitly so the {message, data}
        // envelope from @MessageParameter is exercised, like in the real app.
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService, tenantService))
                .setControllerAdvice(new MyResponseInterceptor(new CustomMessageSource()))
                .build();
    }

    @Test
    void registerClient_bindsPlainFormFieldsAndCitizenshipPhoto() throws Exception {
        User saved = User.builder()
                .id(7L)
                .phone("9800000000")
                .email("ram@example.com")
                .username("ram")
                .fullName("Ram Bahadur")
                .password("bcrypt(password)")
                .citizenshipCardUrl("/uploads/citizenship/123_ab12cd34.jpg")
                .mustChangePassword(true)
                .build();
        when(userService.registerTenant(any()))
                .thenReturn(new TenantService.CreatedTenant(saved, "password"));

        mockMvc.perform(multipart("/user/register-client")
                        .param("phone", "9800000000")
                        .param("username", "Ram Bahadur")
                        .param("email", "ram@example.com")
                        .file(new MockMultipartFile("image", "citizenship.jpg",
                                MediaType.IMAGE_JPEG_VALUE, new byte[]{1, 2, 3})))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Tenant added successfully"))
                .andExpect(jsonPath("$.data.defaultPassword").value("password"))
                .andExpect(jsonPath("$.data.tenant.id").value(7))
                .andExpect(jsonPath("$.data.tenant.phone").value("9800000000"))
                .andExpect(jsonPath("$.data.tenant.citizenshipCardUrl").value("http://localhost:8081/uploads/citizenship/123_ab12cd34.jpg"))
                .andExpect(jsonPath("$.data.tenant.image").value("http://localhost:8081/uploads/citizenship/123_ab12cd34.jpg"))
                .andExpect(jsonPath("$.data.tenant.mustChangePassword").value(true));

        ArgumentCaptor<UserRequestDto> captor = ArgumentCaptor.forClass(UserRequestDto.class);
        verify(userService).registerTenant(captor.capture());
        UserRequestDto dto = captor.getValue();
        assertThat(dto.getPhone()).isEqualTo("9800000000");
        assertThat(dto.getUsername()).isEqualTo("Ram Bahadur");
        assertThat(dto.getEmail()).isEqualTo("ram@example.com");
        assertThat(dto.getImage()).isNotNull();
        assertThat(dto.getImage().getOriginalFilename()).isEqualTo("citizenship.jpg");
    }

    @Test
    void register_bindsPlainFormFields() throws Exception {
        User saved = User.builder()
                .id(8L)
                .phone("9800000001")
                .email("sita@example.com")
                .username("sita")
                .password("bcrypt(password)")
                .build();
        when(userService.registerTenant(any()))
                .thenReturn(new TenantService.CreatedTenant(saved, "password"));

        mockMvc.perform(multipart("/user/register")
                        .param("phone", "9800000001")
                        .param("email", "sita@example.com")
                        .param("username", "Sita Karki")
                        .file(new MockMultipartFile("image", "citizenship.png",
                                MediaType.IMAGE_PNG_VALUE, new byte[]{4, 5, 6})))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Tenant added successfully"))
                .andExpect(jsonPath("$.data.defaultPassword").value("password"));

        ArgumentCaptor<UserRequestDto> captor = ArgumentCaptor.forClass(UserRequestDto.class);
        verify(userService).registerTenant(captor.capture());
        assertThat(captor.getValue().getPhone()).isEqualTo("9800000001");
        assertThat(captor.getValue().getUsername()).isEqualTo("Sita Karki");
        assertThat(captor.getValue().getImage().getOriginalFilename()).isEqualTo("citizenship.png");
    }
}
