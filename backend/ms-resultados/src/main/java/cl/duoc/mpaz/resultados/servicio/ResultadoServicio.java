package cl.duoc.mpaz.resultados.servicio;

import cl.duoc.mpaz.resultados.dto.RespuestaRequest;
import cl.duoc.mpaz.resultados.dto.ResumenAvance;
import cl.duoc.mpaz.resultados.excepcion.RecursoNoEncontradoException;
import cl.duoc.mpaz.resultados.excepcion.ReglaNegocioException;
import cl.duoc.mpaz.resultados.modelo.Asignacion;
import cl.duoc.mpaz.resultados.modelo.EstadoAsignacion;
import cl.duoc.mpaz.resultados.modelo.Resultado;
import cl.duoc.mpaz.resultados.repositorio.AsignacionRepositorio;
import cl.duoc.mpaz.resultados.repositorio.ResultadoRepositorio;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica del registro de respuestas e intentos.
 * Aqui se aplican las reglas del caso: no se puede responder una asignacion
 * finalizada ni superar los intentos permitidos por el docente.
 */
@Service
public class ResultadoServicio {

    private final ResultadoRepositorio resultadoRepositorio;
    private final AsignacionRepositorio asignacionRepositorio;

    public ResultadoServicio(ResultadoRepositorio resultadoRepositorio,
                             AsignacionRepositorio asignacionRepositorio) {
        this.resultadoRepositorio = resultadoRepositorio;
        this.asignacionRepositorio = asignacionRepositorio;
    }

    @Transactional
    public Resultado registrarRespuesta(RespuestaRequest datos) {
        Asignacion asignacion = asignacionRepositorio.findById(datos.getAsignacionId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la asignacion con id " + datos.getAsignacionId()));

        if (asignacion.getEstado() == EstadoAsignacion.FINALIZADA) {
            throw new ReglaNegocioException("La asignacion ya esta finalizada, no admite mas respuestas");
        }

        if (asignacion.getIntentosUsados() >= asignacion.getIntentosPermitidos()) {
            throw new ReglaNegocioException("Se agotaron los " + asignacion.getIntentosPermitidos()
                    + " intentos permitidos para esta actividad");
        }

        int intentoActual = asignacion.getIntentosUsados() + 1;
        asignacion.setIntentosUsados(intentoActual);
        asignacion.setEstado(EstadoAsignacion.EN_DESARROLLO);
        asignacionRepositorio.save(asignacion);

        Resultado resultado = new Resultado();
        resultado.setAsignacionId(asignacion.getId());
        resultado.setPreguntaId(datos.getPreguntaId());
        resultado.setEnunciado(datos.getEnunciado());
        resultado.setRespuestaEntregada(datos.getRespuestaEntregada());
        resultado.setCorrecta(datos.getCorrecta());
        resultado.setNumeroIntento(intentoActual);
        return resultadoRepositorio.save(resultado);
    }

    @Transactional(readOnly = true)
    public List<Resultado> listarPorAsignacion(Long asignacionId) {
        return resultadoRepositorio.findByAsignacionIdOrderByFechaRegistroAsc(asignacionId);
    }

    /** Resumen que revisa la asistente de aula para orientar la practica siguiente. */
    @Transactional(readOnly = true)
    public ResumenAvance obtenerResumen(Long asignacionId) {
        Asignacion asignacion = asignacionRepositorio.findById(asignacionId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la asignacion con id " + asignacionId));

        long total = resultadoRepositorio.countByAsignacionId(asignacionId);
        long aciertos = resultadoRepositorio.countByAsignacionIdAndCorrectaTrue(asignacionId);

        ResumenAvance resumen = new ResumenAvance();
        resumen.setAsignacionId(asignacion.getId());
        resumen.setEstudianteFicticio(asignacion.getEstudianteFicticio());
        resumen.setNombreActividad(asignacion.getNombreActividad());
        resumen.setEstado(asignacion.getEstado().name());
        resumen.setTotalRespuestas(total);
        resumen.setAciertos(aciertos);
        resumen.setErrores(total - aciertos);
        resumen.setIntentosUsados(asignacion.getIntentosUsados());
        resumen.setIntentosPermitidos(asignacion.getIntentosPermitidos());
        resumen.setObservacionPedagogica(asignacion.getObservacionPedagogica());
        return resumen;
    }
}
