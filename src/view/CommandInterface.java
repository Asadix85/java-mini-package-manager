package view;

import controller.PackageManager;
import exception.*;
import model.*;
import model.structures.*;
import java.io.*;

public class CommandInterface {
    private PackageManager manager;
    private BufferedReader reader;

    public CommandInterface(PackageManager manager) {
        this.manager = manager;
        this.reader = new BufferedReader(new InputStreamReader(System.in));
    }

    public void run() {
        System.out.println("PackageManegar simulator ");
        while (true) {
            System.out.print("PackageManegar> ");
            String line;
            try {
                line = reader.readLine();
            } catch (IOException e) {
                System.out.println("can't read input, closing...");
                return;
            }
            if (line == null) {
                System.out.println("bye!");
                return;
            }
            line = line.trim();
            if (line.isEmpty()) continue;
            boolean keepGoing = handle(line);
            if (!keepGoing) return;
        }
    }

    private boolean handle(String line) {
        String[] parts = line.split(" ");
        String cmd = parts[0];
        try {
            switch (cmd) {
                case "install":
                    if (parts.length < 2) { System.out.println("usage: install <package>"); return true; }
                    doInstall(parts[1]);
                    return true;
                case "remove":
                    if (parts.length < 2) { System.out.println("usage: remove <package>"); return true; }
                    doRemove(parts[1]);
                    return true;
                case "list":
                    doList();
                    return true;
                case "history":
                    doHistory();
                    return true;
                case "help":
                    doHelp();
                    return true;
                case "exit":
                case "quit":
                    System.out.println("bye!");
                    return false;
                case "install-json":
                    if (parts.length < 2) { System.out.println("usage: install-json <manifest>"); return true; }
                    doInstallJson(line.substring("install-json".length()).trim());
                    return true;
                case "install-file":
                    doInstallFile(parts.length > 1 ? parts[1] : "package.json");
                    return true;
                default:
                    throw new InvalidCommandException(cmd);
            }
        } catch (PackageNotFoundException e) {
            System.out.println("error: " + e.getMessage());
        } catch (CircularDependencyException e) {
            System.out.println("error: " + e.getMessage());
        } catch (InvalidRemoveException e) {
            System.out.println("error: " + e.getMessage());
        } catch (InvalidCommandException e) {
            System.out.println("error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("something went wrong: " + e.getMessage());
        }
        return true;
    }

    private void doInstall(String name) {
        if (!manager.getRegistry().contains(name)) {
            throw new PackageNotFoundException(name);
        }
        LinkedList<String> preview = manager.previewInstall(name);
        if (preview.isEmpty()) {
            InstalledPackage p = manager.getInstalled(name);
            if (p != null && p.isDirect()) {
                System.out.println("'" + name + "' is already installed directly, nothing to do");
                return;
            }
            System.out.println("'" + name + "' is installed as a dependency right now");
            System.out.println("do you want to make it a direct install? [y/n]");
            if (askConfirm()) {
                manager.getStore().find(name).setDirect(true);
                manager.getHistory().push("install " + name);
                System.out.println("done, '" + name + "' is now a direct install");
            } else {
                System.out.println("ok, cancelled");
            }
            return;
        }
        System.out.println("packages that will be installed:");
        for (int i = 0; i < preview.size(); i++) {
            String n = preview.get(i);
            String tag = n.equals(name) ? "  (direct)" : "  (dependency)";
            System.out.println("  + " + n + tag);
        }
        System.out.println("continue? [y/n]");
        if (!askConfirm()) {
            System.out.println("ok, cancelled");
            return;
        }
        manager.commitInstall(name, preview);
        System.out.println("installed!");
    }

    private void doRemove(String name) {
        LinkedList<String> toRemove = manager.previewRemove(name);
        System.out.println("packages that will be removed:");
        for (int i = 0; i < toRemove.size(); i++) {
            System.out.println("  - " + toRemove.get(i));
        }
        System.out.println("continue? [y/n]");
        if (!askConfirm()) {
            System.out.println("ok, cancelled");
            return;
        }
        manager.commitRemove(name, toRemove);
        System.out.println("removed!");
    }

    private void doList() {
        LinkedList<InstalledPackage> all = manager.getStore().getAll();
        if (all.isEmpty()) {
            System.out.println("nothing installed yet");
            return;
        }
        System.out.println("installed packages:");
        for (int i = 0; i < all.size(); i++) {
            InstalledPackage p = all.get(i);
            System.out.println("  " + p.getName() + " [" + (p.isDirect() ? "direct" : "dependency") + "]");
        }
    }

    private void doHistory() {
        if (manager.getHistory().isEmpty()) {
            System.out.println("history is empty");
            return;
        }
        String[] arr = manager.getHistory().getAllNewestFirst();
        for (int i = 0; i < arr.length; i++) {
            System.out.println("  " + arr[i]);
        }
    }

    private void doHelp() {
        System.out.println("commands:");
        System.out.println("  install <package>        install a package with all its dependencies");
        System.out.println("  remove <package>         remove a directly installed package");
        System.out.println("  list                     show installed packages");
        System.out.println("  history                  show recent commands (newest first)");
        System.out.println("  install-json <manifest>  install packages from a JSON text");
        System.out.println("  install-file [path]      install packages from a JSON file (default: package.json)");
        System.out.println("  help                     show this help");
        System.out.println("  exit | quit              exit the program");
    }

    private void doInstallJson(String manifest) {
        LinkedList<String> deps = parseManifestDeps(manifest);
        if (deps == null) {
            System.out.println("error: the JSON manifest looks invalid");
            return;
        }
        if (deps.isEmpty()) {
            System.out.println("the manifest has no dependencies, nothing to do");
            return;
        }
        LinkedList<String> toInstall = new LinkedList<>();
        for (int i = 0; i < deps.size(); i++) {
            String dep = deps.get(i);
            if (toInstall.contains(dep)) continue;
            if (!manager.getRegistry().contains(dep)) throw new PackageNotFoundException(dep);
            LinkedList<String> order = manager.previewInstall(dep);
            for (int j = 0; j < order.size(); j++) {
                if (!toInstall.contains(order.get(j))) toInstall.add(order.get(j));
            }
        }
        if (toInstall.isEmpty()) {
            System.out.println("everything in the manifest is already installed");
            return;
        }
        System.out.println("packages from the manifest:");
        for (int i = 0; i < toInstall.size(); i++) {
            System.out.println("  + " + toInstall.get(i));
        }
        System.out.println("continue? [y/n]");
        if (!askConfirm()) {
            System.out.println("ok, cancelled");
            return;
        }
        for (int i = 0; i < deps.size(); i++) {
            String dep = deps.get(i);
            if (!manager.getStore().isInstalled(dep)) {
                LinkedList<String> order = manager.previewInstall(dep);
                manager.commitInstall(dep, order);
            } else {
                manager.getStore().find(dep).setDirect(true);
            }
        }
        manager.recordJsonInstall("<manifest>");
        System.out.println("installed from manifest!");
    }

    private LinkedList<String> parseManifestDeps(String json) {
        if (json == null) return null;
        json = json.trim();
        int idx = json.indexOf("\"dependencies\"");
        if (idx < 0) return null;
        int colon = json.indexOf(':', idx);
        if (colon < 0) return null;
        int start = json.indexOf('[', colon);
        if (start < 0) {
            start = json.indexOf('{', colon);
            if (start < 0) return null;
        }
        char open = json.charAt(start);
        char close = open == '[' ? ']' : '}';
        int depth = 0;
        int end = -1;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == open) depth++;
            else if (c == close) {
                depth--;
                if (depth == 0) { end = i; break; }
            }
        }
        if (end < 0) return null;
        String body = json.substring(start + 1, end);
        LinkedList<String> result = new LinkedList<>();
        int i = 0;
        while (i < body.length()) {
            int q1 = body.indexOf('"', i);
            if (q1 < 0) break;
            int q2 = body.indexOf('"', q1 + 1);
            if (q2 < 0) break;
            String key = body.substring(q1 + 1, q2);
            if (open == '[') {
                if (!result.contains(key)) result.add(key);
            } else {
                int after = body.indexOf(':', q2);
                if (after < 0) break;
                if (!result.contains(key)) result.add(key);
                i = after + 1;
                continue;
            }
            i = q2 + 1;
        }
        return result;
    }

    private void doInstallFile(String path) {
        try {
            StringBuilder sb = new StringBuilder();
            java.io.File file = new java.io.File(path);
            if (!file.exists()) {
                System.out.println("error: can't find file '" + path + "'");
                return;
            }
            BufferedReader br = new BufferedReader(new java.io.FileReader(file));
            String l;
            while ((l = br.readLine()) != null) sb.append(l).append('\n');
            br.close();
            doInstallJson(sb.toString());
            manager.recordFileInstall(path);
        } catch (IOException e) {
            System.out.println("error while reading the file: " + e.getMessage());
        }
    }

    private boolean askConfirm() {
        while (true) {
            System.out.print("[y/n] ");
            try {
                String s = reader.readLine();
                if (s == null) return false;
                s = s.trim().toLowerCase();
                if (s.equals("y")) return true;
                if (s.equals("n")) return false;
            } catch (IOException e) {
                return false;
            }
        }
    }
}