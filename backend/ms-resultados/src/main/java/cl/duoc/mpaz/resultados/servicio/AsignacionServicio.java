package cl.duoc.mpaz.resultados.servicio;

import cl.duoc.mpaz.resultados.dto.AsignacionRequest;
import cl.duoc.mpaz.resultados.excepcion.RecursoNoEncontradoException;
import cl.duoc.mpaz.resultados.modelo.Asignacion;
import cl.duoc.mpaz.resultados.modelo.EstadoAsignacion;
import cl.duoc.mpaz.resultados.repositorio.AsignacionRepositorio;
import java.security.SecureRandom;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica de las asignaciones supervisadas.
 * La asistente de aula crea la asignacion y el sistema devuelve un codigo
 * temporal de 4 digitos que el estudiante escribe para entrar a su sesion.
 */
@Service
public class AsignacionServicio {

    private static final int INTENTOS_MAXIMOS_GENERACION = 50;

    private final AsignacionRepositorio repositorio;
    private final SecureRandom aleatorio = new SecureRandom();

    public AsignacionServicio(AsignacionRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<Asignacion> listar() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public Asignacion buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la asignacion con id " + id));
    }

    /**
     * Lo llama el estudiante al ingresar su codigo.
     * Si la asignacion estaba pendiente pasa a EN_DESARROLLO, porque recien ahi
     * el estudiante empezo a trabajar.
     */
    @Transactional
    public Asignacion buscarPorCodigo(String codigo) {
        Asignacion asignacion = repositorio.findByCodigoTemporal(codigo)
                .orElseThrow(() -> new RecursoNoEncontradoException("El codigo " + codigo + " no es valido"));

        if (asignacion.getEstado() == EstadoAsignacion.PENDIENTE) {
            asignacion.setEstado(EstadoAsignacion.EN_DESARROLLO);
            return repositorio.save(asignacion);
        }
        return asignacion;
    }

    @Transactional
    public Asignacion crear(AsignacionRequest datos) {
        Asignacion asignacion = new Asignacion();
        asignacion.setEstudianteFicticio(datos.getEstudianteFicticio());
        asignacion.setActividadId(datos.getActividadId());
        asignacion.setNombreActividad(datos.getNombreActividad());
        asignacion.setModulo(datos.getModulo());
        asignacion.setCurso(datos.getCurso());
        asignacion.setDificultad(datos.getDificultad());
        asignacion.setAsistenteResponsable(datos.getAsistenteResponsable());
        asignacion.setIntentosPermitidos(datos.getIntentosPermitidos());
        asignacion.setEstado(EstadoAsignacion.PENDIENTE);
        asignacion.setCodigoTemporal(generarCodigoUnico());
        return repositorio.save(asignacion);
    }

    /** Genera un codigo de 4 digitos que no este en uso. */
    public String generarCodigoUnico() {
        for (int i = 0; i < INTENTOS_MAXIMOS_GENERACION; i++) {
            String candidato = String.format("%04d", aleatorio.nextInt(10000));
            if (!repositorio.existsByCodigoTemporal(candidato)) {
                return candidato;
            }
        }
        throw new IllegalStateException("No fue posible generar un codigo temporal libre");
    }

    @Transactional
    public Asignacion guardarObservacion(Long id, String observacion) {
        Asignacion asignacion = buscarPorId(id);
        asignacion.setObservacionPedagogica(observacion);
        return repositorio.save(asignacion);
    }

    @Transactional
    public Asignacion cambiarEstado(Long id, EstadoAsignacion nuevoEstado) {
        Asignacion asignacion = buscarPorId(id);
        asignacion.setEstado(nuevoEstado);
        return repositorio.save(asignacion);
    }

    @Transactional
    public void eliminar(Long id) {
        Asignacion asignacion = buscarPorId(id);
        repositorio.delete(asignacion);
    }
}
