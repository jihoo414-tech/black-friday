package com.blackfriday.member.presentation.dto;

import com.blackfriday.member.domain.Role;

public record LoginResponse(Long id, String email, Role role) {
}
