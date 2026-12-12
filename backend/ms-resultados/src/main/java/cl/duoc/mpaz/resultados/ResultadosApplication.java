package cl.duoc.mpaz.resultados;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservicio de asignaciones y resultados del proyecto MPAZ NEB.
 * Registra que actividad se asigno a cada estudiante ficticio, sus respuestas,
 * los intentos usados y la observacion pedagogica de la asistente de aula.
 */
@SpringBootApplication
public class ResultadosApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResultadosApplication.class, args);
    }
}
