package cl.duoc.mpaz.actividades.controlador;

import cl.duoc.mpaz.actividades.dto.ActividadRequest;
import cl.duoc.mpaz.actividades.modelo.Actividad;
import cl.duoc.mpaz.actividades.modelo.Dificultad;
import cl.duoc.mpaz.actividades.modelo.EstadoActividad;
import cl.duoc.mpaz.actividades.modelo.Modulo;
import cl.duoc.mpaz.actividades.servicio.ActividadServicio;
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

/**
 * Endpoints REST del catalogo de actividades.
 * Estos son los que consume la app movil con Retrofit.
 */
@RestController
@RequestMapping("/api/actividades")
@CrossOrigin(origins = "*")
public class ActividadControlador {

    private final ActividadServicio servicio;

    public ActividadControlador(ActividadServicio servicio) {
        this.servicio = servicio;
    }

    /** GET /api/actividades?modulo=LECTURA&curso=2&dificultad=BASICA */
    @GetMapping
    public List<Actividad> listar(
            @RequestParam(required = false) Modulo modulo,
            @RequestParam(required = false) Integer curso,
            @RequestParam(required = false) Dificultad dificultad) {
        return servicio.filtrar(modulo, curso, dificultad);
    }

    /** GET /api/actividades/disponibles?modulo=MATEMATICA */
    @GetMapping("/disponibles")
    public List<Actividad> listarDisponibles(@RequestParam(required = false) Modulo modulo) {
        return servicio.listarDisponibles(modulo);
    }

    @GetMapping("/{id}")
    public Actividad obtener(@PathVariable Long id) {
        return servicio.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Actividad> crear(@Valid @RequestBody ActividadRequest datos) {
        Actividad creada = servicio.crear(datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}")
    public Actividad actualizar(@PathVariable Long id, @Valid @RequestBody ActividadRequest datos) {
        return servicio.actualizar(id, datos);
    }

    /** PATCH /api/actividades/3/estado?valor=DISPONIBLE */
    @PatchMapping("/{id}/estado")
    public Actividad cambiarEstado(@PathVariable Long id, @RequestParam EstadoActividad valor) {
        return servicio.cambiarEstado(id, valor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
