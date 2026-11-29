package com.blackfriday.global.clock;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** 시각은 모두 이 Clock에서 읽는다. test 프로필에서만 시각을 바꿀 수 있는 Clock으로 바뀐다. */
@Configuration(proxyBeanMethods = false)
class ClockConfig {

	@Bean
	@Profile("!test")
	Clock clock() {
		return Clock.systemUTC();
	}

	@Bean
	@Profile("test")
	SettableClock settableClock() {
		return new SettableClock();
	}
}
