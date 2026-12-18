package com.my_housing.rental_backend.core.tenant.service;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.core.file.service.FileStorageService;
import com.my_housing.rental_backend.core.role.repo.RoleRepository;
import com.my_housing.rental_backend.core.tenancy.entity.Tenancy;
import com.my_housing.rental_backend.core.tenancy.repo.TenancyRepository;
import com.my_housing.rental_backend.core.tenant.dto.TenantDtos;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.core.userInfo.repo.UserRepository;
import com.my_housing.rental_backend.enums.RoleName;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Tenant login accounts, created by the owner with phone + email.
 * A generated password is returned once; the tenant must change it at first login.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TenantService {

    private static final Pattern PHONE = Pattern.compile("^\\+?\\d{7,15}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9._-]{2,49}$");
    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TenancyRepository tenancyRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;
    private final SecureRandom secureRandom = new SecureRandom();

    public record CreatedTenant(User user, String defaultPassword) {}

    public static String cleanPhone(String phone) {
        return phone == null ? "" : phone.replace(" ", "").replace("-", "");
    }

    public String makePassword() {
        StringBuilder sb = new StringBuilder(12);
        for (int i = 0; i < 12; i++) {
            sb.append(PASSWORD_CHARS.charAt(secureRandom.nextInt(PASSWORD_CHARS.length())));
        }
        return sb.toString();
    }

    /**
     * @param suppliedName the form's "username"/full-name field; used as the display name,
     *                     and as the login username only when it is a valid username.
     */
    @Transactional
    public CreatedTenant createTenant(String phoneRaw, String emailRaw, String suppliedName, MultipartFile image) {
        String phone = cleanPhone(phoneRaw);
        String email = emailRaw == null ? "" : emailRaw.trim().toLowerCase();
        if (!PHONE.matcher(phone).matches()) {
            throw new ConflictException("Enter a valid phone number using digits only.");
        }
        if (!EMAIL.matcher(email).matches()) {
            throw new ConflictException("Enter a valid email address.");
        }
        if (userRepository.existsByPhone(phone)) {
            throw new ConflictException("A tenant with this phone number already exists.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("A tenant with this email already exists.");
        }
        String login = uniqueLogin(suppliedName, email, phone);

        String citizenshipUrl = fileStorageService.storeImage(image, "citizenship");

        String defaultPassword = makePassword();
        User user = User.builder()
                .email(email)
                .username(login)
                .fullName(suppliedName == null || suppliedName.isBlank() ? null : suppliedName.trim())
                .password(passwordEncoder.encode(defaultPassword))
                .phone(phone)
                .passwordChangedAt(Instant.now())
                .mustChangePassword(true)
                .citizenshipCardUrl(citizenshipUrl)
                .build();
        user.addRole(roleRepository.findByName(RoleName.TENANT)
                .orElseThrow(() -> new IllegalStateException("TENANT role is missing - RoleSeeder did not run.")));
        User saved = userRepository.save(user);
        log.info("Tenant account created for {}", email);
        return new CreatedTenant(saved, defaultPassword);
    }

    private String uniqueLogin(String suppliedName, String email, String phone) {
        String candidate = null;
        if (suppliedName != null && USERNAME.matcher(suppliedName.trim()).matches()) {
            candidate = suppliedName.trim().toLowerCase();
        } else {
            String local = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
            local = local.replaceAll("[^a-z0-9._-]", "");
            candidate = local.length() >= 3 ? local : "tenant" + phone;
        }
        if (!userRepository.existsByUsername(candidate)) {
            return candidate;
        }
        String suffix = phone.length() >= 4 ? phone.substring(phone.length() - 4) : String.valueOf(secureRandom.nextInt(1000));
        String withSuffix = candidate + "." + suffix;
        return userRepository.existsByUsername(withSuffix) ? withSuffix + secureRandom.nextInt(10000) : withSuffix;
    }

    @Transactional(readOnly = true)
    public List<TenantDtos.TenantListItemResponse> listTenants() {
        return userRepository.findByRoleName(RoleName.TENANT).stream()
                .map(this::toListItem)
                .toList();
    }

    @Transactional(readOnly = true)
    public TenantDtos.TenantAccountResponse getTenant(Long id) {
        return toAccount(requireTenant(id));
    }

    @Transactional
    public void setActive(Long tenantId, boolean active) {
        User tenant = requireTenant(tenantId);
        tenant.setEnabled(active);
    }

    public User requireTenant(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tenant not found."));
        if (user.getRoles().stream().noneMatch(r -> r.getName() == RoleName.TENANT)) {
            throw new NotFoundException("Tenant not found.");
        }
        return user;
    }

    // ---------- mapping ----------

    public static TenantDtos.TenantAccountResponse toAccount(User u) {
        return new TenantDtos.TenantAccountResponse(u.getId(), u.getPhone(), u.getEmail(), u.getUsername(), u.getFullName(),
                u.getCitizenshipCardUrl(), u.getCitizenshipCardUrl(),
                u.isEnabled(), u.isMustChangePassword(),
                u.getDateOfBirth(), u.getAddress(), u.getOccupation(),
                u.getEmergencyName(), u.getEmergencyPhone(), u.getCitizenshipNumber());
    }

    public TenantDtos.TenantListItemResponse toListItem(User u) {
        List<TenantDtos.RoomRefResponse> rooms = tenancyRepository
                .findByTenantAndEndDateIsNullOrderByStartDateDescIdDesc(u).stream()
                .map(t -> new TenantDtos.RoomRefResponse(t.getRoom().getId(),
                        t.getRoom().getFlat().getHouse().getId(), t.getRoom().getName(),
                        t.getRoom().getFlat().getName(), t.getRoom().getFlat().getHouse().getName()))
                .toList();
        return new TenantDtos.TenantListItemResponse(u.getId(), u.getPhone(), u.getEmail(), u.getUsername(), u.getFullName(),
                u.getCitizenshipCardUrl(), u.getCitizenshipCardUrl(),
                u.isEnabled(), u.isMustChangePassword(),
                u.getDateOfBirth(), u.getAddress(), u.getOccupation(),
                u.getEmergencyName(), u.getEmergencyPhone(), u.getCitizenshipNumber(), rooms);
    }

    public List<Tenancy> activeTenancies(User tenant) {
        return tenancyRepository.findByTenantAndEndDateIsNullOrderByStartDateDescIdDesc(tenant);
    }
}
