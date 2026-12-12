package cl.duoc.mpaz.actividades.dto;

import cl.duoc.mpaz.actividades.modelo.Dificultad;
import cl.duoc.mpaz.actividades.modelo.EstadoActividad;
import cl.duoc.mpaz.actividades.modelo.Modulo;
import cl.duoc.mpaz.actividades.modelo.Pregunta;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * Datos que viajan desde la app movil cuando el docente crea o edita una actividad.
 * Se separa de la entidad para poder validar la entrada sin exponer la tabla.
 */
public class ActividadRequest {

    @NotBlank(message = "el nombre es obligatorio")
    private String nombre;

    @NotNull(message = "el modulo es obligatorio")
    private Modulo modulo;

    @NotNull(message = "el curso es obligatorio")
    @Min(value = 1, message = "el curso minimo es 1 basico")
    @Max(value = 4, message = "el curso maximo es 4 basico")
    private Integer cursoRecomendado;

    private String contenido;

    private String objetivoPedagogico;

    @NotNull(message = "la dificultad es obligatoria")
    private Dificultad dificultad;

    private String instrucciones;

    @Min(value = 1, message = "debe permitir al menos un intento")
    @Max(value = 10, message = "maximo 10 intentos")
    private Integer intentosPermitidos = 3;

    private EstadoActividad estado = EstadoActividad.BORRADOR;

    private List<Pregunta> preguntas = new ArrayList<>();

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Modulo getModulo() {
        return modulo;
    }

    public void setModulo(Modulo modulo) {
        this.modulo = modulo;
    }

    public Integer getCursoRecomendado() {
        return cursoRecomendado;
    }

    public void setCursoRecomendado(Integer cursoRecomendado) {
        this.cursoRecomendado = cursoRecomendado;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public String getObjetivoPedagogico() {
        return objetivoPedagogico;
    }

    public void setObjetivoPedagogico(String objetivoPedagogico) {
        this.objetivoPedagogico = objetivoPedagogico;
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    public void setDificultad(Dificultad dificultad) {
        this.dificultad = dificultad;
    }

    public String getInstrucciones() {
        return instrucciones;
    }

    public void setInstrucciones(String instrucciones) {
        this.instrucciones = instrucciones;
    }

    public Integer getIntentosPermitidos() {
        return intentosPermitidos;
    }

    public void setIntentosPermitidos(Integer intentosPermitidos) {
        this.intentosPermitidos = intentosPermitidos;
    }

    public EstadoActividad getEstado() {
        return estado;
    }

    public void setEstado(EstadoActividad estado) {
        this.estado = estado;
    }

    public List<Pregunta> getPreguntas() {
        return preguntas;
    }

    public void setPreguntas(List<Pregunta> preguntas) {
        this.preguntas = preguntas;
    }
}
