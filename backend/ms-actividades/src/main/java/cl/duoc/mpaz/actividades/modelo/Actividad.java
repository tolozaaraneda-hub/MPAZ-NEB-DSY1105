package cl.duoc.mpaz.actividades.modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/**
 * Actividad del catalogo pedagogico.
 * Una actividad pertenece a un modulo (Lectura o Matematica), tiene un curso
 * recomendado, una dificultad y un conjunto de preguntas.
 */
@Entity
@Table(name = "actividades")
public class Actividad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Modulo modulo;

    /** Curso recomendado: 1 a 4 basico. */
    @Column(name = "curso_recomendado", nullable = false)
    private Integer cursoRecomendado;

    /** Texto de lectura o enunciado general del ejercicio de matematica. */
    @Column(length = 1500)
    private String contenido;

    @Column(name = "objetivo_pedagogico", length = 300)
    private String objetivoPedagogico;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Dificultad dificultad;

    @Column(length = 400)
    private String instrucciones;

    @Column(name = "intentos_permitidos", nullable = false)
    private Integer intentosPermitidos = 3;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoActividad estado = EstadoActividad.BORRADOR;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "actividad_id")
    private List<Pregunta> preguntas = new ArrayList<>();

    public Actividad() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
