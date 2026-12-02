package com.blackfriday.member.application;

import com.blackfriday.global.security.AccessTokenIssuer;
import com.blackfriday.global.web.BusinessException;
import com.blackfriday.member.domain.Member;
import com.blackfriday.member.domain.MemberErrorCode;
import com.blackfriday.member.domain.MemberRepository;
import com.blackfriday.member.domain.RefreshToken;
import com.blackfriday.member.domain.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

	private static final SecureRandom RANDOM = new SecureRandom();

	private final RefreshTokenRepository refreshTokenRepository;
	private final MemberRepository memberRepository;
	private final AccessTokenIssuer accessTokenIssuer;
	private final Clock clock;

	/** 새 재발급 토큰을 저장하고 원문을 돌려준다. 원문은 이때 한 번만 알 수 있다. */
	@Transactional
	public String issue(Long memberId) {
		byte[] bytes = new byte[32];
		RANDOM.nextBytes(bytes);
		String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		refreshTokenRepository.save(RefreshToken.issue(hash(token), memberId, clock.instant()));
		return token;
	}

	/** 저장된 재발급 토큰이 아직 쓸 수 있으면 새 접근 토큰을 돌려준다. 없음, 모름, 만료는 구분하지 않는다. */
	@Transactional(readOnly = true)
	public String reissueAccessToken(String token) {
		if (token == null) {
			throw new BusinessException(MemberErrorCode.INVALID_REFRESH_TOKEN);
		}
		Instant now = clock.instant();
		RefreshToken refreshToken = refreshTokenRepository.findById(hash(token))
				.filter(saved -> saved.isUsableAt(now))
				.orElseThrow(() -> new BusinessException(MemberErrorCode.INVALID_REFRESH_TOKEN));
		Member member = memberRepository.findById(refreshToken.getMemberId())
				.orElseThrow(() -> new BusinessException(MemberErrorCode.INVALID_REFRESH_TOKEN));
		return accessTokenIssuer.issue(member.getId(), member.getRole().name());
	}

	/** 재발급 토큰을 지워 더는 재발급되지 않게 한다. 없거나 모르는 토큰이어도 실패하지 않는다. */
	@Transactional
	public void revoke(String token) {
		if (token == null) {
			return;
		}
		refreshTokenRepository.deleteById(hash(token));
	}

	private static String hash(String token) {
		try {
			byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("모든 JVM은 SHA-256을 지원해야 한다", e);
		}
	}
}
