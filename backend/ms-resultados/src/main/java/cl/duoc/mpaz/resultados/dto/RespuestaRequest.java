package cl.duoc.mpaz.resultados.dto;

import jakarta.validation.constraints.NotNull;

/** Respuesta que envia el estudiante desde la app movil. */
public class RespuestaRequest {

    @NotNull(message = "debe indicar la asignacion")
    private Long asignacionId;

    private Long preguntaId;

    private String enunciado;

    private String respuestaEntregada;

    @NotNull(message = "debe indicar si la respuesta es correcta")
    private Boolean correcta;

    public Long getAsignacionId() {
        return asignacionId;
    }

    public void setAsignacionId(Long asignacionId) {
        this.asignacionId = asignacionId;
    }

    public Long getPreguntaId() {
        return preguntaId;
    }

    public void setPreguntaId(Long preguntaId) {
        this.preguntaId = preguntaId;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public String getRespuestaEntregada() {
        return respuestaEntregada;
    }

    public void setRespuestaEntregada(String respuestaEntregada) {
        this.respuestaEntregada = respuestaEntregada;
    }

    public Boolean getCorrecta() {
        return correcta;
    }

    public void setCorrecta(Boolean correcta) {
        this.correcta = correcta;
    }
}
