package com.example.shopapp.service;

import com.example.shopapp.auth.JwtProvider;
import com.example.shopapp.auth.LoginMemberResolver;
import com.example.shopapp.domain.Member;
import com.example.shopapp.dto.LoginRequest;
import com.example.shopapp.dto.LoginResponse;
import com.example.shopapp.dto.MemberResponse;
import com.example.shopapp.dto.SignupRequest;
import com.example.shopapp.exception.BusinessException;
import com.example.shopapp.exception.ErrorCode;
import com.example.shopapp.repository.MemberRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final MemberRepository memberRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Transactional
    public MemberResponse signup(SignupRequest request) {
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        Member member = Member.create(request.getEmail(), encodedPassword, request.getNickname());
        Member savedMember = memberRepository.save(member);

        return MemberResponse.from(savedMember);
    }

    @Transactional(readOnly = true)
    public MemberResponse sessionLogin(LoginRequest request, HttpSession session) {
        Member member = authenticate(request);
        session.setAttribute(LoginMemberResolver.SESSION_KEY, member.getId());
        return MemberResponse.from(member);
    }

    @Transactional(readOnly = true)
    public LoginResponse jwtLogin(LoginRequest request) {
        Member member = authenticate(request);
        String accessToken = jwtProvider.createToken(member.getId());
        return new LoginResponse(accessToken, "Bearer", member.getId(), member.getNickname());
    }

    private Member authenticate(LoginRequest request) {
        Member member = memberRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException(ErrorCode.LOGIN_FAILED));

        if (!passwordEncoder.matches(request.getPassword(), member.getPassword())) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }

        return member;
    }
}
