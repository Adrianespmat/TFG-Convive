package es.convive.backend.repository;

import es.convive.backend.entity.PagoLiquidacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PagoLiquidacionRepository extends JpaRepository<PagoLiquidacion, Long> {
    List<PagoLiquidacion> findAllByPisoIdOrderByFechaDescIdDesc(Long pisoId);

    @Query("select p from PagoLiquidacion p where p.piso.id = :pisoId "
            + "and (:desde is null or p.fecha >= :desde) "
            + "and (:hasta is null or p.fecha <= :hasta)")
    List<PagoLiquidacion> buscarPorPeriodo(@Param("pisoId") Long pisoId,
                                           @Param("desde") LocalDate desde,
                                           @Param("hasta") LocalDate hasta);
}
