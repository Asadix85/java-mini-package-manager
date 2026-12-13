package exception;

public class InvalidRemoveException extends RuntimeException {
    public InvalidRemoveException(String name) {
        super("can't remove '" + name + "' because it's not a direct install or other packages still need it");
    }
}