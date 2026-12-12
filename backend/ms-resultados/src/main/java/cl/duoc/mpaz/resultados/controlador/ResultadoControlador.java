package cl.duoc.mpaz.resultados.controlador;

import cl.duoc.mpaz.resultados.dto.RespuestaRequest;
import cl.duoc.mpaz.resultados.dto.ResumenAvance;
import cl.duoc.mpaz.resultados.modelo.Resultado;
import cl.duoc.mpaz.resultados.servicio.ResultadoServicio;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de respuestas y resumen de avance. */
@RestController
@RequestMapping("/api/resultados")
@CrossOrigin(origins = "*")
public class ResultadoControlador {

    private final ResultadoServicio servicio;

    public ResultadoControlador(ResultadoServicio servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    public ResponseEntity<Resultado> registrar(@Valid @RequestBody RespuestaRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.registrarRespuesta(datos));
    }

    @GetMapping("/asignacion/{asignacionId}")
    public List<Resultado> listarPorAsignacion(@PathVariable Long asignacionId) {
        return servicio.listarPorAsignacion(asignacionId);
    }

    @GetMapping("/resumen/{asignacionId}")
    public ResumenAvance resumen(@PathVariable Long asignacionId) {
        return servicio.obtenerResumen(asignacionId);
    }
}
