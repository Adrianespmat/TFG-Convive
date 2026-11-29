package es.convive.backend.controller;

import es.convive.backend.dto.PagoRegistradoRespuesta;
import es.convive.backend.dto.RegistrarPagoSolicitud;
import es.convive.backend.security.DetallesUsuario;
import es.convive.backend.service.ServicioPagos;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/liquidaciones")
public class ControladorPagos {
    private final ServicioPagos servicioPagos;

    public ControladorPagos(ServicioPagos servicioPagos) {
        this.servicioPagos = servicioPagos;
    }

    @PostMapping
    public ResponseEntity<PagoRegistradoRespuesta> registrar(@Valid @RequestBody RegistrarPagoSolicitud solicitud,
                                                             Authentication autenticacion) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(servicioPagos.registrar(usuarioId(autenticacion), solicitud));
    }

    @GetMapping
    public List<PagoRegistradoRespuesta> listar(Authentication autenticacion) {
        return servicioPagos.listar(usuarioId(autenticacion));
    }

    private Long usuarioId(Authentication autenticacion) {
        return ((DetallesUsuario) autenticacion.getPrincipal()).getUsuario().getId();
    }
}
