package cl.duoc.mpaz.actividades;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.mpaz.actividades.controlador.ActividadControlador;
import cl.duoc.mpaz.actividades.dto.ActividadRequest;
import cl.duoc.mpaz.actividades.excepcion.ManejadorErrores;
import cl.duoc.mpaz.actividades.excepcion.RecursoNoEncontradoException;
import cl.duoc.mpaz.actividades.modelo.Actividad;
import cl.duoc.mpaz.actividades.modelo.Dificultad;
import cl.duoc.mpaz.actividades.modelo.EstadoActividad;
import cl.duoc.mpaz.actividades.modelo.Modulo;
import cl.duoc.mpaz.actividades.servicio.ActividadServicio;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas de los endpoints REST usando MockMvc.
 * No se levanta el servidor real ni la base de datos, se mockea el servicio.
 */
@WebMvcTest(ActividadControlador.class)
@Import(ManejadorErrores.class)
class ActividadControladorTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ActividadServicio servicio;

    private Actividad actividadDemo() {
        Actividad actividad = new Actividad();
        actividad.setId(1L);
        actividad.setNombre("Lectura: El zorro y la chinche");
        actividad.setModulo(Modulo.LECTURA);
        actividad.setCursoRecomendado(2);
        actividad.setDificultad(Dificultad.BASICA);
        actividad.setEstado(EstadoActividad.DISPONIBLE);
        actividad.setIntentosPermitidos(3);
        return actividad;
    }

    @Test
    void listarDevuelveJsonConLasActividades() throws Exception {
        when(servicio.filtrar(any(), any(), any())).thenReturn(List.of(actividadDemo()));

        mockMvc.perform(get("/api/actividades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Lectura: El zorro y la chinche"))
                .andExpect(jsonPath("$[0].modulo").value("LECTURA"));
    }

    @Test
    void obtenerPorIdInexistenteDevuelve404() throws Exception {
        when(servicio.buscarPorId(99L))
                .thenThrow(new RecursoNoEncontradoException("No existe la actividad con id 99"));

        mockMvc.perform(get("/api/actividades/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(404));
    }

    @Test
    void crearConDatosValidosDevuelve201() throws Exception {
        ActividadRequest datos = new ActividadRequest();
        datos.setNombre("Matematica: Restas");
        datos.setModulo(Modulo.MATEMATICA);
        datos.setCursoRecomendado(2);
        datos.setDificultad(Dificultad.BASICA);

        when(servicio.crear(any(ActividadRequest.class))).thenReturn(actividadDemo());

        mockMvc.perform(post("/api/actividades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datos)))
                .andExpect(status().isCreated());
    }

    @Test
    void crearSinNombreDevuelve400() throws Exception {
        ActividadRequest datos = new ActividadRequest();
        datos.setModulo(Modulo.LECTURA);
        datos.setCursoRecomendado(2);
        datos.setDificultad(Dificultad.BASICA);

        mockMvc.perform(post("/api/actividades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datos)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(400));
    }

    @Test
    void crearConCursoFueraDeRangoDevuelve400() throws Exception {
        ActividadRequest datos = new ActividadRequest();
        datos.setNombre("Lectura: curso invalido");
        datos.setModulo(Modulo.LECTURA);
        datos.setCursoRecomendado(8);
        datos.setDificultad(Dificultad.BASICA);

        mockMvc.perform(post("/api/actividades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datos)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void eliminarDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/actividades/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void listarDisponiblesFiltraPorModulo() throws Exception {
        when(servicio.listarDisponibles(eq(Modulo.LECTURA))).thenReturn(List.of(actividadDemo()));

        mockMvc.perform(get("/api/actividades/disponibles").param("modulo", "LECTURA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("DISPONIBLE"));
    }
}
