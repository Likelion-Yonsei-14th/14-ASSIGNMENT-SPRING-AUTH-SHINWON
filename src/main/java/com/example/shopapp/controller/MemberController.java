package com.example.shopapp.controller;

import com.example.shopapp.auth.LoginMemberResolver;
import com.example.shopapp.dto.MemberResponse;
import com.example.shopapp.service.MemberService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;
    private final LoginMemberResolver loginMemberResolver;

    @GetMapping("/me")
    public ResponseEntity<MemberResponse> getMyInfo(
            HttpSession session,
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        Long loginMemberId = loginMemberResolver.resolve(session, authorizationHeader);
        return ResponseEntity.ok(memberService.getMyInfo(loginMemberId));
    }
}
