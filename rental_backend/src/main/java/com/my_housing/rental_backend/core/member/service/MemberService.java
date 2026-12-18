package com.my_housing.rental_backend.core.member.service;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.core.member.dto.MemberDtos;
import com.my_housing.rental_backend.core.member.entity.Member;
import com.my_housing.rental_backend.core.member.repo.MemberRepository;
import com.my_housing.rental_backend.core.tenant.service.TenantService;
import com.my_housing.rental_backend.core.userInfo.entity.User;
import com.my_housing.rental_backend.enums.MemberType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

/** Members of a tenant's household, managed by the tenant. Rules ported from the frontend mock. */
@Service
@RequiredArgsConstructor
public class MemberService {

    static final int MAX_MEMBERS = 15;
    private static final Pattern PHONE = Pattern.compile("^\\+?\\d{7,15}$");

    private final MemberRepository memberRepository;
    private final Clock clock;

    private record Clean(String fullName, MemberType type, String relationship, String phone, LocalDate dateOfBirth, String occupation) {}

    private Clean clean(MemberDtos.MemberRequest req) {
        String fullName = req.fullName() == null ? "" : req.fullName().trim();
        if (fullName.isBlank()) throw new ConflictException("Enter the member's name.");
        if (req.type() == null) throw new ConflictException("Choose family member or friend.");
        String phone = TenantService.cleanPhone(req.phone());
        if (!phone.isBlank() && !PHONE.matcher(phone).matches()) {
            throw new ConflictException("Enter a valid phone number, or leave it empty.");
        }
        if (req.dateOfBirth() != null && req.dateOfBirth().isAfter(LocalDate.now(clock))) {
            throw new ConflictException("Enter a valid date of birth, or leave it empty.");
        }
        return new Clean(fullName, req.type(),
                req.relationship() == null ? null : req.relationship().trim(),
                phone.isBlank() ? null : phone,
                req.dateOfBirth(),
                req.occupation() == null || req.occupation().isBlank() ? null : req.occupation().trim());
    }

    private void assertNotDuplicate(User tenant, Clean clean, Long ignoreId) {
        boolean duplicate = ignoreId == null
                ? memberRepository.existsByTenantAndTypeAndFullNameIgnoreCase(tenant, clean.type(), clean.fullName())
                : memberRepository.existsByTenantAndTypeAndFullNameIgnoreCaseAndIdNot(tenant, clean.type(), clean.fullName(), ignoreId);
        if (duplicate) {
            throw new ConflictException("You have already added " + clean.fullName() + ".");
        }
    }

    @Transactional(readOnly = true)
    public List<MemberDtos.MemberResponse> list(User tenant) {
        return memberRepository.findByTenantOrderByIdAsc(tenant).stream().map(MemberService::toResponse).toList();
    }

    @Transactional
    public MemberDtos.MemberResponse add(User tenant, MemberDtos.MemberRequest req) {
        Clean clean = clean(req);
        if (memberRepository.countByTenant(tenant) >= MAX_MEMBERS) {
            throw new ConflictException("You can add up to " + MAX_MEMBERS + " members. Remove one first.");
        }
        assertNotDuplicate(tenant, clean, null);
        Member saved = memberRepository.save(Member.builder()
                .tenant(tenant).fullName(clean.fullName()).type(clean.type()).relationship(clean.relationship())
                .phone(clean.phone()).dateOfBirth(clean.dateOfBirth()).occupation(clean.occupation()).build());
        return toResponse(saved);
    }

    @Transactional
    public MemberDtos.MemberResponse update(User tenant, Long memberId, MemberDtos.MemberRequest req) {
        Member member = memberRepository.findByIdAndTenant(memberId, tenant)
                .orElseThrow(() -> new NotFoundException("This member no longer exists."));
        Clean clean = clean(req);
        assertNotDuplicate(tenant, clean, memberId);
        member.setFullName(clean.fullName());
        member.setType(clean.type());
        member.setRelationship(clean.relationship());
        member.setPhone(clean.phone());
        member.setDateOfBirth(clean.dateOfBirth());
        member.setOccupation(clean.occupation());
        return toResponse(member);
    }

    @Transactional
    public void remove(User tenant, Long memberId) {
        Member member = memberRepository.findByIdAndTenant(memberId, tenant)
                .orElseThrow(() -> new NotFoundException("This member was already removed."));
        memberRepository.delete(member);
    }

    public static MemberDtos.MemberResponse toResponse(Member m) {
        return new MemberDtos.MemberResponse(m.getId(), m.getTenant().getId(), m.getFullName(), m.getType(),
                m.getRelationship(), m.getPhone(), m.getDateOfBirth(), m.getOccupation());
    }
}
