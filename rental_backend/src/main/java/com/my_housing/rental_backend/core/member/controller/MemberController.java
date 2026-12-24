package com.my_housing.rental_backend.core.member.controller;

import com.my_housing.rental_backend.config.response.MessageParameter;
import com.my_housing.rental_backend.core.member.dto.MemberDtos;
import com.my_housing.rental_backend.core.member.service.MemberService;
import com.my_housing.rental_backend.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/me/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;
    private final CurrentUser currentUser;

    @GetMapping
    @MessageParameter(message = "Members fetched successfully")
    List<MemberDtos.MemberResponse> list() {
        return memberService.list(currentUser.require());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @MessageParameter(message = "Member added successfully")
    MemberDtos.MemberResponse add(@Valid @RequestBody MemberDtos.MemberRequest req) {
        return memberService.add(currentUser.require(), req);
    }

    @PutMapping("/{id}")
    @MessageParameter(message = "Member updated successfully")
    MemberDtos.MemberResponse update(@PathVariable Long id, @Valid @RequestBody MemberDtos.MemberRequest req) {
        return memberService.update(currentUser.require(), id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(@PathVariable Long id) {
        memberService.remove(currentUser.require(), id);
    }
}
