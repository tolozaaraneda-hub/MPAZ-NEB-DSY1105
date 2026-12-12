package cl.duoc.mpaz.actividades.excepcion;

/** Se lanza cuando se pide una actividad que no existe en la base de datos. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
