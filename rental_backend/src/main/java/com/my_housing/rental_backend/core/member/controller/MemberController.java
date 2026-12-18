package com.my_housing.rental_backend.core.member.controller;

import com.my_housing.rental_backend.core.member.dto.MemberDtos;
import com.my_housing.rental_backend.core.member.service.MemberService;
import com.my_housing.rental_backend.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/me/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final CurrentUser currentUser;

    @GetMapping
    List<MemberDtos.MemberResponse> list() {
        return memberService.list(currentUser.require());
    }

    @PostMapping
    ResponseEntity<MemberDtos.MemberResponse> add(@Valid @RequestBody MemberDtos.MemberRequest req) {
        var created = memberService.add(currentUser.require(), req);
        return ResponseEntity.created(URI.create("/api/me/members/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    MemberDtos.MemberResponse update(@PathVariable Long id, @Valid @RequestBody MemberDtos.MemberRequest req) {
        return memberService.update(currentUser.require(), id, req);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> remove(@PathVariable Long id) {
        memberService.remove(currentUser.require(), id);
        return ResponseEntity.noContent().build();
    }
}
