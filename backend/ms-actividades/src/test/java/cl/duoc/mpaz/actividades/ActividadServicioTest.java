package cl.duoc.mpaz.actividades;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.mpaz.actividades.dto.ActividadRequest;
import cl.duoc.mpaz.actividades.excepcion.RecursoNoEncontradoException;
import cl.duoc.mpaz.actividades.modelo.Actividad;
import cl.duoc.mpaz.actividades.modelo.Dificultad;
import cl.duoc.mpaz.actividades.modelo.EstadoActividad;
import cl.duoc.mpaz.actividades.modelo.Modulo;
import cl.duoc.mpaz.actividades.repositorio.ActividadRepositorio;
import cl.duoc.mpaz.actividades.servicio.ActividadServicio;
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
 * Pruebas unitarias del servicio del catalogo.
 * Se mockea el repositorio para probar solo la logica, sin levantar la base de datos.
 */
@ExtendWith(MockitoExtension.class)
class ActividadServicioTest {

    @Mock
    private ActividadRepositorio repositorio;

    @InjectMocks
    private ActividadServicio servicio;

    private Actividad actividadLectura;

    @BeforeEach
    void prepararDatos() {
        actividadLectura = new Actividad();
        actividadLectura.setId(1L);
        actividadLectura.setNombre("Lectura: El zorro y la chinche");
        actividadLectura.setModulo(Modulo.LECTURA);
        actividadLectura.setCursoRecomendado(2);
        actividadLectura.setDificultad(Dificultad.BASICA);
        actividadLectura.setEstado(EstadoActividad.DISPONIBLE);
    }

    @Test
    @DisplayName("buscarPorId devuelve la actividad cuando existe")
    void buscarPorIdExistente() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(actividadLectura));

        Actividad resultado = servicio.buscarPorId(1L);

        assertEquals("Lectura: El zorro y la chinche", resultado.getNombre());
        assertEquals(Modulo.LECTURA, resultado.getModulo());
    }

    @Test
    @DisplayName("buscarPorId lanza excepcion cuando el id no existe")
    void buscarPorIdInexistente() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        RecursoNoEncontradoException error = assertThrows(
                RecursoNoEncontradoException.class,
                () -> servicio.buscarPorId(99L));

        assertTrue(error.getMessage().contains("99"));
    }

    @Test
    @DisplayName("filtrar con los tres parametros usa la consulta combinada")
    void filtrarConTodosLosParametros() {
        when(repositorio.findByModuloAndCursoRecomendadoAndDificultad(
                Modulo.LECTURA, 2, Dificultad.BASICA))
                .thenReturn(List.of(actividadLectura));

        List<Actividad> resultado = servicio.filtrar(Modulo.LECTURA, 2, Dificultad.BASICA);

        assertEquals(1, resultado.size());
        verify(repositorio, never()).findAll();
    }

    @Test
    @DisplayName("filtrar sin parametros devuelve todo el catalogo")
    void filtrarSinParametros() {
        when(repositorio.findAll()).thenReturn(List.of(actividadLectura));

        List<Actividad> resultado = servicio.filtrar(null, null, null);

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("filtrar solo por modulo ignora curso y dificultad")
    void filtrarSoloPorModulo() {
        when(repositorio.findByModulo(Modulo.MATEMATICA)).thenReturn(List.of());

        List<Actividad> resultado = servicio.filtrar(Modulo.MATEMATICA, null, null);

        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("filtrar solo por curso afina el catalogo completo")
    void filtrarSoloPorCurso() {
        Actividad cuartoBasico = new Actividad();
        cuartoBasico.setId(2L);
        cuartoBasico.setNombre("Matematica: Problemas de dos pasos");
        cuartoBasico.setModulo(Modulo.MATEMATICA);
        cuartoBasico.setCursoRecomendado(4);
        cuartoBasico.setDificultad(Dificultad.AVANZADA);
        when(repositorio.findAll()).thenReturn(List.of(actividadLectura, cuartoBasico));

        List<Actividad> resultado = servicio.filtrar(null, 4, null);

        assertEquals(1, resultado.size());
        assertEquals("Matematica: Problemas de dos pasos", resultado.get(0).getNombre());
    }

    @Test
    @DisplayName("filtrar por modulo y dificultad combina la consulta con el filtro")
    void filtrarPorModuloYDificultad() {
        Actividad avanzada = new Actividad();
        avanzada.setId(3L);
        avanzada.setModulo(Modulo.LECTURA);
        avanzada.setCursoRecomendado(4);
        avanzada.setDificultad(Dificultad.AVANZADA);
        when(repositorio.findByModulo(Modulo.LECTURA))
                .thenReturn(List.of(actividadLectura, avanzada));

        List<Actividad> resultado = servicio.filtrar(Modulo.LECTURA, null, Dificultad.AVANZADA);

        assertEquals(1, resultado.size());
        assertEquals(Dificultad.AVANZADA, resultado.get(0).getDificultad());
        verify(repositorio, never()).findAll();
    }

    @Test
    @DisplayName("listarDisponibles por modulo filtra por estado DISPONIBLE")
    void listarDisponiblesPorModulo() {
        when(repositorio.findByModuloAndEstado(Modulo.LECTURA, EstadoActividad.DISPONIBLE))
                .thenReturn(List.of(actividadLectura));

        List<Actividad> resultado = servicio.listarDisponibles(Modulo.LECTURA);

        assertEquals(1, resultado.size());
        assertEquals(EstadoActividad.DISPONIBLE, resultado.get(0).getEstado());
    }

    @Test
    @DisplayName("listarDisponibles sin modulo filtra solo por estado")
    void listarDisponiblesSinModulo() {
        when(repositorio.findByEstado(EstadoActividad.DISPONIBLE))
                .thenReturn(List.of(actividadLectura));

        assertEquals(1, servicio.listarDisponibles(null).size());
    }

    @Test
    @DisplayName("crear guarda la actividad con los datos del formulario")
    void crearActividad() {
        ActividadRequest datos = new ActividadRequest();
        datos.setNombre("Matematica: Sumas");
        datos.setModulo(Modulo.MATEMATICA);
        datos.setCursoRecomendado(3);
        datos.setDificultad(Dificultad.INTERMEDIA);
        datos.setIntentosPermitidos(2);
        datos.setEstado(EstadoActividad.BORRADOR);

        when(repositorio.save(any(Actividad.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Actividad creada = servicio.crear(datos);

        assertEquals("Matematica: Sumas", creada.getNombre());
        assertEquals(Modulo.MATEMATICA, creada.getModulo());
        assertEquals(2, creada.getIntentosPermitidos());
        assertEquals(EstadoActividad.BORRADOR, creada.getEstado());
    }

    @Test
    @DisplayName("actualizar reemplaza los datos de una actividad existente")
    void actualizarActividad() {
        ActividadRequest datos = new ActividadRequest();
        datos.setNombre("Lectura: nombre corregido");
        datos.setModulo(Modulo.LECTURA);
        datos.setCursoRecomendado(4);
        datos.setDificultad(Dificultad.AVANZADA);
        datos.setIntentosPermitidos(5);

        when(repositorio.findById(1L)).thenReturn(Optional.of(actividadLectura));
        when(repositorio.save(any(Actividad.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Actividad actualizada = servicio.actualizar(1L, datos);

        assertEquals("Lectura: nombre corregido", actualizada.getNombre());
        assertEquals(4, actualizada.getCursoRecomendado());
        assertEquals(Dificultad.AVANZADA, actualizada.getDificultad());
    }

    @Test
    @DisplayName("cambiarEstado solo modifica el estado de la actividad")
    void cambiarEstadoActividad() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(actividadLectura));
        when(repositorio.save(any(Actividad.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Actividad resultado = servicio.cambiarEstado(1L, EstadoActividad.DESACTIVADA);

        assertEquals(EstadoActividad.DESACTIVADA, resultado.getEstado());
        assertEquals("Lectura: El zorro y la chinche", resultado.getNombre());
    }

    @Test
    @DisplayName("eliminar borra la actividad encontrada")
    void eliminarActividad() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(actividadLectura));

        servicio.eliminar(1L);

        verify(repositorio).delete(actividadLectura);
    }

    @Test
    @DisplayName("eliminar una actividad inexistente lanza excepcion y no borra nada")
    void eliminarActividadInexistente() {
        when(repositorio.findById(50L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.eliminar(50L));
        verify(repositorio, never()).delete(any(Actividad.class));
    }

    @Test
    @DisplayName("listar devuelve todas las actividades del repositorio")
    void listarTodas() {
        when(repositorio.findAll()).thenReturn(List.of(actividadLectura, new Actividad()));

        assertEquals(2, servicio.listar().size());
    }
}
