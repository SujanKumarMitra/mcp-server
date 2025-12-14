package sujan.mcp.core;

public class BadDataException extends BackendException {
    public BadDataException(String message) {
        super(message);
    }

    public BadDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
