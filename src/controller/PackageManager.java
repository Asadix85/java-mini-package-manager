package controller;

import exception.*;
import model.*;
import model.structures.*;


public class PackageManager {
    private PackageRegistry registry;
    private InstalledStore store;
    private CommandHistory history;
    private DependencyResolver resolver;

    public PackageManager(PackageRegistry registry) {
        this.registry = registry;
        this.store = new InstalledStore();
        this.history = new CommandHistory();
        this.resolver = new DependencyResolver(registry);
    }

    public InstalledStore getStore() { return store; }
    public PackageRegistry getRegistry() { return registry; }
    public CommandHistory getHistory() { return history; }

    public LinkedList<String> previewInstall(String name) {
        LinkedList<String> order = resolver.resolveInstallOrder(name);
        LinkedList<String> toInstall = new LinkedList<>();
        for (int i = 0; i < order.size(); i++) {
            String n = order.get(i);
            if (!store.isInstalled(n)) toInstall.add(n);
        }
        return toInstall;
    }

    public boolean isInstalled(String name) { return store.isInstalled(name); }

    public InstalledPackage getInstalled(String name) { return store.find(name); }

    public void commitInstall(String name, LinkedList<String> order) {
        for (int i = 0; i < order.size(); i++) {
            String n = order.get(i);
            boolean direct = n.equals(name);
            store.add(n, direct);
        }
        if (!store.isInstalled(name)) {
            store.add(name, true);
        } else {
            InstalledPackage p = store.find(name);
            if (!p.isDirect()) p.setDirect(true);
        }
        history.push("install " + name);
    }

    public LinkedList<String> previewRemove(String name) {
        InstalledPackage target = store.find(name);
        if (target == null) {
            throw new PackageNotFoundException(name);
        }
        if (!target.isDirect()) {
            throw new InvalidRemoveException(name);
        }

        for (int i = 0; i < store.getAll().size(); i++) {
            InstalledPackage p = store.getAll().get(i);
            if (p.getName().equals(name)) continue;
            PackageDefinition def = registry.find(p.getName());
            if (def != null && def.getDependencies().contains(name)) {
                throw new InvalidRemoveException(name);
            }
        }

        LinkedList<String> toRemove = new LinkedList<>();
        toRemove.add(name);

        Queue<String> queue = new Queue<>();
        queue.enqueue(name);

        while (!queue.isEmpty()) {
            String current = queue.dequeue();

            for (int i = 0; i < store.getAll().size(); i++) {
                InstalledPackage p = store.getAll().get(i);
                String pName = p.getName();
                if (toRemove.contains(pName)) continue;
                if (p.isDirect()) continue;

                PackageDefinition def = registry.find(pName);
                if (def == null) continue;

                boolean stillNeeded = false;
                for (int j = 0; j < store.getAll().size(); j++) {
                    InstalledPackage q = store.getAll().get(j);
                    if (q.getName().equals(pName)) continue;
                    if (toRemove.contains(q.getName())) continue;
                    PackageDefinition qdef = registry.find(q.getName());
                    if (qdef != null && qdef.getDependencies().contains(pName)) {
                        stillNeeded = true;
                        break;
                    }
                }

                if (!stillNeeded) {
                    toRemove.add(pName);
                    queue.enqueue(pName);
                }
            }
        }

        return toRemove;
    }

    public void commitRemove(String name, LinkedList<String> toRemove) {
        for (int i = 0; i < toRemove.size(); i++) {
            store.remove(toRemove.get(i));
        }
        history.push("remove " + name);
    }

    public void recordJsonInstall(String label) {
        history.push("install-json " + label);
    }

    public void recordFileInstall(String label) {
        history.push("install-file " + label);
    }
}