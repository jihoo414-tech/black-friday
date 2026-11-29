package com.blackfriday.global.clock;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** test 프로필 전용. 정한 시각에 멈춰 있고, 되돌리면 실제 시각을 따른다. */
class SettableClock extends Clock {

	private volatile Clock delegate = Clock.systemUTC();

	void fixAt(Instant now) {
		delegate = Clock.fixed(now, ZoneOffset.UTC);
	}

	void reset() {
		delegate = Clock.systemUTC();
	}

	@Override
	public Instant instant() {
		return delegate.instant();
	}

	@Override
	public ZoneId getZone() {
		return delegate.getZone();
	}

	@Override
	public Clock withZone(ZoneId zone) {
		return delegate.withZone(zone);
	}
}