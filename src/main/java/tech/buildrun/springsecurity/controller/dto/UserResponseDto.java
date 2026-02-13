package tech.buildrun.springsecurity.controller.dto;

import java.util.UUID;

public record UserResponseDto(UUID userId, String username) {
}

