package cl.duoc.mpaz.actividades.modelo;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/**
 * Pregunta o ejercicio que pertenece a una actividad.
 * Guarda las alternativas en una tabla aparte porque son varias por pregunta.
 */
@Entity
@Table(name = "preguntas")
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String enunciado;

    /** explicita, implicita, vocabulario, suma, resta, problema */
    @Column(length = 40)
    private String tipo;

    @ElementCollection
    @CollectionTable(name = "pregunta_alternativas", joinColumns = @JoinColumn(name = "pregunta_id"))
    @Column(name = "alternativa", length = 200)
    private List<String> alternativas = new ArrayList<>();

    @Column(name = "respuesta_correcta", nullable = false, length = 200)
    private String respuestaCorrecta;

    @Column(length = 300)
    private String retroalimentacion;

    public Pregunta() {
    }

    public Pregunta(String enunciado, String tipo, List<String> alternativas,
                    String respuestaCorrecta, String retroalimentacion) {
        this.enunciado = enunciado;
        this.tipo = tipo;
        // Se copia la lista para que Hibernate pueda administrarla sin problemas.
        this.alternativas = new ArrayList<>(alternativas);
        this.respuestaCorrecta = respuestaCorrecta;
        this.retroalimentacion = retroalimentacion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public List<String> getAlternativas() {
        return alternativas;
    }

    public void setAlternativas(List<String> alternativas) {
        this.alternativas = alternativas;
    }

    public String getRespuestaCorrecta() {
        return respuestaCorrecta;
    }

    public void setRespuestaCorrecta(String respuestaCorrecta) {
        this.respuestaCorrecta = respuestaCorrecta;
    }

    public String getRetroalimentacion() {
        return retroalimentacion;
    }

    public void setRetroalimentacion(String retroalimentacion) {
        this.retroalimentacion = retroalimentacion;
    }
}
