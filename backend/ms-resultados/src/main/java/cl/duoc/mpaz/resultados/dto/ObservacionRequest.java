package cl.duoc.mpaz.resultados.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Observacion pedagogica que escribe la asistente de aula.
 *
 * Se usa un DTO con validaciones en lugar de recibir un Map suelto, para que
 * el microservicio responda 400 cuando el texto viene vacio o supera el largo
 * permitido, igual que lo valida la app movil.
 */
public class ObservacionRequest {

    @NotBlank(message = "la observacion no puede estar vacia")
    @Size(max = 400, message = "la observacion no puede superar los 400 caracteres")
    private String observacionPedagogica;

    public String getObservacionPedagogica() {
        return observacionPedagogica;
    }

    public void setObservacionPedagogica(String observacionPedagogica) {
        this.observacionPedagogica = observacionPedagogica;
    }
}
