package com.blackfriday.member.application;

import com.blackfriday.global.web.BusinessException;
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

	@Transactional(readOnly = true)
	public MemberResult login(String email, String password) {
		Member member = memberRepository.findByEmail(email)
				.orElseThrow(() -> new BusinessException(MemberErrorCode.INVALID_CREDENTIALS));
		if (!passwordEncoder.matches(password, member.getPasswordHash())) {
			throw new BusinessException(MemberErrorCode.INVALID_CREDENTIALS);
		}
		return MemberResult.from(member);
	}
}
