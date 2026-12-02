package com.blackfriday.global.web;

import org.springframework.http.HttpStatus;

/** 각 모듈은 이 인터페이스를 구현한 자기 enum으로 에러 코드를 가진다. */
public interface ErrorCode {

	HttpStatus status();

	/** 프론트엔드가 분기에 쓰는 값. 한 번 정하면 바꾸지 않는다. */
	String code();

	/** 사용자에게 그대로 보여도 되는 문장. 내부 사정을 담지 않는다. */
	String message();
}
