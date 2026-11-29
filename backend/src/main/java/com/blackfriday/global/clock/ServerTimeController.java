package com.blackfriday.global.clock;

import java.time.Clock;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class ServerTimeController {

	private final Clock clock;

	@GetMapping("/api/server-time")
	ServerTime serverTime() {
		return new ServerTime(clock.instant());
	}

	record ServerTime(Instant now) {
	}
}
