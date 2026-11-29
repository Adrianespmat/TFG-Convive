package es.convive.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RegistrarPagoSolicitud(
        @NotNull(message = "El pagador es obligatorio") Long pagadorUsuarioId,
        @NotNull(message = "El receptor es obligatorio") Long receptorUsuarioId,
        @NotNull(message = "El importe es obligatorio")
        @DecimalMin(value = "0.01", message = "El importe debe ser mayor que cero")
        @Digits(integer = 10, fraction = 2, message = "El importe debe tener como máximo dos decimales")
        BigDecimal importe,
        @NotNull(message = "La fecha es obligatoria") LocalDate fecha
) { }
