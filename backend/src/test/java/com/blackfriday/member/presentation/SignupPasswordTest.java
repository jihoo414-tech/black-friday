package com.blackfriday.member.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import com.blackfriday.member.presentation.AuthController.SignupRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

class SignupPasswordTest {

	Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

	@Test
	void 영문_72바이트는_통과한다() {
		assertThat(isValid("a".repeat(72))).isTrue();
	}

	@Test
	void 영문_73바이트는_거절한다() {
		assertThat(isValid("a".repeat(73))).isFalse();
	}

	@Test
	void 한글_24자_72바이트는_통과한다() {
		assertThat(isValid("가".repeat(24))).isTrue();
	}

	@Test
	void 한글_25자_75바이트는_거절한다() {
		assertThat(isValid("가".repeat(25))).isFalse();
	}

	private boolean isValid(String password) {
		SignupRequest request = new SignupRequest("member@test.com", password);
		return validator.validateProperty(request, "password").isEmpty();
	}
}
