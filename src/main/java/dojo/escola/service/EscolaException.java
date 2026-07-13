package dojo.escola.service;

public class EscolaException extends RuntimeException {

    public EscolaException(String message) {
        super(message);
    }

    public EscolaException(String message, Throwable cause) {
        super(message, cause);
    }
}
