package com.blackfriday.member.application;

import com.blackfriday.member.domain.Member;
import com.blackfriday.member.domain.MemberRepository;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 앱이 시작할 때 설정값의 운영자 계정이 없으면 만든다. 이미 있으면 비밀번호도 바꾸지 않는다. */
@Component
class OperatorAccountInitializer implements ApplicationRunner {

	private final MemberRepository memberRepository;
	private final PasswordEncoder passwordEncoder;
	private final Clock clock;
	private final String email;
	private final String password;

	OperatorAccountInitializer(MemberRepository memberRepository, PasswordEncoder passwordEncoder, Clock clock,
			@Value("${blackfriday.operator.email}") String email,
			@Value("${blackfriday.operator.password}") String password) {
		this.memberRepository = memberRepository;
		this.passwordEncoder = passwordEncoder;
		this.clock = clock;
		this.email = email;
		this.password = password;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (memberRepository.existsByEmail(email)) {
			return;
		}
		String passwordHash = passwordEncoder.encode(password);
		Member operator = Member.operator(email, passwordHash, clock.instant());
		memberRepository.save(operator);
	}
}
