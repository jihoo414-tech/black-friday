package com.blackfriday.member.application;

import com.blackfriday.member.domain.Member;
import com.blackfriday.member.domain.MemberRepository;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberService {

	private final MemberRepository memberRepository;
	private final PasswordEncoder passwordEncoder;
	private final Clock clock;

	@Transactional
	public Member signup(String email, String password) {
		String passwordHash = passwordEncoder.encode(password);
		Member member = Member.customer(email, passwordHash, clock.instant());
		return memberRepository.save(member);
	}
}
