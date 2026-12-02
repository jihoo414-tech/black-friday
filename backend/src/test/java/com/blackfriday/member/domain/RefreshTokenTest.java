package com.blackfriday.member.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class RefreshTokenTest {

	Instant issuedAt = Instant.parse("2026-11-28T00:00:00Z");
	RefreshToken token = RefreshToken.issue("hash", 1L, issuedAt);

	@Test
	void 발급하고_14일이_되기_직전까지는_쓸_수_있다() {
		Instant justBefore = issuedAt.plus(Duration.ofDays(14)).minusNanos(1);

		assertThat(token.isUsableAt(justBefore)).isTrue();
	}

	@Test
	void 발급하고_정확히_14일이_되면_쓸_수_없다() {
		Instant expiry = issuedAt.plus(Duration.ofDays(14));

		assertThat(token.isUsableAt(expiry)).isFalse();
	}
}
