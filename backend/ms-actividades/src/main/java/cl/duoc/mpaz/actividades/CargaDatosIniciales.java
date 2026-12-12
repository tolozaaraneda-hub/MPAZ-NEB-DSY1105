package cl.duoc.mpaz.actividades;

import cl.duoc.mpaz.actividades.modelo.Actividad;
import cl.duoc.mpaz.actividades.modelo.Dificultad;
import cl.duoc.mpaz.actividades.modelo.EstadoActividad;
import cl.duoc.mpaz.actividades.modelo.Modulo;
import cl.duoc.mpaz.actividades.modelo.Pregunta;
import cl.duoc.mpaz.actividades.repositorio.ActividadRepositorio;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Carga el catalogo de prueba la primera vez que se levanta el microservicio.
 * Si la tabla ya tiene datos no hace nada, asi no se duplican las actividades.
 * Todos los contenidos son ficticios y de elaboracion propia.
 */
@Component
public class CargaDatosIniciales implements CommandLineRunner {

    private final ActividadRepositorio repositorio;

    public CargaDatosIniciales(ActividadRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }

        repositorio.save(crear(
                "Lectura: El zorro y la chinche",
                Modulo.LECTURA, 2, Dificultad.BASICA,
                "Un pequeno zorro caminaba por el bosque cuando vio una chinche brillante sobre una hoja. "
                        + "Le pregunto su nombre y la chinche le respondio amablemente cantando una cancion corta.",
                "Identificar informacion explicita en un texto breve.",
                "Lee el texto en voz baja y luego responde la pregunta.",
                new Pregunta("Donde se encontraba la chinche brillante?", "explicita",
                        List.of("En un rio", "Sobre una hoja", "En una cueva"),
                        "Sobre una hoja",
                        "La respuesta aparece en la segunda linea del texto."),
                new Pregunta("Como le respondio la chinche al zorro?", "explicita",
                        List.of("Gritando", "Cantando", "Corriendo"),
                        "Cantando",
                        "Fijate en la ultima parte del texto.")));

        repositorio.save(crear(
                "Lectura: La huerta de la escuela",
                Modulo.LECTURA, 3, Dificultad.INTERMEDIA,
                "Los companeros de tercero plantaron lechugas y zanahorias en la huerta de la escuela. "
                        + "Cada manana revisaban la tierra y la regaban antes de entrar a clases. "
                        + "Al final del mes la huerta estaba llena de hojas verdes.",
                "Inferir el proposito de una accion descrita en el texto.",
                "Lee con atencion y piensa por que los companeros regaban la huerta.",
                new Pregunta("Por que los companeros regaban la huerta cada manana?", "implicita",
                        List.of("Para que las plantas crecieran", "Para jugar con agua", "Para limpiar el patio"),
                        "Para que las plantas crecieran",
                        "El texto no lo dice directamente, pero se entiende por el resultado final."),
                new Pregunta("Que significa la palabra huerta en este texto?", "vocabulario",
                        List.of("Un lugar donde se cultivan plantas", "Una sala de clases", "Un tipo de herramienta"),
                        "Un lugar donde se cultivan plantas",
                        "Piensa en lo que plantaron los companeros.")));

        repositorio.save(crear(
                "Lectura: Vocabulario del invierno",
                Modulo.LECTURA, 1, Dificultad.BASICA,
                "En invierno el cielo se pone gris y cae mucha lluvia. Los ninos usan parca, "
                        + "gorro y botas para no mojarse camino a la escuela.",
                "Reconocer vocabulario de uso cotidiano.",
                "Lee el texto y elige la alternativa correcta.",
                new Pregunta("Que usan los ninos para no mojarse?", "explicita",
                        List.of("Parca, gorro y botas", "Polera y sandalias", "Bufanda y lentes de sol"),
                        "Parca, gorro y botas",
                        "La respuesta esta en la segunda oracion.")));

        repositorio.save(crear(
                "Matematica: Restas simples hasta 20",
                Modulo.MATEMATICA, 2, Dificultad.BASICA,
                "Resuelve el siguiente problema usando una resta.",
                "Resolver restas de numeros hasta 20 en un contexto cotidiano.",
                "Lee el problema, haz el calculo en tu cuaderno y escribe el resultado.",
                new Pregunta("Si tienes 12 manzanas y regalas 4 a tus companeros, cuantas te quedan?", "resta",
                        List.of(),
                        "8",
                        "12 menos 4 es igual a 8."),
                new Pregunta("Habia 15 lapices en la caja y se usaron 5. Cuantos quedan?", "resta",
                        List.of(),
                        "10",
                        "15 menos 5 es igual a 10.")));

        repositorio.save(crear(
                "Matematica: Sumas con reserva",
                Modulo.MATEMATICA, 3, Dificultad.INTERMEDIA,
                "Resuelve las sumas considerando que debes reservar al pasar de diez.",
                "Aplicar la suma con reserva en numeros de dos cifras.",
                "Ordena los numeros uno debajo del otro antes de sumar.",
                new Pregunta("Cuanto es 27 mas 18?", "suma",
                        List.of(),
                        "45",
                        "7 mas 8 es 15, se reserva 1 y luego 2 mas 1 mas 1 es 4."),
                new Pregunta("Cuanto es 46 mas 35?", "suma",
                        List.of(),
                        "81",
                        "6 mas 5 es 11, se reserva 1 y luego 4 mas 3 mas 1 es 8.")));

        repositorio.save(crear(
                "Matematica: Problemas de dos pasos",
                Modulo.MATEMATICA, 4, Dificultad.AVANZADA,
                "Resuelve problemas que necesitan mas de una operacion.",
                "Resolver problemas que combinan suma y resta.",
                "Identifica primero que operacion debes hacer y luego la segunda.",
                new Pregunta("En la biblioteca habia 30 libros. Llegaron 12 nuevos y se prestaron 7. Cuantos hay ahora?",
                        "problema",
                        List.of(),
                        "35",
                        "Primero 30 mas 12 es 42, y luego 42 menos 7 es 35.")));
    }

    private Actividad crear(String nombre, Modulo modulo, int curso, Dificultad dificultad,
                            String contenido, String objetivo, String instrucciones, Pregunta... preguntas) {
        Actividad actividad = new Actividad();
        actividad.setNombre(nombre);
        actividad.setModulo(modulo);
        actividad.setCursoRecomendado(curso);
        actividad.setDificultad(dificultad);
        actividad.setContenido(contenido);
        actividad.setObjetivoPedagogico(objetivo);
        actividad.setInstrucciones(instrucciones);
        actividad.setIntentosPermitidos(3);
        actividad.setEstado(EstadoActividad.DISPONIBLE);
        actividad.getPreguntas().addAll(List.of(preguntas));
        return actividad;
    }
}
