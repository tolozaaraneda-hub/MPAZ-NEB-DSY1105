package cl.duoc.mpaz.resultados.repositorio;

import cl.duoc.mpaz.resultados.modelo.Asignacion;
import cl.duoc.mpaz.resultados.modelo.EstadoAsignacion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AsignacionRepositorio extends JpaRepository<Asignacion, Long> {

    Optional<Asignacion> findByCodigoTemporal(String codigoTemporal);

    boolean existsByCodigoTemporal(String codigoTemporal);

    List<Asignacion> findByEstudianteFicticio(String estudianteFicticio);

    List<Asignacion> findByEstado(EstadoAsignacion estado);
}
