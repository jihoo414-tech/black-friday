package com.blackfriday.global.clock;

import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 서버 시각을 정하는 API. test 프로필에서만 등록되므로 운영에서는 404다. */
@Profile("test")
@RestController
@RequestMapping("/api/test/clock")
@RequiredArgsConstructor
class TestClockController {

	private final SettableClock clock;

	@PutMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void fix(@RequestBody FixRequest request) {
		clock.fixAt(request.now());
	}

	@DeleteMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void reset() {
		clock.reset();
	}

	record FixRequest(Instant now) {
	}
}
