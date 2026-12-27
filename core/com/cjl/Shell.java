package com.cjl;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Shell {
    private final File home;
    private final java.util.Map<String, String> env = new java.util.HashMap<>(); // tidak disimpan ke file
    public java.util.function.Consumer<Double> light;
    public java.util.function.Consumer<String> browser;
    public File download = new File(System.getProperty("user.home", "."), "Downloads");
    public java.util.function.Function<String, String> input = prompt -> "";

    public Shell(File home) {
        this.home = home;
        new File(home, "libs").mkdirs();
    }

    public String exec(String line) {
        String[] p = line.trim().split("\\s+", 3);
        String cmd = p[0], a = p.length > 1 ? p[1] : "", b = p.length > 2 ? p[2] : "";
        try {
            // shell Android biasa, hanya dari terminal (tidak bisa dipanggil dari kode)
            if (cmd.equals("sh") && !a.isEmpty()) {
                File log = File.createTempFile("cmd", ".txt", home);
                try {
                    Process pr = new ProcessBuilder("sh", "-c", line.trim().substring(3))
                        .directory(home).redirectErrorStream(true).redirectOutput(log).start();
                    if (!pr.waitFor(15, java.util.concurrent.TimeUnit.SECONDS)) {
                        pr.destroy();
                        return read(log) + "\n(stopped after 15 seconds)";
                    }
                    return read(log);
                } finally {
                    log.delete();
                }
            }
            if (cmd.equals("help")) return Help.TEXT;
            if (cmd.equals("export")) {
                java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("export\\s+(\\w+)\\s*=\\s*(?:'([^']+)'|\"([^\"]+)\"|(\\S+))").matcher(line.trim());
                if (!m.matches()) return "write: export api_key_gemini = 'your key'";
                env.put(m.group(1), m.group(2) != null ? m.group(2) : m.group(3) != null ? m.group(3) : m.group(4));
                return m.group(1) + " saved until the app is closed";
            }
            if (cmd.equals("cjl") && a.equals("run") && !b.isEmpty()) return run(b);
            if (cmd.equals("baypass") && a.equals("install")) return download(b, "libs");
            if (cmd.equals("so") && a.equals("pull") && b.equals("marketplace"))
                return "== MARKETPLACE ==\n" + fetch("index.txt") + "\nGet one: so pull <name>";
            if (cmd.equals("so") && a.equals("pull")) return download(b, ".");
            if (cmd.equals("so") && a.equals("pos")) return post(b);
            if (cmd.equals("so") && a.equals("server")) {
                write(new File(home, "server.txt"), b.endsWith("/") ? b : b + "/");
                return "server saved";
            }
            return "Commands:\n cjl run <file>\n baypass install <name>\n so server <url>\n"
                 + " so pull marketplace\n so pull <name>\n so pos <folder>\n sh <android command>";
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    public void save(String name, String text) throws IOException {
        write(file(name), text);
    }

    private File file(String path) {
        File f = new File(path);
        return f.isAbsolute() ? f : new File(home, path);
    }

    private String run(String path) throws IOException {
        StringBuilder code = new StringBuilder();
        boolean func = false, neutrol = false, gemini = false;
        for (String l : read(file(path)).split("\n")) {
            String t = l.trim();
            if (t.startsWith("kip@")) {
                if (func) return "ERROR: kip@ must be at the very top";
                String lib = safe(t.substring(4).trim());
                if (lib.equals("neutrol_net")) neutrol = true; // sudah ada di dalam aplikasi
                else if (lib.equals("gemini")) gemini = true;
                else code.append(read(new File(home, "libs/" + lib + ".cjl")));
            } else if (t.equals("Func_():")) {
                func = true;
            } else {
                if (!func && !t.isEmpty()) return "ERROR: Func_(): must be written before the code";
                code.append(l);
            }
            code.append('\n');
        }
        if (!func) return "ERROR: Func_(): is required";
        CJL cjl = new CJL();
        cjl.input = input;
        cjl.gemini = gemini;
        cjl.env = env;
        cjl.neutrolNet = neutrol;
        cjl.home = home;
        if (light != null) cjl.light = light;
        if (browser != null) cjl.browser = browser;
        cjl.download = download;
        return cjl.run(code.toString());
    }

    private String safe(String name) {
        if (!name.matches("[A-Za-z0-9_-]+")) throw new IllegalArgumentException("invalid name: " + name);
        return name;
    }

    private String fetch(String path) throws IOException {
        File s = new File(home, "server.txt");
        if (!s.exists()) throw new IOException("set this first: so server <market folder url>");
        try (InputStream in = new URL(read(s).trim() + path).openStream()) {
            return text(in);
        }
    }

    private String download(String name, String dir) throws IOException {
        File f = new File(home, dir + "/" + safe(name) + ".cjl");
        if (f.exists()) return "already exists: " + name + ".cjl";
        write(f, fetch(name + ".cjl"));
        return "installed: " + name + ".cjl";
    }

    // Menyiapkan paket kiriman; upload ke marketplace lewat GitHub (lihat README)
    private String post(String path) throws IOException {
        File[] files = file(path).listFiles((d, n) -> n.endsWith(".cjl"));
        if (files == null || files.length == 0) return "no .cjl files in that folder";
        File out = new File(home, "kiriman");
        out.mkdirs();
        for (File f : files) write(new File(out, f.getName()), read(f));
        return files.length + " files ready in: " + out.getAbsolutePath();
    }

    private static String text(InputStream in) {
        Scanner s = new Scanner(in, "UTF-8").useDelimiter("\\A");
        return s.hasNext() ? s.next() : "";
    }

    private static String read(File f) throws IOException {
        try (InputStream in = new FileInputStream(f)) {
            return text(in);
        }
    }

    private static void write(File f, String s) throws IOException {
        try (OutputStream o = new FileOutputStream(f)) {
            o.write(s.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static void main(String[] args) throws IOException {
        Shell sh = new Shell(new File(args[0]));
        Scanner in = new Scanner(System.in);
        sh.input = prompt -> {
            System.out.print(prompt);
            return in.hasNextLine() ? in.nextLine() : "";
        };
        if (args.length > 1) {
            System.out.println(sh.exec("cjl " + String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length))));
            return;
        }
        System.out.print("cjl> ");
        while (in.hasNextLine()) {
            String l = in.nextLine();
            if (l.equals("keluar")) break;
            System.out.println(sh.exec(l));
            System.out.print("cjl> ");
        }
    }
}
