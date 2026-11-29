package com.blackfriday;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 시각은 모두 이 Clock에서 읽는다. 테스트에서 서버 시각을 바꿀 수 있게 하기 위해서다. */
@Configuration(proxyBeanMethods = false)
class ClockConfig {

	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}
}
