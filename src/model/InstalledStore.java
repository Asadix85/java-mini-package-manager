package model;

import model.structures.LinkedList;

public class InstalledStore {
    private LinkedList<InstalledPackage> installed;

    public InstalledStore() {
        installed = new LinkedList<>();
    }

    public InstalledPackage find(String name) {
        LinkedList<InstalledPackage>.Iterator it = installed.iterator();
        while (it.hasNext()) {
            InstalledPackage p = it.next();
            if (p.getName().equals(name)) return p;
        }
        return null;
    }

    public boolean isInstalled(String name) { return find(name) != null; }

    public void add(String name, boolean direct) {
        InstalledPackage existing = find(name);
        if (existing != null) {
            if (direct) existing.setDirect(true);
            return;
        }
        installed.add(new InstalledPackage(name, direct));
    }

    public boolean remove(String name) {
        InstalledPackage p = find(name);
        if (p == null) return false;
        return installed.remove(p);
    }

    public LinkedList<InstalledPackage> getAll() { return installed; }

    public boolean isEmpty() { return installed.isEmpty(); }
}