package cl.duoc.mpaz.resultados.excepcion;

/** La asignacion o el resultado pedido no existe. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
