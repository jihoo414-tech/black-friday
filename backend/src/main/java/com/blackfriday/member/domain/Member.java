package com.blackfriday.member.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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
		return new Member(email, passwordHash, Role.CUSTOMER, now);
	}
}
