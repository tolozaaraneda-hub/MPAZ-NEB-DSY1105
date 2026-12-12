package cl.duoc.mpaz.resultados.dto;

/**
 * Resumen basico que consulta la asistente de aula.
 * No es una calificacion, solo cuenta aciertos, errores e intentos.
 */
public class ResumenAvance {

    private Long asignacionId;
    private String estudianteFicticio;
    private String nombreActividad;
    private String estado;
    private long totalRespuestas;
    private long aciertos;
    private long errores;
    private int intentosUsados;
    private int intentosPermitidos;
    private String observacionPedagogica;

    public ResumenAvance() {
    }

    public Long getAsignacionId() {
        return asignacionId;
    }

    public void setAsignacionId(Long asignacionId) {
        this.asignacionId = asignacionId;
    }

    public String getEstudianteFicticio() {
        return estudianteFicticio;
    }

    public void setEstudianteFicticio(String estudianteFicticio) {
        this.estudianteFicticio = estudianteFicticio;
    }

    public String getNombreActividad() {
        return nombreActividad;
    }

    public void setNombreActividad(String nombreActividad) {
        this.nombreActividad = nombreActividad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public long getTotalRespuestas() {
        return totalRespuestas;
    }

    public void setTotalRespuestas(long totalRespuestas) {
        this.totalRespuestas = totalRespuestas;
    }

    public long getAciertos() {
        return aciertos;
    }

    public void setAciertos(long aciertos) {
        this.aciertos = aciertos;
    }

    public long getErrores() {
        return errores;
    }

    public void setErrores(long errores) {
        this.errores = errores;
    }

    public int getIntentosUsados() {
        return intentosUsados;
    }

    public void setIntentosUsados(int intentosUsados) {
        this.intentosUsados = intentosUsados;
    }

    public int getIntentosPermitidos() {
        return intentosPermitidos;
    }

    public void setIntentosPermitidos(int intentosPermitidos) {
        this.intentosPermitidos = intentosPermitidos;
    }

    public String getObservacionPedagogica() {
        return observacionPedagogica;
    }

    public void setObservacionPedagogica(String observacionPedagogica) {
        this.observacionPedagogica = observacionPedagogica;
    }
}
