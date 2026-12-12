package cl.duoc.mpaz.resultados;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.mpaz.resultados.dto.RespuestaRequest;
import cl.duoc.mpaz.resultados.dto.ResumenAvance;
import cl.duoc.mpaz.resultados.excepcion.RecursoNoEncontradoException;
import cl.duoc.mpaz.resultados.excepcion.ReglaNegocioException;
import cl.duoc.mpaz.resultados.modelo.Asignacion;
import cl.duoc.mpaz.resultados.modelo.EstadoAsignacion;
import cl.duoc.mpaz.resultados.modelo.Resultado;
import cl.duoc.mpaz.resultados.repositorio.AsignacionRepositorio;
import cl.duoc.mpaz.resultados.repositorio.ResultadoRepositorio;
import cl.duoc.mpaz.resultados.servicio.ResultadoServicio;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas unitarias de las reglas de negocio del registro de respuestas.
 * Estas son las reglas que pide el caso: intentos limitados y no responder
 * una asignacion ya finalizada.
 */
@ExtendWith(MockitoExtension.class)
class ResultadoServicioTest {

    @Mock
    private ResultadoRepositorio resultadoRepositorio;

    @Mock
    private AsignacionRepositorio asignacionRepositorio;

    @InjectMocks
    private ResultadoServicio servicio;

    private Asignacion asignacion;

    @BeforeEach
    void prepararDatos() {
        asignacion = new Asignacion();
        asignacion.setId(1L);
        asignacion.setEstudianteFicticio("Estudiante Ficticio 1");
        asignacion.setNombreActividad("Lectura: El zorro y la chinche");
        asignacion.setEstado(EstadoAsignacion.EN_DESARROLLO);
        asignacion.setIntentosPermitidos(3);
        asignacion.setIntentosUsados(0);
    }

    private RespuestaRequest respuesta(boolean correcta) {
        RespuestaRequest datos = new RespuestaRequest();
        datos.setAsignacionId(1L);
        datos.setPreguntaId(10L);
        datos.setEnunciado("Donde se encontraba la chinche brillante?");
        datos.setRespuestaEntregada("Sobre una hoja");
        datos.setCorrecta(correcta);
        return datos;
    }

    @Test
    @DisplayName("registrarRespuesta suma un intento y guarda el resultado")
    void registrarPrimeraRespuesta() {
        when(asignacionRepositorio.findById(1L)).thenReturn(Optional.of(asignacion));
        when(asignacionRepositorio.save(any(Asignacion.class))).thenAnswer(inv -> inv.getArgument(0));
        when(resultadoRepositorio.save(any(Resultado.class))).thenAnswer(inv -> inv.getArgument(0));

        Resultado resultado = servicio.registrarRespuesta(respuesta(true));

        assertEquals(1, resultado.getNumeroIntento());
        assertTrue(resultado.getCorrecta());
        assertEquals(1, asignacion.getIntentosUsados());
    }

    @Test
    @DisplayName("el numero de intento se incrementa en cada respuesta")
    void registrarSegundaRespuesta() {
        asignacion.setIntentosUsados(1);
        when(asignacionRepositorio.findById(1L)).thenReturn(Optional.of(asignacion));
        when(asignacionRepositorio.save(any(Asignacion.class))).thenAnswer(inv -> inv.getArgument(0));
        when(resultadoRepositorio.save(any(Resultado.class))).thenAnswer(inv -> inv.getArgument(0));

        Resultado resultado = servicio.registrarRespuesta(respuesta(false));

        assertEquals(2, resultado.getNumeroIntento());
        assertEquals(2, asignacion.getIntentosUsados());
    }

    @Test
    @DisplayName("no se puede responder cuando se agotaron los intentos permitidos")
    void rechazaRespuestaSinIntentos() {
        asignacion.setIntentosUsados(3);
        when(asignacionRepositorio.findById(1L)).thenReturn(Optional.of(asignacion));

        ReglaNegocioException error = assertThrows(
                ReglaNegocioException.class,
                () -> servicio.registrarRespuesta(respuesta(true)));

        assertTrue(error.getMessage().contains("3"));
        verify(resultadoRepositorio, never()).save(any(Resultado.class));
    }

    @Test
    @DisplayName("no se puede responder una asignacion finalizada")
    void rechazaRespuestaFinalizada() {
        asignacion.setEstado(EstadoAsignacion.FINALIZADA);
        when(asignacionRepositorio.findById(1L)).thenReturn(Optional.of(asignacion));

        assertThrows(ReglaNegocioException.class, () -> servicio.registrarRespuesta(respuesta(true)));
        verify(resultadoRepositorio, never()).save(any(Resultado.class));
    }

    @Test
    @DisplayName("responder una asignacion inexistente lanza excepcion")
    void rechazaAsignacionInexistente() {
        when(asignacionRepositorio.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.registrarRespuesta(respuesta(true)));
    }

    @Test
    @DisplayName("responder deja la asignacion en EN_DESARROLLO")
    void respuestaActivaLaAsignacion() {
        asignacion.setEstado(EstadoAsignacion.PENDIENTE);
        when(asignacionRepositorio.findById(1L)).thenReturn(Optional.of(asignacion));
        when(asignacionRepositorio.save(any(Asignacion.class))).thenAnswer(inv -> inv.getArgument(0));
        when(resultadoRepositorio.save(any(Resultado.class))).thenAnswer(inv -> inv.getArgument(0));

        servicio.registrarRespuesta(respuesta(true));

        assertEquals(EstadoAsignacion.EN_DESARROLLO, asignacion.getEstado());
    }

    @Test
    @DisplayName("obtenerResumen calcula aciertos y errores")
    void resumenCalculaAciertosYErrores() {
        asignacion.setIntentosUsados(3);
        asignacion.setObservacionPedagogica("Mejoro en comprension");
        when(asignacionRepositorio.findById(1L)).thenReturn(Optional.of(asignacion));
        when(resultadoRepositorio.countByAsignacionId(1L)).thenReturn(5L);
        when(resultadoRepositorio.countByAsignacionIdAndCorrectaTrue(1L)).thenReturn(3L);

        ResumenAvance resumen = servicio.obtenerResumen(1L);

        assertEquals(5, resumen.getTotalRespuestas());
        assertEquals(3, resumen.getAciertos());
        assertEquals(2, resumen.getErrores());
        assertEquals(3, resumen.getIntentosUsados());
        assertEquals(3, resumen.getIntentosPermitidos());
        assertEquals("Mejoro en comprension", resumen.getObservacionPedagogica());
        assertEquals("EN_DESARROLLO", resumen.getEstado());
    }

    @Test
    @DisplayName("obtenerResumen sin respuestas devuelve ceros")
    void resumenSinRespuestas() {
        when(asignacionRepositorio.findById(1L)).thenReturn(Optional.of(asignacion));
        when(resultadoRepositorio.countByAsignacionId(1L)).thenReturn(0L);
        when(resultadoRepositorio.countByAsignacionIdAndCorrectaTrue(1L)).thenReturn(0L);

        ResumenAvance resumen = servicio.obtenerResumen(1L);

        assertEquals(0, resumen.getTotalRespuestas());
        assertEquals(0, resumen.getAciertos());
        assertEquals(0, resumen.getErrores());
    }

    @Test
    @DisplayName("obtenerResumen de una asignacion inexistente lanza excepcion")
    void resumenInexistente() {
        when(asignacionRepositorio.findById(9L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.obtenerResumen(9L));
    }

    @Test
    @DisplayName("listarPorAsignacion devuelve el historial ordenado del repositorio")
    void listarHistorial() {
        Resultado uno = new Resultado();
        uno.setNumeroIntento(1);
        Resultado dos = new Resultado();
        dos.setNumeroIntento(2);
        when(resultadoRepositorio.findByAsignacionIdOrderByFechaRegistroAsc(1L))
                .thenReturn(List.of(uno, dos));

        List<Resultado> historial = servicio.listarPorAsignacion(1L);

        assertEquals(2, historial.size());
        assertEquals(1, historial.get(0).getNumeroIntento());
    }
}
