package cl.duoc.mpaz.actividades.servicio;

import cl.duoc.mpaz.actividades.dto.ActividadRequest;
import cl.duoc.mpaz.actividades.excepcion.RecursoNoEncontradoException;
import cl.duoc.mpaz.actividades.modelo.Actividad;
import cl.duoc.mpaz.actividades.modelo.Dificultad;
import cl.duoc.mpaz.actividades.modelo.EstadoActividad;
import cl.duoc.mpaz.actividades.modelo.Modulo;
import cl.duoc.mpaz.actividades.repositorio.ActividadRepositorio;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Aqui vive la logica del catalogo. El controlador solo recibe la peticion HTTP
 * y delega en esta clase, que es la que decide y la que habla con el repositorio.
 */
@Service
public class ActividadServicio {

    private final ActividadRepositorio repositorio;

    public ActividadServicio(ActividadRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<Actividad> listar() {
        return repositorio.findAll();
    }

    /**
     * Filtro que usa la asistente de aula antes de asignar una actividad.
     *
     * Los tres parametros son opcionales. Cuando vienen los tres se usa la
     * consulta combinada que genera Spring Data; cuando viene solo una parte,
     * se consulta por modulo (o todo el catalogo) y se afinan curso y
     * dificultad sobre ese resultado, para no tener que declarar una consulta
     * distinta por cada combinacion posible.
     */
    @Transactional(readOnly = true)
    public List<Actividad> filtrar(Modulo modulo, Integer curso, Dificultad dificultad) {
        if (modulo != null && curso != null && dificultad != null) {
            return repositorio.findByModuloAndCursoRecomendadoAndDificultad(modulo, curso, dificultad);
        }

        List<Actividad> base = (modulo != null)
                ? repositorio.findByModulo(modulo)
                : repositorio.findAll();

        return base.stream()
                .filter(actividad -> curso == null
                        || Objects.equals(actividad.getCursoRecomendado(), curso))
                .filter(actividad -> dificultad == null
                        || actividad.getDificultad() == dificultad)
                .toList();
    }

    /** Solo las actividades que el docente ya autorizo. */
    @Transactional(readOnly = true)
    public List<Actividad> listarDisponibles(Modulo modulo) {
        if (modulo != null) {
            return repositorio.findByModuloAndEstado(modulo, EstadoActividad.DISPONIBLE);
        }
        return repositorio.findByEstado(EstadoActividad.DISPONIBLE);
    }

    @Transactional(readOnly = true)
    public Actividad buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la actividad con id " + id));
    }

    @Transactional
    public Actividad crear(ActividadRequest datos) {
        Actividad actividad = new Actividad();
        copiarDatos(datos, actividad);
        return repositorio.save(actividad);
    }

    @Transactional
    public Actividad actualizar(Long id, ActividadRequest datos) {
        Actividad actividad = buscarPorId(id);
        copiarDatos(datos, actividad);
        return repositorio.save(actividad);
    }

    /**
     * Cambia solo el estado. Lo usa el docente para activar o desactivar una
     * actividad sin tener que reenviar todo el formulario.
     */
    @Transactional
    public Actividad cambiarEstado(Long id, EstadoActividad nuevoEstado) {
        Actividad actividad = buscarPorId(id);
        actividad.setEstado(nuevoEstado);
        return repositorio.save(actividad);
    }

    @Transactional
    public void eliminar(Long id) {
        Actividad actividad = buscarPorId(id);
        repositorio.delete(actividad);
    }

    private void copiarDatos(ActividadRequest datos, Actividad actividad) {
        actividad.setNombre(datos.getNombre());
        actividad.setModulo(datos.getModulo());
        actividad.setCursoRecomendado(datos.getCursoRecomendado());
        actividad.setContenido(datos.getContenido());
        actividad.setObjetivoPedagogico(datos.getObjetivoPedagogico());
        actividad.setDificultad(datos.getDificultad());
        actividad.setInstrucciones(datos.getInstrucciones());
        actividad.setIntentosPermitidos(datos.getIntentosPermitidos());
        if (datos.getEstado() != null) {
            actividad.setEstado(datos.getEstado());
        }
        actividad.getPreguntas().clear();
        if (datos.getPreguntas() != null) {
            // Se limpia el id para que Hibernate inserte las preguntas como nuevas
            // y elimine las anteriores por orphanRemoval.
            datos.getPreguntas().forEach(pregunta -> pregunta.setId(null));
            actividad.getPreguntas().addAll(datos.getPreguntas());
        }
    }
}
