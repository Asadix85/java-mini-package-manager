package controller;

import exception.*;
import model.*;
import model.structures.*;

public class DependencyResolver {
    private PackageRegistry registry;

    public DependencyResolver(PackageRegistry registry) {
        this.registry = registry;
    }

    public LinkedList<String> resolveInstallOrder(String root) {
        if (!registry.contains(root)) {
            throw new PackageNotFoundException(root);
        }
        LinkedList<String> order = new LinkedList<>();
        LinkedList<String> visited = new LinkedList<>();
        Stack<String> path = new Stack<>();
        visitDependencies(root, visited, path, order);
        return order;
    }

    private void visitDependencies(String name, LinkedList<String> visited, Stack<String> path, LinkedList<String> order) {
        if (visited.contains(name)) return;
        if (pathContains(path, name)) {
            throw new CircularDependencyException(buildCycle(path, name));
        }
        PackageDefinition def = registry.find(name);
        if (def == null) throw new PackageNotFoundException(name);

        path.push(name);
        LinkedList<String> deps = def.getDependencies();
        for (int i = 0; i < deps.size(); i++) {
            visitDependencies(deps.get(i), visited, path, order);
        }
        path.pop();
        visited.add(name);
        order.add(name);
    }

    private boolean pathContains(Stack<String> path, String name) {
        Stack<String> tmp = new Stack<>();
        boolean found = false;
        while (!path.isEmpty()) {
            String s = path.pop();
            tmp.push(s);
            if (s.equals(name)) found = true;
        }
        while (!tmp.isEmpty()) path.push(tmp.pop());
        return found;
    }

    private String buildCycle(Stack<String> path, String target) {
        Stack<String> rev = new Stack<>();
        while (!path.isEmpty()) rev.push(path.pop());
        StringBuilder sb = new StringBuilder();
        boolean started = false;
        while (!rev.isEmpty()) {
            String s = rev.pop();
            if (!started && s.equals(target)) started = true;
            if (started) {
                if (sb.length() > 0) sb.append(" -> ");
                sb.append(s);
            }
        }
        sb.append(" -> ").append(target);
        return sb.toString();
    }
}