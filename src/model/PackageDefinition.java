package model;

import model.structures.LinkedList;

public class PackageDefinition {
    private String name;
    private LinkedList<String> dependencies;

    public PackageDefinition(String name) {
        this.name = name;
        this.dependencies = new LinkedList<>();
    }

    public String getName() { return name; }

    public LinkedList<String> getDependencies() { return dependencies; }

    public void addDependency(String dep) {
        if (!dependencies.contains(dep)) {
            dependencies.add(dep);
        }
    }
}