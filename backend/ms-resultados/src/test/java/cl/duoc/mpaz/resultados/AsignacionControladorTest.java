package cl.duoc.mpaz.resultados;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.mpaz.resultados.controlador.AsignacionControlador;
import cl.duoc.mpaz.resultados.dto.AsignacionRequest;
import cl.duoc.mpaz.resultados.dto.ObservacionRequest;
import cl.duoc.mpaz.resultados.excepcion.ManejadorErrores;
import cl.duoc.mpaz.resultados.excepcion.RecursoNoEncontradoException;
import cl.duoc.mpaz.resultados.modelo.Asignacion;
import cl.duoc.mpaz.resultados.modelo.EstadoAsignacion;
import cl.duoc.mpaz.resultados.servicio.AsignacionServicio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Pruebas de los endpoints de asignaciones con MockMvc. */
@WebMvcTest(AsignacionControlador.class)
@Import(ManejadorErrores.class)
class AsignacionControladorTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AsignacionServicio servicio;

    private Asignacion asignacionDemo() {
        Asignacion asignacion = new Asignacion();
        asignacion.setId(1L);
        asignacion.setEstudianteFicticio("Estudiante Ficticio 1");
        asignacion.setActividadId(5L);
        asignacion.setCodigoTemporal("1234");
        asignacion.setEstado(EstadoAsignacion.PENDIENTE);
        return asignacion;
    }

    @Test
    void crearAsignacionDevuelve201ConCodigoTemporal() throws Exception {
        AsignacionRequest datos = new AsignacionRequest();
        datos.setEstudianteFicticio("Estudiante Ficticio 1");
        datos.setActividadId(5L);
        datos.setCurso(2);

        when(servicio.crear(any(AsignacionRequest.class))).thenReturn(asignacionDemo());

        mockMvc.perform(post("/api/asignaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datos)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigoTemporal").value("1234"));
    }

    @Test
    void crearSinEstudianteDevuelve400() throws Exception {
        AsignacionRequest datos = new AsignacionRequest();
        datos.setActividadId(5L);

        mockMvc.perform(post("/api/asignaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datos)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void obtenerPorCodigoDevuelveLaAsignacion() throws Exception {
        when(servicio.buscarPorCodigo("1234")).thenReturn(asignacionDemo());

        mockMvc.perform(get("/api/asignaciones/codigo/1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estudianteFicticio").value("Estudiante Ficticio 1"));
    }

    @Test
    void obtenerPorCodigoInvalidoDevuelve404() throws Exception {
        when(servicio.buscarPorCodigo("0000"))
                .thenThrow(new RecursoNoEncontradoException("El codigo 0000 no es valido"));

        mockMvc.perform(get("/api/asignaciones/codigo/0000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(404));
    }

    @Test
    void guardarObservacionDevuelveLaAsignacionActualizada() throws Exception {
        ObservacionRequest datos = new ObservacionRequest();
        datos.setObservacionPedagogica("Avanzo en comprension de lectura");

        Asignacion actualizada = asignacionDemo();
        actualizada.setObservacionPedagogica("Avanzo en comprension de lectura");
        when(servicio.guardarObservacion(1L, "Avanzo en comprension de lectura"))
                .thenReturn(actualizada);

        mockMvc.perform(put("/api/asignaciones/1/observacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datos)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.observacionPedagogica")
                        .value("Avanzo en comprension de lectura"));
    }

    @Test
    void guardarObservacionVaciaDevuelve400() throws Exception {
        ObservacionRequest datos = new ObservacionRequest();
        datos.setObservacionPedagogica("   ");

        mockMvc.perform(put("/api/asignaciones/1/observacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datos)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(400));
    }

    @Test
    void guardarObservacionDemasiadoLargaDevuelve400() throws Exception {
        ObservacionRequest datos = new ObservacionRequest();
        datos.setObservacionPedagogica("a".repeat(401));

        mockMvc.perform(put("/api/asignaciones/1/observacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datos)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cambiarEstadoFinalizaLaAsignacion() throws Exception {
        Asignacion finalizada = asignacionDemo();
        finalizada.setEstado(EstadoAsignacion.FINALIZADA);
        when(servicio.cambiarEstado(1L, EstadoAsignacion.FINALIZADA)).thenReturn(finalizada);

        mockMvc.perform(patch("/api/asignaciones/1/estado").param("valor", "FINALIZADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("FINALIZADA"));
    }

    @Test
    void listarDevuelveLasAsignacionesRegistradas() throws Exception {
        when(servicio.listar()).thenReturn(java.util.List.of(asignacionDemo()));

        mockMvc.perform(get("/api/asignaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigoTemporal").value("1234"));
    }
}
