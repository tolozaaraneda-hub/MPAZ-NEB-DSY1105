package cl.duoc.mpaz.resultados.excepcion;

/**
 * Se lanza cuando la peticion es valida en formato pero rompe una regla del caso,
 * por ejemplo responder despues de agotar los intentos permitidos.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
