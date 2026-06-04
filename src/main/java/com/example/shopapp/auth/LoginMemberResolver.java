package com.example.shopapp.auth;

import com.example.shopapp.exception.BusinessException;
import com.example.shopapp.exception.ErrorCode;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoginMemberResolver {

    public static final String SESSION_KEY = "LOGIN_MEMBER_ID";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtProvider jwtProvider;

    public Long resolve(HttpSession session, String authorizationHeader) {
        Long sessionMemberId = (Long) session.getAttribute(SESSION_KEY);
        if (sessionMemberId != null) {
            return sessionMemberId;
        }

        if (authorizationHeader != null && authorizationHeader.startsWith(BEARER_PREFIX)) {
            String token = authorizationHeader.substring(BEARER_PREFIX.length());
            return jwtProvider.getMemberId(token);
        }

        throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }
}
