package ir.savarban.business.shared;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
