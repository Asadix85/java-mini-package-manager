package model;

public class InstalledPackage {
    private String name;
    private boolean direct;

    public InstalledPackage(String name, boolean direct) {
        this.name = name;
        this.direct = direct;
    }

    public String getName() { return name; }
    public boolean isDirect() { return direct; }
    public void setDirect(boolean direct) { this.direct = direct; }
}