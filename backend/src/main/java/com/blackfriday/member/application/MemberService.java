package com.blackfriday.member.application;

import com.blackfriday.global.security.AccessTokenIssuer;
import com.blackfriday.global.web.BusinessException;
import com.blackfriday.global.web.CommonErrorCode;
import com.blackfriday.member.application.dto.LoginResult;
import com.blackfriday.member.application.dto.MemberResult;
import com.blackfriday.member.domain.Member;
import com.blackfriday.member.domain.MemberErrorCode;
import com.blackfriday.member.domain.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
@RequiredArgsConstructor
public class MemberService {

	private final MemberRepository memberRepository;
	private final PasswordEncoder passwordEncoder;
	private final Clock clock;
	private final AccessTokenIssuer accessTokenIssuer;
	private final RefreshTokenService refreshTokenService;

	@Transactional
	public MemberResult signup(String email, String password) {
		if (memberRepository.existsByEmail(email)) {
			throw new BusinessException(MemberErrorCode.DUPLICATE_EMAIL);
		}
		String passwordHash = passwordEncoder.encode(password);
		Member member = Member.customer(email, passwordHash, clock.instant());
		Member saved = memberRepository.save(member);
		return MemberResult.from(saved);
	}

	/** 자격을 확인하고 접근 토큰과 재발급 토큰을 함께 발급한다. */
	@Transactional
	public LoginResult login(String email, String password) {
		Member member = memberRepository.findByEmail(email)
				.orElseThrow(() -> new BusinessException(MemberErrorCode.INVALID_CREDENTIALS));
		if (!passwordEncoder.matches(password, member.getPasswordHash())) {
			throw new BusinessException(MemberErrorCode.INVALID_CREDENTIALS);
		}
		String accessToken = accessTokenIssuer.issue(member.getId(), member.getRole().name());
		String refreshToken = refreshTokenService.issue(member.getId());
		return new LoginResult(MemberResult.from(member), accessToken, refreshToken);
	}

	@Transactional(readOnly = true)
	public MemberResult getMember(Long memberId) {
		Member member = memberRepository.findById(memberId)
				.orElseThrow(() -> new BusinessException(CommonErrorCode.UNAUTHORIZED)); // 토큰은 유효하지만 회원이 없으면 다시 로그인하게 한다
		return MemberResult.from(member);
	}
}
