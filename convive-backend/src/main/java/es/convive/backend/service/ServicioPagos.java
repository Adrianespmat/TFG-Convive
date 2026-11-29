package es.convive.backend.service;

import es.convive.backend.dto.PagoRegistradoRespuesta;
import es.convive.backend.dto.RegistrarPagoSolicitud;
import es.convive.backend.entity.Membresia;
import es.convive.backend.entity.PagoLiquidacion;
import es.convive.backend.entity.Usuario;
import es.convive.backend.exception.AccesoDenegadoException;
import es.convive.backend.exception.DatosGastoException;
import es.convive.backend.exception.RecursoNoEncontradoException;
import es.convive.backend.repository.MembresiaRepository;
import es.convive.backend.repository.PagoLiquidacionRepository;
import es.convive.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.List;

@Service
public class ServicioPagos {
    private final PagoLiquidacionRepository pagoRepository;
    private final MembresiaRepository membresiaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ServicioPisos servicioPisos;

    public ServicioPagos(PagoLiquidacionRepository pagoRepository, MembresiaRepository membresiaRepository,
                         UsuarioRepository usuarioRepository, ServicioPisos servicioPisos) {
        this.pagoRepository = pagoRepository;
        this.membresiaRepository = membresiaRepository;
        this.usuarioRepository = usuarioRepository;
        this.servicioPisos = servicioPisos;
    }

    @Transactional
    public PagoRegistradoRespuesta registrar(Long usuarioId, RegistrarPagoSolicitud solicitud) {
        Membresia membresia = servicioPisos.obtenerMembresiaActiva(usuarioId);
        Long pagadorId = solicitud.pagadorUsuarioId();
        Long receptorId = solicitud.receptorUsuarioId();
        if (pagadorId.equals(receptorId)) {
            throw new DatosGastoException("El pagador y el receptor deben ser usuarios distintos");
        }
        if (!usuarioId.equals(pagadorId) && !usuarioId.equals(receptorId)) {
            throw new AccesoDenegadoException("Solo puedes registrar pagos que hayas hecho o recibido");
        }
        Long pisoId = membresia.getPiso().getId();
        Usuario pagador = obtenerUsuarioDelPiso(pisoId, pagadorId);
        Usuario receptor = obtenerUsuarioDelPiso(pisoId, receptorId);
        PagoLiquidacion pago = new PagoLiquidacion(membresia.getPiso(), pagador, receptor,
                solicitud.importe().setScale(2, RoundingMode.UNNECESSARY), solicitud.fecha());
        return PagoRegistradoRespuesta.desde(pagoRepository.save(pago));
    }

    @Transactional(readOnly = true)
    public List<PagoRegistradoRespuesta> listar(Long usuarioId) {
        Membresia membresia = servicioPisos.obtenerMembresiaActiva(usuarioId);
        return pagoRepository.findAllByPisoIdOrderByFechaDescIdDesc(membresia.getPiso().getId())
                .stream().map(PagoRegistradoRespuesta::desde).toList();
    }

    // Se admiten antiguos integrantes para poder saldar deudas pendientes tras una baja
    private Usuario obtenerUsuarioDelPiso(Long pisoId, Long usuarioId) {
        if (!membresiaRepository.existsByPisoIdAndUsuarioId(pisoId, usuarioId)) {
            throw new DatosGastoException("El pagador y el receptor deben pertenecer al piso");
        }
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("El usuario no existe"));
    }
}
