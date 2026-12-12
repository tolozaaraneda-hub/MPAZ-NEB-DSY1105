package cl.duoc.mpaz.actividades.repositorio;

import cl.duoc.mpaz.actividades.modelo.Actividad;
import cl.duoc.mpaz.actividades.modelo.Dificultad;
import cl.duoc.mpaz.actividades.modelo.EstadoActividad;
import cl.duoc.mpaz.actividades.modelo.Modulo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA del catalogo.
 * Spring Data genera la implementacion a partir del nombre de cada metodo.
 */
public interface ActividadRepositorio extends JpaRepository<Actividad, Long> {

    List<Actividad> findByModulo(Modulo modulo);

    List<Actividad> findByEstado(EstadoActividad estado);

    List<Actividad> findByModuloAndCursoRecomendadoAndDificultad(
            Modulo modulo, Integer cursoRecomendado, Dificultad dificultad);

    List<Actividad> findByModuloAndEstado(Modulo modulo, EstadoActividad estado);
}
