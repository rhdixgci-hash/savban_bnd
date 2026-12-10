package ir.savarban.business.shared;

/** A request that is valid but conflicts with existing tenant state (duplicate code, race). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}
