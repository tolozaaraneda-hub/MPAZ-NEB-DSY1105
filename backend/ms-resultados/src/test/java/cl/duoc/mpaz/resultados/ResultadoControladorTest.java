package cl.duoc.mpaz.resultados;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.duoc.mpaz.resultados.controlador.ResultadoControlador;
import cl.duoc.mpaz.resultados.dto.RespuestaRequest;
import cl.duoc.mpaz.resultados.dto.ResumenAvance;
import cl.duoc.mpaz.resultados.excepcion.ManejadorErrores;
import cl.duoc.mpaz.resultados.excepcion.ReglaNegocioException;
import cl.duoc.mpaz.resultados.modelo.Resultado;
import cl.duoc.mpaz.resultados.servicio.ResultadoServicio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas de los endpoints de respuestas y resumen de avance.
 * Se mockea el servicio, asi se prueba solo la capa web: codigos de estado,
 * JSON de salida y traduccion de las excepciones de negocio.
 */
@WebMvcTest(ResultadoControlador.class)
@Import(ManejadorErrores.class)
class ResultadoControladorTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ResultadoServicio servicio;

    private RespuestaRequest peticionValida() {
        RespuestaRequest datos = new RespuestaRequest();
        datos.setAsignacionId(1L);
        datos.setPreguntaId(10L);
        datos.setEnunciado("Donde se encontraba la chinche brillante?");
        datos.setRespuestaEntregada("Sobre una hoja");
        datos.setCorrecta(true);
        return datos;
    }

    @Test
    void registrarRespuestaDevuelve201ConElNumeroDeIntento() throws Exception {
        Resultado guardado = new Resultado();
        guardado.setId(1L);
        guardado.setAsignacionId(1L);
        guardado.setCorrecta(true);
        guardado.setNumeroIntento(1);
        when(servicio.registrarRespuesta(any(RespuestaRequest.class))).thenReturn(guardado);

        mockMvc.perform(post("/api/resultados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(peticionValida())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroIntento").value(1))
                .andExpect(jsonPath("$.correcta").value(true));
    }

    @Test
    void registrarRespuestaSinAsignacionDevuelve400() throws Exception {
        RespuestaRequest datos = peticionValida();
        datos.setAsignacionId(null);

        mockMvc.perform(post("/api/resultados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datos)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(400));
    }

    @Test
    void responderSinIntentosDisponiblesDevuelve409() throws Exception {
        when(servicio.registrarRespuesta(any(RespuestaRequest.class)))
                .thenThrow(new ReglaNegocioException("Se agotaron los 3 intentos permitidos"));

        mockMvc.perform(post("/api/resultados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(peticionValida())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value(409));
    }

    @Test
    void resumenDevuelveAciertosYErrores() throws Exception {
        ResumenAvance resumen = new ResumenAvance();
        resumen.setAsignacionId(1L);
        resumen.setEstudianteFicticio("Estudiante Ficticio 1");
        resumen.setTotalRespuestas(5);
        resumen.setAciertos(3);
        resumen.setErrores(2);
        when(servicio.obtenerResumen(1L)).thenReturn(resumen);

        mockMvc.perform(get("/api/resultados/resumen/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aciertos").value(3))
                .andExpect(jsonPath("$.errores").value(2));
    }

    @Test
    void listarPorAsignacionDevuelveElHistorial() throws Exception {
        Resultado primero = new Resultado();
        primero.setId(1L);
        primero.setNumeroIntento(1);
        when(servicio.listarPorAsignacion(1L)).thenReturn(java.util.List.of(primero));

        mockMvc.perform(get("/api/resultados/asignacion/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numeroIntento").value(1));
    }
}
