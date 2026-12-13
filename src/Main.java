
import controller.PackageManager;
import model.PackageDefinition;
import model.PackageRegistry;
import view.CommandInterface;

public class Main {
    public static void main(String[] args) {
        PackageRegistry registry = loadRegistryFromFile("registry.json");
        if (registry == null || registry.size() == 0) {
            System.out.println("couldn't load registry.json, using the built-in one for now");
            registry = loadDefaultRegistry();
        }
        PackageManager manager = new PackageManager(registry);
        CommandInterface cli = new CommandInterface(manager);
        cli.run();
    }

    private static PackageRegistry loadRegistryFromFile(String path) {
        PackageRegistry r = new PackageRegistry();
        try {
            java.io.File file = new java.io.File(path);
            if (!file.exists()) return null;
            StringBuilder sb = new StringBuilder();
            java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(file));
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            String json = sb.toString().trim();
            if (json.startsWith("{")) json = json.substring(1);
            if (json.endsWith("}")) json = json.substring(0, json.length() - 1);
            int i = 0;
            while (i < json.length()) {
                int k1 = json.indexOf('"', i);
                if (k1 < 0) break;
                int k2 = json.indexOf('"', k1 + 1);
                if (k2 < 0) break;
                String key = json.substring(k1 + 1, k2);
                int colon = json.indexOf(':', k2);
                int arrStart = json.indexOf('[', colon);
                int arrEnd = json.indexOf(']', arrStart);
                if (arrStart < 0 || arrEnd < 0) break;
                String body = json.substring(arrStart + 1, arrEnd);
                PackageDefinition p = new PackageDefinition(key);
                int j = 0;
                while (j < body.length()) {
                    int d1 = body.indexOf('"', j);
                    if (d1 < 0) break;
                    int d2 = body.indexOf('"', d1 + 1);
                    if (d2 < 0) break;
                    p.addDependency(body.substring(d1 + 1, d2));
                    j = d2 + 1;
                }
                r.addPackage(p);
                i = arrEnd + 1;
            }
        } catch (Exception e) {
            System.out.println("error while loading registry: " + e.getMessage());
            return null;
        }
        return r;
    }

    private static PackageRegistry loadDefaultRegistry() {
        PackageRegistry packageRegistry = new PackageRegistry();
        add(packageRegistry, "app", new String[]{"ui", "logger"});
        add(packageRegistry, "ui", new String[]{"core", "logger"});
        add(packageRegistry, "core", new String[]{});
        add(packageRegistry, "logger", new String[]{});
        add(packageRegistry, "x", new String[]{"y"});
        add(packageRegistry, "y", new String[]{"z"});
        add(packageRegistry, "z", new String[]{"x"});
        add(packageRegistry, "web", new String[]{"http", "json"});
        add(packageRegistry, "http", new String[]{"core"});
        add(packageRegistry, "json", new String[]{});
        return packageRegistry;
    }

    private static void add(PackageRegistry r, String name, String[] deps) {
        PackageDefinition p = new PackageDefinition(name);
        for (String d : deps) p.addDependency(d);
        r.addPackage(p);
    }
}