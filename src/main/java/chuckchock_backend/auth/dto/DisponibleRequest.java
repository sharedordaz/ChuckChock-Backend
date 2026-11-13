package chuckchock_backend.dto;

import jakarta.validation.constraints.NotNull;

public record DisponibleRequest(@NotNull Boolean disponible) {}
