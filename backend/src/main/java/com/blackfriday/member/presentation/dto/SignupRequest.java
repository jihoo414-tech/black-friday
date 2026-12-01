package com.blackfriday.member.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SignupRequest(@NotBlank @Email String email, @NotNull @Size(min = 8) @MaxBytes(72) String password) {
}
