package com.banco.api.repository;

import com.banco.api.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByCuentaIdOrderByFechaAsc(Long cuentaId);

    boolean existsByCuentaId(Long cuentaId);

    /** Para el reporte: movimientos de un cliente entre dos fechas. */
    List<Movimiento> findByCuentaClienteIdAndFechaBetweenOrderByFechaAsc(
            Long clienteId, LocalDateTime desde, LocalDateTime hasta);
}
