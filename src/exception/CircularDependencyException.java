package exception;

public class CircularDependencyException extends RuntimeException {
    public CircularDependencyException(String path) {
        super("we found a cycle in dependencies: " + path);
    }
}