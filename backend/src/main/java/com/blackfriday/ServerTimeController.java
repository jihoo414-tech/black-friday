package com.blackfriday;

import java.time.Clock;
import java.time.Instant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ServerTimeController {

	private final Clock clock;

	ServerTimeController(Clock clock) {
		this.clock = clock;
	}

	@GetMapping("/api/server-time")
	ServerTime serverTime() {
		return new ServerTime(clock.instant());
	}

	record ServerTime(Instant now) {
	}
}
