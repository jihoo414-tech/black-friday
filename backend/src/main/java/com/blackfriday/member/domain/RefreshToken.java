package com.blackfriday.member.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Duration;
import java.time.Instant;

/** 재발급 토큰 (ADR-011). 원문은 쿠키에만 있고, DB에는 SHA-256 해시만 둔다. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {

	public static final Duration TTL = Duration.ofDays(14);

	@Id
	@JdbcTypeCode(SqlTypes.CHAR) // V2는 CHAR(64)다. Hibernate는 String을 VARCHAR로 기대한다
	private String tokenHash;

	private Long memberId;

	private Instant expiresAt;

	private RefreshToken(String tokenHash, Long memberId, Instant expiresAt) {
		this.tokenHash = tokenHash;
		this.memberId = memberId;
		this.expiresAt = expiresAt;
	}

	public static RefreshToken issue(String tokenHash, Long memberId, Instant now) {
		return new RefreshToken(tokenHash, memberId, now.plus(TTL));
	}

	public boolean isUsableAt(Instant now) {
		return expiresAt.isAfter(now);
	}
}
