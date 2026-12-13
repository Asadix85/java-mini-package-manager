package exception;

public class PackageNotFoundException extends RuntimeException {
    public PackageNotFoundException(String name) {
        super("package '" + name + "' was not found in registry");
    }
}