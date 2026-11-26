package ui;

public class CancelamentoException extends RuntimeException {
    public CancelamentoException() {
        super("Operação cancelada.");
    }
}
