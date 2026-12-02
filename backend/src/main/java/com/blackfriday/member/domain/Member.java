package com.blackfriday.member.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Locale;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String email;

	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR) // Hibernate는 MySQL에서 enum 컬럼을 기대한다. V2는 VARCHAR라 맞춘다
	private Role role;

	private Instant createdAt;

	private Member(String email, String passwordHash, Role role, Instant createdAt) {
		this.email = email;
		this.passwordHash = passwordHash;
		this.role = role;
		this.createdAt = createdAt;
	}

	/** 가입은 언제나 고객이다. 운영자는 설정값으로만 만든다. */
	public static Member customer(String email, String passwordHash, Instant now) {
		return new Member(normalize(email), passwordHash, Role.CUSTOMER, now);
	}

	/** 운영자는 가입으로 만들 수 없고, 앱이 시작할 때 설정값으로 만든다. */
	public static Member operator(String email, String passwordHash, Instant now) {
		return new Member(normalize(email), passwordHash, Role.OPERATOR, now);
	}

	private static String normalize(String email) {
		return email.toLowerCase(Locale.ROOT); // 시스템 언어 설정(예: 터키어 I)에 따라 결과가 바뀌지 않게 한다
	}
}
