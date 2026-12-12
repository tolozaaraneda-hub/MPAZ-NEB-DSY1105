package cl.duoc.mpaz.resultados.repositorio;

import cl.duoc.mpaz.resultados.modelo.Resultado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultadoRepositorio extends JpaRepository<Resultado, Long> {

    List<Resultado> findByAsignacionIdOrderByFechaRegistroAsc(Long asignacionId);

    long countByAsignacionIdAndCorrectaTrue(Long asignacionId);

    long countByAsignacionId(Long asignacionId);
}
