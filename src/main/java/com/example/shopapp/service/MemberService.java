package com.example.shopapp.service;

import com.example.shopapp.domain.Member;
import com.example.shopapp.dto.MemberResponse;
import com.example.shopapp.exception.BusinessException;
import com.example.shopapp.exception.ErrorCode;
import com.example.shopapp.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    @Transactional(readOnly = true)
    public MemberResponse getMyInfo(Long loginMemberId) {
        Member member = memberRepository.findById(loginMemberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));
        return MemberResponse.from(member);
    }
}
