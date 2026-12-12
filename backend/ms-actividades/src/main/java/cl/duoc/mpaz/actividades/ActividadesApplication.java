package cl.duoc.mpaz.actividades;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservicio de actividades del proyecto MPAZ NEB.
 * Administra el catalogo de actividades de Lectura y Matematica para 1 a 4 basico.
 */
@SpringBootApplication
public class ActividadesApplication {

    public static void main(String[] args) {
        SpringApplication.run(ActividadesApplication.class, args);
    }
}
