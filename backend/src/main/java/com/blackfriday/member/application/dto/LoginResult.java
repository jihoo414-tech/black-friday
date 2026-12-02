package com.blackfriday.member.application.dto;

/** 로그인 결과. 토큰은 원문이라 응답 본문에 싣지 않고 쿠키로만 보낸다. */
public record LoginResult(MemberResult member, String accessToken, String refreshToken) {
}
