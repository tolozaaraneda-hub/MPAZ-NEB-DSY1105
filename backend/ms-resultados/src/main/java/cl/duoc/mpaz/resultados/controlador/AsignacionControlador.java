package cl.duoc.mpaz.resultados.controlador;

import cl.duoc.mpaz.resultados.dto.AsignacionRequest;
import cl.duoc.mpaz.resultados.dto.ObservacionRequest;
import cl.duoc.mpaz.resultados.modelo.Asignacion;
import cl.duoc.mpaz.resultados.modelo.EstadoAsignacion;
import cl.duoc.mpaz.resultados.servicio.AsignacionServicio;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de asignaciones que consume la app movil. */
@RestController
@RequestMapping("/api/asignaciones")
@CrossOrigin(origins = "*")
public class AsignacionControlador {

    private final AsignacionServicio servicio;

    public AsignacionControlador(AsignacionServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Asignacion> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Asignacion obtener(@PathVariable Long id) {
        return servicio.buscarPorId(id);
    }

    /** GET /api/asignaciones/codigo/1234 - lo usa el estudiante al ingresar. */
    @GetMapping("/codigo/{codigo}")
    public Asignacion obtenerPorCodigo(@PathVariable String codigo) {
        return servicio.buscarPorCodigo(codigo);
    }

    @PostMapping
    public ResponseEntity<Asignacion> crear(@Valid @RequestBody AsignacionRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(datos));
    }

    /** PUT /api/asignaciones/1/observacion con {"observacionPedagogica": "..."} */
    @PutMapping("/{id}/observacion")
    public Asignacion guardarObservacion(
            @PathVariable Long id,
            @Valid @RequestBody ObservacionRequest datos) {
        return servicio.guardarObservacion(id, datos.getObservacionPedagogica());
    }

    /** PATCH /api/asignaciones/1/estado?valor=FINALIZADA */
    @PatchMapping("/{id}/estado")
    public Asignacion cambiarEstado(@PathVariable Long id, @RequestParam EstadoAsignacion valor) {
        return servicio.cambiarEstado(id, valor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
