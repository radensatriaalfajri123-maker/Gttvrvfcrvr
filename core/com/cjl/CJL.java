package com.cjl;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class CJL {
    private final Map<String, Object> vars = new HashMap<>();
    private final StringBuilder out = new StringBuilder();
    private List<String> lines;
    private String src;
    public java.io.File home = new java.io.File(".");
    public java.io.File download = new java.io.File(System.getProperty("user.home", "."), "Downloads");
    private java.io.File opened;
    private final Map<String, java.io.File> handles = new HashMap<>();
    private String[] tally;
    public java.util.function.Consumer<String> browser = url -> {
        try { new ProcessBuilder("xdg-open", url).start(); }
        catch (java.io.IOException e) { throw new RuntimeException("cannot open browser"); }
    };
    public java.util.function.Consumer<Double> light = level -> {}; // di Linux hanya teks
    public boolean neutrolNet; // aktif lewat kip@ neutrol_net
    private final java.security.SecureRandom acak = new java.security.SecureRandom();
    public boolean gemini; // aktif lewat kip@ gemini
    public Map<String, String> env = new HashMap<>(); // diisi perintah export di terminal
    private String prompt = "", sifat = "", model = "", kunci = "";
    private int pos, steps, depth, ifCount;
    private final Map<String, String[]> params = new HashMap<>();
    private final Map<String, int[]> funcs = new HashMap<>();
    public java.util.function.Function<String, String> input = prompt -> "";

    public String run(String code) {
        out.setLength(0); vars.clear(); funcs.clear(); prompt = sifat = model = kunci = ""; page = null; tally = null; handles.clear(); params.clear(); steps = depth = ifCount = 0;
        lines = Arrays.asList(code.split("\n"));
        for (String l : lines) if (l.trim().startsWith("(if ")) ifCount++;
        if (ifCount > 1) return "ERROR: only one (if per program, use (elif\n";
        try { block(0, lines.size()); }
        catch (Stop e) { /* F. = program selesai */ }
        catch (Exception e) { out.append("ERROR: ").append(e.getMessage()).append('\n'); }
        return out.toString();
    }

    private static class Stop extends RuntimeException {}

    private void block(int from, int to) {
        for (int i = from; i < to; i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            if (++steps > 100000) throw new RuntimeException("program too long");
            java.util.regex.Matcher buka_file = java.util.regex.Pattern
                .compile("(os\\.soviern\\(.*\\))\\s+as\\s+(\\w+)\\s*:").matcher(line);
            if (buka_file.matches()) {
                eval(buka_file.group(1));
                handles.put(buka_file.group(2), opened);
                continue;
            }
            java.util.regex.Matcher tulis = java.util.regex.Pattern
                .compile("(\\w+)\\s*:\\s*\\((.*)@\\s*\"w\"\\s*\\)").matcher(line);
            if (tulis.matches()) {
                java.io.File f = handles.get(tulis.group(1));
                if (f == null) throw error(i, "file is not open or already closed");
                try { java.nio.file.Files.write(f.toPath(), show(eval(tulis.group(2))).getBytes("UTF-8")); }
                catch (java.io.IOException e) { throw error(i, "failed to write file"); }
                continue;
            }
            if (line.matches("\\w+\\.close")) {
                if (handles.remove(line.substring(0, line.length() - 6)) == null) throw error(i, "file is not open");
                continue;
            }
            if (line.startsWith("Ray.tally[") && line.endsWith("]:")) {
                tally = line.substring(10, line.length() - 2).split("\\s*&\\s*");
                continue;
            }
            java.util.regex.Matcher ambil = java.util.regex.Pattern
                .compile("index'(\\d+)'\\s*:\\s*(\\w+)").matcher(line);
            if (ambil.matches()) {
                if (tally == null) throw error(i, "write Ray.tally[...] first");
                int n = Integer.parseInt(ambil.group(1));
                if (n >= tally.length) throw error(i, "index " + n + " does not exist, the highest is " + (tally.length - 1));
                vars.put(ambil.group(2), tally[n]);
                continue;
            }
            if (line.startsWith("snif_tamplates.(")) {
                if (!line.endsWith(".html)")) throw error(i, "write: snif_tamplates.(name.html)");
                page = file(line.substring(16, line.length() - 1), "r");
                continue;
            }
            if (line.startsWith("neuron(") && !funcs.containsKey("neuron")) {
                out.append(show(eval(line))).append('\n');
                continue;
            }
            if (line.startsWith("light<")) {
                java.util.regex.Matcher lampu = java.util.regex.Pattern
                    .compile("light<\\s*jr\\s*=\\s*(\\w+(\\.\\d+)?)\\s*>").matcher(line);
                if (!lampu.matches()) throw error(i, "write: light<jr = 15>");
                double level = number(eval(lampu.group(1)));
                if (level < 0 || level > 100) throw error(i, "light must be 0 to 100");
                light.accept(level);
                out.append("light ").append(show(level)).append('\n');
                continue;
            }
            if ((line.startsWith("Network:") || line.startsWith("<control@")) && !neutrolNet)
                throw error(i, "needs kip@ neutrol_net at the top");
            java.util.regex.Matcher jaringan = java.util.regex.Pattern
                .compile("Network:@([A-Za-z0-9_-]+)[A-Za-z0-9._-]*\\(read\\):").matcher(line);
            if (jaringan.matches()) {
                int next = i + 1;
                while (next < to && lines.get(next).trim().isEmpty()) next++;
                if (next >= to || !lines.get(next).trim().equals("mcp&")) throw error(i, "the next line must be mcp&");
                out.append(bacaMcp(jaringan.group(1))).append('\n');
                i = next;
                continue;
            }
            boolean isPrompt = line.startsWith("Prompt.gemini"), isSifat = line.startsWith("humman*emosi");
            if (isPrompt || isSifat || line.startsWith("$<model") || line.startsWith("os.ferinkey")) {
                if (!gemini) throw error(i, "needs kip@ gemini at the top");
                if (isPrompt || isSifat) {
                    int mulai = line.indexOf("\"\"\"");
                    if (mulai < 0) throw error(i, "text must be wrapped in \"\"\"");
                    StringBuilder teks = new StringBuilder(line.substring(mulai + 3));
                    while (teks.indexOf("\"\"\"") < 0) {
                        if (++i >= to) throw error(i - 1, "missing \"\"\" to close");
                        teks.append('\n').append(lines.get(i).trim());
                    }
                    String isi = teks.substring(0, teks.indexOf("\"\"\"")).trim();
                    if (isPrompt) prompt = isi; else sifat = isi;
                } else if (line.startsWith("$<model")) {
                    java.util.regex.Matcher m = java.util.regex.Pattern
                        .compile("\\$<model\\s*=\\s*([A-Za-z0-9._-]+)\\s*>\\$").matcher(line);
                    if (!m.matches()) throw error(i, "write: $<model = gemini-3.8-flash>$");
                    model = m.group(1);
                } else {
                    java.util.regex.Matcher m = java.util.regex.Pattern
                        .compile("os\\.ferinkey\\s*=\\s*\\(\\s*(\\w+)\\s*\\)").matcher(line);
                    if (!m.matches()) throw error(i, "write: os.ferinkey = (api_key_gemini)");
                    String key = env.get(m.group(1));
                    if (key == null) throw error(i, "type this in the terminal first: export " + m.group(1) + " = 'your key'");
                    kunci = key;
                }
                continue;
            }
            if (line.startsWith("<control@")) {
                java.util.regex.Matcher lokal = java.util.regex.Pattern.compile(
                    "<control@\\s*<<\\s*\"http://(localhost|127\\.0\\.0\\.1):(\\d{1,5})/?\"\\s*>>\\s*>").matcher(line);
                if (!lokal.matches()) throw error(i, "write: <control@ << \"http://localhost:3940\" >> >");
                server(i, Integer.parseInt(lokal.group(2)));
                continue;
            }
            if (line.startsWith("<net#")) {
                java.util.regex.Matcher web = java.util.regex.Pattern
                    .compile("<net#\\s*=\\s*browser\\(\\s*\"?(https://[^\\s\"]+?)\"?\\s*\\)>").matcher(line);
                if (!web.matches()) throw error(i, "write: <net# = browser(https://...)>");
                browser.accept(web.group(1));
                continue;
            }
            if (line.startsWith("Send.get#<<")) {
                if (!line.endsWith("<<#") || line.length() < 14) throw error(i, "Send.get must be closed with <<#");
                String asli = line.substring(11, line.length() - 3).trim()
                    .replaceAll("^\\$\\((\\w+)\\)\\$$", "$1");
                // bentuk CJL: "teks":"+ variabel +"
                String bentuk = ":\\s*\"\\s*\\+\\s*(\\w+)\\s*\\+\\s*\"";
                if (java.util.regex.Pattern.compile("\"\\s*\\+\\s*[A-Za-z_]").matcher(asli.replaceAll(bentuk, "")).find())
                    throw error(i, "join text with :\"+ name +\"");
                out.append(show(eval(asli.replaceAll(bentuk, " + $1")))).append('\n');
                continue;
            }
            if (line.startsWith("Freeakpe-(")) {
                Object jawab = eval(line);
                if (line.endsWith(".lowerfish:gemini")) out.append(show(jawab)).append('\n');
                continue;
            }
            if (line.startsWith("os.soviern(")) { eval(line); continue; }
            if (line.equals("F.")) throw new Stop();
            if (line.startsWith("(if ")) { i = chain(i, to); continue; }
            if (line.startsWith("(elif") || line.startsWith("(else")) throw error(i, "must come after (if");
            if (line.startsWith("Glob ")) throw error(i, "Glob namepass is not available yet");
            if (line.startsWith("Require!")) {
                java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("Require!\\s*(\\w+)\\s*\\((.*)\\)\\s*:?").matcher(line);
                if (!m.matches()) throw error(i, "write: Require! function_name(a, b):");
                int end = close(i, to);
                funcs.put(m.group(1), new int[]{i + 1, end});
                params.put(m.group(1), m.group(2).trim().isEmpty() ? new String[0] : m.group(2).trim().split("\\s*,\\s*"));
                i = end;
                continue;
            }
            int buka = line.indexOf('(');
            if (buka > 0 && line.endsWith(")") && funcs.containsKey(line.substring(0, buka).trim())) {
                call(i, line.substring(0, buka).trim(), line.substring(buka + 1, line.length() - 1));
                continue;
            }
            // nama variabel bebas: nama = isi
            if (line.matches("\\w+\\s*=(?!=).*")) {
                String[] a = line.split("=", 2);
                String name = a[0].trim();
                Object v = eval(a[1]);
                vars.put(name, v);
                if (name.startsWith("buat_")) vars.put(name.substring(5), v);
                continue;
            }
            throw error(i, "unknown command: " + line);
        }
    }

    private static volatile String page; // isi dari snif_tamplates
    private static final Map<Integer, java.net.ServerSocket> servers = new HashMap<>();

    // server kecil, hanya bisa diakses dari perangkat ini sendiri
    private void server(int i, int port) {
        synchronized (servers) {
            if (!servers.containsKey(port)) {
                try {
                    java.net.ServerSocket s = new java.net.ServerSocket(port, 20,
                        java.net.InetAddress.getByName("127.0.0.1"));
                    servers.put(port, s);
                    new Thread(() -> serve(s)).start();
                } catch (java.io.IOException | IllegalArgumentException e) {
                    throw error(i, "server failed on port " + port + " (use 1024-65535)");
                }
            }
        }
        out.append("server running at http://localhost:").append(port).append('\n');
    }

    private static void serve(java.net.ServerSocket s) {
        while (!s.isClosed()) {
            try (java.net.Socket c = s.accept()) {
                c.setSoTimeout(3000);
                java.io.BufferedReader r = new java.io.BufferedReader(
                    new java.io.InputStreamReader(c.getInputStream(), "UTF-8"));
                String l;
                while ((l = r.readLine()) != null && !l.isEmpty()) {}
                String isi = page;
                c.getOutputStream().write(("HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\n"
                    + "Connection: close\r\n\r\n" + (isi == null ? "CJL server is running" : isi)).getBytes("UTF-8"));
            } catch (java.io.IOException e) {
                // koneksi ini gagal, tunggu yang berikutnya
            }
        }
    }

    private int chain(int i, int to) {
        boolean done = false;
        while (true) {
            String head = lines.get(i).trim().replaceAll("[\\s@:]+$", "");
            int end = close(i, to);
            boolean other = head.startsWith("(else");
            if (other && !lines.get(i).trim().matches("\\(else\\s*:?\\s*@"))
                throw error(i, "else must be written (else: @");
            if (!done && (other || number(eval(head.substring(head.indexOf(' ') + 1))) != 0)) {
                block(i + 1, end);
                done = true;
            }
            int next = end + 1;
            while (next < to && (lines.get(next).trim().isEmpty() || lines.get(next).trim().isEmpty())) next++;
            if (other || next >= to) return end;
            String n = lines.get(next).trim();
            if (!n.startsWith("(elif") && !n.startsWith("(else")) return end;
            i = next;
        }
    }

    private int close(int start, int to) {
        int level = 0;
        for (int i = start; i < to; i++) {
            String t = lines.get(i).trim();
            if (t.startsWith("(if") || t.startsWith("(elif") || t.startsWith("(else") || t.startsWith("Require!")) level++;
            else if (t.equals("z:f") && --level == 0) return i;
        }
        throw error(start, "block must be closed with z:f");
    }

    private void call(int i, String name, String args) {
        List<Object> values = new ArrayList<>();
        src = args.trim(); pos = 0;
        if (!src.isEmpty()) do values.add(compare()); while (eat(","));
        String[] p = params.get(name);
        if (values.size() != p.length) throw error(i, name + " needs " + p.length + " values");
        if (++depth > 100) throw error(i, "function calls itself too deeply");
        Map<String, Object> before = new HashMap<>(vars);
        for (int k = 0; k < p.length; k++) vars.put(p[k], values.get(k));
        int[] r = funcs.get(name);
        block(r[0], r[1]);
        vars.clear();
        vars.putAll(before);
        depth--;
    }

    private RuntimeException error(int i, String m) {
        return new RuntimeException("line " + (i + 1) + ": " + m);
    }

    private Object eval(String s) {
        src = s.trim(); pos = 0;
        Object v = compare();
        skip();
        if (pos < src.length()) throw new RuntimeException("invalid expression: " + s);
        return v;
    }

    private Object compare() {
        Object a = sum();
        if (eat("==")) return show(a).equals(show(sum())) ? 1.0 : 0.0;
        if (eat(">")) return number(a) > number(sum()) ? 1.0 : 0.0;
        if (eat("<")) return number(a) < number(sum()) ? 1.0 : 0.0;
        return a;
    }

    private Object sum() {
        Object a = term();
        while (true) {
            if (eat("+")) {
                Object b = term();
                if (a instanceof String || b instanceof String) a = show(a) + show(b);
                else a = number(a) + number(b);
            } else if (eat("-")) a = number(a) - number(term());
            else return a;
        }
    }

    private Object term() {
        Object a = value();
        while (true) {
            if (eat("*")) a = number(a) * number(value());
            else if (eat("/")) a = number(a) / number(value());
            else return a;
        }
    }

    private Object value() {
        if (eat("-")) return -number(value());
        if (eat("(")) {
            Object v = compare();
            if (!eat(")")) throw new RuntimeException("missing )");
            return v;
        }
        if (eat("random.pocki(")) {
            if (eat(")")) return (double) acak.nextInt(101); // tanpa angka: 0 sampai 100
            double min = number(compare());
            if (!eat(",")) throw new RuntimeException("write: random.pocki(0, 45)");
            double max = number(compare());
            if (!eat(")")) throw new RuntimeException("missing )");
            if (max < min || max - min >= 2000000000) throw new RuntimeException("invalid random.pocki range");
            return Math.floor(min) + acak.nextInt((int) (max - min) + 1);
        }
        if (eat("random.line()")) {
            if (tally == null) throw new RuntimeException("random.line() needs Ray.tally[...] first");
            return tally[acak.nextInt(tally.length)];
        }
        if (eat("random.gier(")) {
            String huruf = show(compare()).replaceAll("[^\\p{L}\\p{N}]", "");
            if (!eat(")")) throw new RuntimeException("missing )");
            if (huruf.isEmpty()) throw new RuntimeException("give random.gier a word");
            return String.valueOf(huruf.charAt(acak.nextInt(huruf.length())));
        }
        if (eat("neuron(")) {
            if (!neutrolNet) throw new RuntimeException("neuron needs kip@ neutrol_net at the top");
            int end = src.indexOf(')', pos);
            if (end < 0) throw new RuntimeException("missing )");
            String[] isi = src.substring(pos, end).split("@");
            pos = end + 1;
            return neuron(isi);
        }
        if (eat("os.soviern(")) {
            String path = show(compare());
            if (!eat("@")) throw new RuntimeException("write: os.soviern(\"path\"@\"r\")");
            String mode = show(compare());
            if (!eat(")")) throw new RuntimeException("missing )");
            return file(path, mode);
        }
        if (eat("Freeakpe-(")) {
            String label = "";
            if (!eat(")")) {
                label = show(compare());
                if (!eat(")")) throw new RuntimeException("missing )");
            }
            if (eat(".lowerfish:gemini")) {
                if (!gemini) throw new RuntimeException("needs kip@ gemini at the top");
                if (kunci.isEmpty() || model.isEmpty())
                    throw new RuntimeException("write $<model = ...>$ and os.ferinkey first");
                return tanyaGemini(kunci, input.apply(label));
            }
            if (!eat(".") || !eat("f")) throw new RuntimeException("Freeakpe must end with .f");
            String t = input.apply(label);
            return t.matches("-?\\d+(\\.\\d+)?") ? (Object) Double.parseDouble(t) : t;
        }
        if (eat("\"")) {
            int end = src.indexOf('"', pos);
            if (end < 0) throw new RuntimeException("missing quote");
            String t = src.substring(pos, end);
            pos = end + 1;
            return t;
        }
        int start = pos;
        while (pos < src.length() && (Character.isLetterOrDigit(src.charAt(pos)) || "._".indexOf(src.charAt(pos)) >= 0)) pos++;
        String w = src.substring(start, pos);
        if (w.isEmpty()) throw new RuntimeException("empty value");
        if (Character.isDigit(w.charAt(0))) return Double.parseDouble(w);
        if (!vars.containsKey(w)) throw new RuntimeException("variable not defined: " + w);
        return vars.get(w);
    }

    private String file(String path, String mode) {
        try {
            String p = path.replaceFirst("^/", "");
            boolean diDownload = p.toLowerCase().startsWith("sdcard/download/");
            java.io.File root = diDownload ? download : home;
            java.io.File f = new java.io.File(root, diDownload ? p.substring(16) : path).getCanonicalFile();
            // hanya boleh di dalam folder CJL, supaya library orang lain tidak bisa membuka file lain
            if (!f.getPath().startsWith(root.getCanonicalPath() + java.io.File.separator))
                throw new RuntimeException("file is outside the CJL folder: " + path);
            opened = f;
            if (mode.equals("r"))
                return new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
            if (mode.equals("x")) {
                if (!f.createNewFile()) throw new RuntimeException("file already exists: " + path);
                return "";
            }
            if (mode.equals("w")) throw new RuntimeException("to write use: os.soviern(...) as file: then file:(\"text\"@\"w\")");
            throw new RuntimeException("mode must be r, w, or x");
        } catch (java.io.IOException e) {
            throw new RuntimeException("cannot open file: " + path);
        }
    }

    // angka dipisah @ dijumlahkan; angka berakhiran * : digitnya dikalikan (63* = 6x3)
    private double neuron(String[] isi) {
        double total = 0;
        for (String t : isi) {
            t = t.trim();
            if (t.matches("\\d+\\*")) {
                double kali = 1;
                for (int k = 0; k < t.length() - 1; k++) kali *= t.charAt(k) - '0';
                total += kali;
            } else if (t.matches("\\d+(\\.\\d+)?")) total += Double.parseDouble(t);
            else if (vars.containsKey(t)) total += number(vars.get(t));
            else throw new RuntimeException("invalid neuron value: " + t);
        }
        return total;
    }

    // membaca daftar alat dari MCP Roblox Studio di komputer ini (tidak mengubah apa pun)
    private String bacaMcp(String game) {
        String os = System.getProperty("os.name", "").toLowerCase();
        ProcessBuilder pb;
        String perintah = env.get("mcp_" + game); // hanya bisa diisi lewat terminal, bukan dari kode
        if (perintah != null)
            pb = os.contains("win") ? new ProcessBuilder("cmd.exe", "/c", perintah)
                                    : new ProcessBuilder("sh", "-c", perintah);
        else if (!game.equals("robloxstudio"))
            throw new RuntimeException("type this in the terminal first: export mcp_" + game + " = 'MCP server command'");
        else if (os.contains("win"))
            pb = new ProcessBuilder("cmd.exe", "/c", System.getenv("LOCALAPPDATA") + "\\Roblox\\mcp.bat");
        else if (os.contains("mac"))
            pb = new ProcessBuilder("/Applications/RobloxStudio.app/Contents/MacOS/StudioMCP");
        else throw new RuntimeException("MCP Roblox Studio only works on a Windows or Mac PC");
        Process p = null;
        try {
            pb.redirectError(ProcessBuilder.Redirect.INHERIT);
            p = pb.start();
            final Process proses = p;
            java.util.concurrent.FutureTask<String> tugas = new java.util.concurrent.FutureTask<>(() -> {
                java.io.BufferedReader r = new java.io.BufferedReader(
                    new java.io.InputStreamReader(proses.getInputStream(), "UTF-8"));
                kirim(proses, "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{\"protocolVersion\":\"2024-11-05\",\"capabilities\":{},\"clientInfo\":{\"name\":\"CJL\",\"version\":\"0.1\"}}}");
                jawaban(r, 1);
                kirim(proses, "{\"jsonrpc\":\"2.0\",\"method\":\"notifications/initialized\"}");
                kirim(proses, "{\"jsonrpc\":\"2.0\",\"id\":2,\"method\":\"tools/list\"}");
                java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("\"name\"\\s*:\\s*\"([A-Za-z0-9_]+)\"").matcher(jawaban(r, 2));
                StringBuilder daftar = new StringBuilder("MCP " + game + " connected:");
                while (m.find()) daftar.append("\n - ").append(m.group(1));
                return daftar.toString();
            });
            Thread t = new Thread(tugas);
            t.setDaemon(true);
            t.start();
            return tugas.get(15, java.util.concurrent.TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException("not connected. Open the game and enable its MCP server");
        } finally {
            if (p != null) p.destroy();
        }
    }

    private static void kirim(Process p, String json) throws java.io.IOException {
        p.getOutputStream().write((json + "\n").getBytes("UTF-8"));
        p.getOutputStream().flush();
    }

    private static String jawaban(java.io.BufferedReader r, int id) throws java.io.IOException {
        String l;
        while ((l = r.readLine()) != null)
            if (l.matches(".*\"id\"\\s*:\\s*" + id + "\\b.*")) return l;
        throw new java.io.IOException("connection closed");
    }

    private String tanyaGemini(String key, String tanya) {
        String body = "{\"contents\":[{\"parts\":[{\"text\":" + json(tanya) + "}]}]";
        String aturan = (prompt + "\n" + sifat).trim(); // instruksi tetap untuk AI
        if (!aturan.isEmpty()) body += ",\"systemInstruction\":{\"parts\":[{\"text\":" + json(aturan) + "}]}";
        body += "}";
        try {
            java.net.HttpURLConnection h = (java.net.HttpURLConnection) new java.net.URL(
                "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent").openConnection();
            h.setConnectTimeout(15000);
            h.setReadTimeout(90000);
            h.setRequestMethod("POST");
            h.setRequestProperty("Content-Type", "application/json");
            h.setRequestProperty("x-goog-api-key", key);
            h.setDoOutput(true);
            try (java.io.OutputStream o = h.getOutputStream()) { o.write(body.getBytes("UTF-8")); }
            boolean ok = h.getResponseCode() == 200;
            java.io.InputStream in = ok ? h.getInputStream() : h.getErrorStream();
            String res = "";
            if (in != null) {
                Scanner s = new Scanner(in, "UTF-8").useDelimiter("\\A");
                if (s.hasNext()) res = s.next();
                s.close();
            }
            if (!ok) throw new RuntimeException("Gemini " + h.getResponseCode() + ": " + ambil(res, "message"));
            String jawab = ambil(res, "text");
            return jawab.isEmpty() ? "(Gemini returned no text)" : jawab;
        } catch (java.io.IOException e) {
            throw new RuntimeException("cannot reach Gemini, check your internet");
        }
    }

    private static String json(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c < 32) b.append(String.format("\\u%04x", (int) c));
            else b.append(c);
        }
        return b.append('"').toString();
    }

    // gabungkan semua nilai teks dengan nama kunci ini
    private static String ambil(String json, String kunci) {
        StringBuilder hasil = new StringBuilder();
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("\"" + kunci + "\"\\s*:\\s*\"").matcher(json);
        while (m.find()) {
            for (int k = m.end(); k < json.length() && json.charAt(k) != '"'; k++) {
                char c = json.charAt(k);
                if (c == '\\' && k + 1 < json.length()) {
                    c = json.charAt(++k);
                    if (c == 'n') c = '\n';
                    else if (c == 't') c = '\t';
                    else if (c == 'u' && k + 4 < json.length()) {
                        c = (char) Integer.parseInt(json.substring(k + 1, k + 5), 16);
                        k += 4;
                    }
                }
                hasil.append(c);
            }
        }
        return hasil.toString();
    }

    private void skip() { while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) pos++; }

    private boolean eat(String t) {
        skip();
        if (!src.startsWith(t, pos)) return false;
        pos += t.length();
        return true;
    }

    private double number(Object o) {
        if (o instanceof Double) return (Double) o;
        throw new RuntimeException("not a number: " + o);
    }

    private String show(Object o) {
        if (o instanceof Double && (Double) o == Math.rint((Double) o))
            return String.valueOf(((Double) o).longValue());
        return String.valueOf(o);
    }
}
