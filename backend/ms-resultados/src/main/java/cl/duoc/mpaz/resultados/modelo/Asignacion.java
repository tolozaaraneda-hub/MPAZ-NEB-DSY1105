package cl.duoc.mpaz.resultados.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Asignacion de una actividad a un estudiante ficticio.
 * Guarda una copia del nombre, modulo y dificultad de la actividad para no
 * depender del microservicio de actividades cuando se consultan resultados.
 */
@Entity
@Table(name = "asignaciones")
public class Asignacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "estudiante_ficticio", nullable = false, length = 80)
    private String estudianteFicticio;

    @Column(name = "actividad_id", nullable = false)
    private Long actividadId;

    @Column(name = "nombre_actividad", length = 120)
    private String nombreActividad;

    @Column(length = 20)
    private String modulo;

    private Integer curso;

    @Column(length = 20)
    private String dificultad;

    @Column(name = "asistente_responsable", length = 80)
    private String asistenteResponsable;

    @Column(name = "codigo_temporal", nullable = false, unique = true, length = 6)
    private String codigoTemporal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoAsignacion estado = EstadoAsignacion.PENDIENTE;

    @Column(name = "intentos_permitidos", nullable = false)
    private Integer intentosPermitidos = 3;

    @Column(name = "intentos_usados", nullable = false)
    private Integer intentosUsados = 0;

    @Column(name = "observacion_pedagogica", length = 400)
    private String observacionPedagogica;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public Asignacion() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getCodigoTemporal() {
        return codigoTemporal;
    }

    public void setCodigoTemporal(String codigoTemporal) {
        this.codigoTemporal = codigoTemporal;
    }

    public EstadoAsignacion getEstado() {
        return estado;
    }

    public void setEstado(EstadoAsignacion estado) {
        this.estado = estado;
    }

    public Integer getIntentosPermitidos() {
        return intentosPermitidos;
    }

    public void setIntentosPermitidos(Integer intentosPermitidos) {
        this.intentosPermitidos = intentosPermitidos;
    }

    public Integer getIntentosUsados() {
        return intentosUsados;
    }

    public void setIntentosUsados(Integer intentosUsados) {
        this.intentosUsados = intentosUsados;
    }

    public String getObservacionPedagogica() {
        return observacionPedagogica;
    }

    public void setObservacionPedagogica(String observacionPedagogica) {
        this.observacionPedagogica = observacionPedagogica;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
