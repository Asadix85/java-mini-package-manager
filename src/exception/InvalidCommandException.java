package exception;

public class InvalidCommandException extends RuntimeException {
    public InvalidCommandException(String cmd) {
        super("unknown command: '" + cmd + "' (try 'help')");
    }
}