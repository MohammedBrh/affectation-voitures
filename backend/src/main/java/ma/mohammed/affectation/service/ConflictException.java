package ma.mohammed.affectation.service;

/** Action refusée car elle casserait des données liées (HTTP 409). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}
