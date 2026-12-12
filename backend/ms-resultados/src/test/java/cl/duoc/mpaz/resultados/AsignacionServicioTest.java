package cl.duoc.mpaz.resultados;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.mpaz.resultados.dto.AsignacionRequest;
import cl.duoc.mpaz.resultados.excepcion.RecursoNoEncontradoException;
import cl.duoc.mpaz.resultados.modelo.Asignacion;
import cl.duoc.mpaz.resultados.modelo.EstadoAsignacion;
import cl.duoc.mpaz.resultados.repositorio.AsignacionRepositorio;
import cl.duoc.mpaz.resultados.servicio.AsignacionServicio;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Pruebas unitarias de la logica de asignaciones. */
@ExtendWith(MockitoExtension.class)
class AsignacionServicioTest {

    @Mock
    private AsignacionRepositorio repositorio;

    @InjectMocks
    private AsignacionServicio servicio;

    private Asignacion asignacion;

    @BeforeEach
    void prepararDatos() {
        asignacion = new Asignacion();
        asignacion.setId(1L);
        asignacion.setEstudianteFicticio("Estudiante Ficticio 1");
        asignacion.setActividadId(5L);
        asignacion.setNombreActividad("Lectura: El zorro y la chinche");
        asignacion.setCodigoTemporal("1234");
        asignacion.setEstado(EstadoAsignacion.PENDIENTE);
        asignacion.setIntentosPermitidos(3);
        asignacion.setIntentosUsados(0);
    }

    @Test
    @DisplayName("crear genera un codigo temporal de 4 digitos y deja la asignacion pendiente")
    void crearAsignacion() {
        AsignacionRequest datos = new AsignacionRequest();
        datos.setEstudianteFicticio("Estudiante Ficticio 2");
        datos.setActividadId(7L);
        datos.setNombreActividad("Matematica: Restas simples hasta 20");
        datos.setModulo("MATEMATICA");
        datos.setCurso(2);
        datos.setDificultad("BASICA");
        datos.setAsistenteResponsable("Asistente de prueba");
        datos.setIntentosPermitidos(3);

        when(repositorio.existsByCodigoTemporal(anyString())).thenReturn(false);
        when(repositorio.save(any(Asignacion.class))).thenAnswer(inv -> inv.getArgument(0));

        Asignacion creada = servicio.crear(datos);

        assertEquals("Estudiante Ficticio 2", creada.getEstudianteFicticio());
        assertEquals(EstadoAsignacion.PENDIENTE, creada.getEstado());
        assertNotNull(creada.getCodigoTemporal());
        assertEquals(4, creada.getCodigoTemporal().length());
        assertTrue(creada.getCodigoTemporal().matches("\\d{4}"));
    }

    @Test
    @DisplayName("generarCodigoUnico reintenta cuando el codigo ya esta ocupado")
    void generarCodigoReintenta() {
        when(repositorio.existsByCodigoTemporal(anyString()))
                .thenReturn(true)
                .thenReturn(false);

        String codigo = servicio.generarCodigoUnico();

        assertTrue(codigo.matches("\\d{4}"));
        verify(repositorio, org.mockito.Mockito.times(2)).existsByCodigoTemporal(anyString());
    }

    @Test
    @DisplayName("buscarPorCodigo pasa la asignacion de PENDIENTE a EN_DESARROLLO")
    void buscarPorCodigoActivaLaSesion() {
        when(repositorio.findByCodigoTemporal("1234")).thenReturn(Optional.of(asignacion));
        when(repositorio.save(any(Asignacion.class))).thenAnswer(inv -> inv.getArgument(0));

        Asignacion resultado = servicio.buscarPorCodigo("1234");

        assertEquals(EstadoAsignacion.EN_DESARROLLO, resultado.getEstado());
    }

    @Test
    @DisplayName("buscarPorCodigo no cambia el estado si ya estaba en desarrollo")
    void buscarPorCodigoNoReabre() {
        asignacion.setEstado(EstadoAsignacion.EN_DESARROLLO);
        when(repositorio.findByCodigoTemporal("1234")).thenReturn(Optional.of(asignacion));

        Asignacion resultado = servicio.buscarPorCodigo("1234");

        assertEquals(EstadoAsignacion.EN_DESARROLLO, resultado.getEstado());
        verify(repositorio, never()).save(any(Asignacion.class));
    }

    @Test
    @DisplayName("buscarPorCodigo lanza excepcion si el codigo no existe")
    void buscarPorCodigoInvalido() {
        when(repositorio.findByCodigoTemporal("0000")).thenReturn(Optional.empty());

        RecursoNoEncontradoException error = assertThrows(
                RecursoNoEncontradoException.class,
                () -> servicio.buscarPorCodigo("0000"));

        assertTrue(error.getMessage().contains("0000"));
    }

    @Test
    @DisplayName("guardarObservacion escribe la observacion pedagogica")
    void guardarObservacion() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(asignacion));
        when(repositorio.save(any(Asignacion.class))).thenAnswer(inv -> inv.getArgument(0));

        Asignacion resultado = servicio.guardarObservacion(1L, "Necesita apoyo en vocabulario");

        assertEquals("Necesita apoyo en vocabulario", resultado.getObservacionPedagogica());
    }

    @Test
    @DisplayName("cambiarEstado finaliza la asignacion")
    void cambiarEstado() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(asignacion));
        when(repositorio.save(any(Asignacion.class))).thenAnswer(inv -> inv.getArgument(0));

        Asignacion resultado = servicio.cambiarEstado(1L, EstadoAsignacion.FINALIZADA);

        assertEquals(EstadoAsignacion.FINALIZADA, resultado.getEstado());
    }

    @Test
    @DisplayName("eliminar borra la asignacion existente")
    void eliminar() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(asignacion));

        servicio.eliminar(1L);

        verify(repositorio).delete(asignacion);
    }

    @Test
    @DisplayName("buscarPorId lanza excepcion cuando no existe")
    void buscarPorIdInexistente() {
        when(repositorio.findById(77L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.buscarPorId(77L));
    }
}
