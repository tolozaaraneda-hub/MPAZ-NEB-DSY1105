package cl.duoc.mpaz.resultados.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Datos que envia la asistente de aula al asignar una actividad. */
public class AsignacionRequest {

    @NotBlank(message = "debe indicar el estudiante")
    private String estudianteFicticio;

    @NotNull(message = "debe indicar la actividad")
    private Long actividadId;

    private String nombreActividad;

    private String modulo;

    @Min(value = 1, message = "el curso minimo es 1 basico")
    @Max(value = 4, message = "el curso maximo es 4 basico")
    private Integer curso;

    private String dificultad;

    private String asistenteResponsable;

    @Min(value = 1, message = "debe permitir al menos un intento")
    @Max(value = 10, message = "maximo 10 intentos")
    private Integer intentosPermitidos = 3;

    public String getEstudianteFicticio() {
        return estudianteFicticio;
    }

    public void setEstudianteFicticio(String estudianteFicticio) {
        this.estudianteFicticio = estudianteFicticio;
    }

    public Long getActividadId() {
        return actividadId;
    }

    public void setActividadId(Long actividadId) {
        this.actividadId = actividadId;
    }

    public String getNombreActividad() {
        return nombreActividad;
    }

    public void setNombreActividad(String nombreActividad) {
        this.nombreActividad = nombreActividad;
    }

    public String getModulo() {
        return modulo;
    }

    public void setModulo(String modulo) {
        this.modulo = modulo;
    }

    public Integer getCurso() {
        return curso;
    }

    public void setCurso(Integer curso) {
        this.curso = curso;
    }

    public String getDificultad() {
        return dificultad;
    }

    public void setDificultad(String dificultad) {
        this.dificultad = dificultad;
    }

    public String getAsistenteResponsable() {
        return asistenteResponsable;
    }

    public void setAsistenteResponsable(String asistenteResponsable) {
        this.asistenteResponsable = asistenteResponsable;
    }

    public Integer getIntentosPermitidos() {
        return intentosPermitidos;
    }

    public void setIntentosPermitidos(Integer intentosPermitidos) {
        this.intentosPermitidos = intentosPermitidos;
    }
}
