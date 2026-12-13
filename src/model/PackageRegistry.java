package model;

import model.structures.LinkedList;

public class PackageRegistry {
    private LinkedList<PackageDefinition> packages;

    public PackageRegistry() {
        packages = new LinkedList<>();
    }

    public void addPackage(PackageDefinition pkg) {
        if (find(pkg.getName()) == null) {
            packages.add(pkg);
        }
    }

    public PackageDefinition find(String name) {
        LinkedList<PackageDefinition>.Iterator it = packages.iterator();
        while (it.hasNext()) {
            PackageDefinition p = it.next();
            if (p.getName().equals(name)) return p;
        }
        return null;
    }

    public boolean contains(String name) { return find(name) != null; }

    public int size() { return packages.size(); }
}