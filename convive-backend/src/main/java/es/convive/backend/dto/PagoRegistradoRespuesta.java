package es.convive.backend.dto;

import es.convive.backend.entity.PagoLiquidacion;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoRegistradoRespuesta(
        Long id,
        Long pagadorUsuarioId,
        String pagadorNombre,
        Long receptorUsuarioId,
        String receptorNombre,
        BigDecimal importe,
        LocalDate fecha
) {
    public static PagoRegistradoRespuesta desde(PagoLiquidacion pago) {
        return new PagoRegistradoRespuesta(pago.getId(),
                pago.getPagador().getId(), pago.getPagador().getNombre(),
                pago.getReceptor().getId(), pago.getReceptor().getNombre(),
                pago.getImporte(), pago.getFecha());
    }
}
