package com.cjl.app;

import org.json.JSONObject;
import java.io.*;
import java.nio.file.Files;
import java.util.zip.*;

// A plugin is a folder: plugin.json, icon_plugins.png and one .cjl/.js/.py file
class Plugins {
    static JSONObject info(File dir) throws Exception {
        JSONObject j = new JSONObject(new String(Files.readAllBytes(new File(dir, "plugin.json").toPath()), "UTF-8"));
        for (String key : new String[]{"uuid", "name", "version", "language", "main"})
            if (j.optString(key).isEmpty()) throw new IOException("plugin.json needs \"" + key + "\"");
        if (!j.getString("uuid").matches("[0-9a-fA-F-]{36}")) throw new IOException("invalid uuid");
        if (!j.getString("main").matches("[A-Za-z0-9_-]+\\.(cjl|js|py)")) throw new IOException("invalid main file");
        return j;
    }

    static String install(InputStream zip, File folder) throws Exception {
        File tmp = new File(folder, ".tmp");
        delete(tmp);
        tmp.mkdirs();
        try (ZipInputStream z = new ZipInputStream(zip)) {
            ZipEntry e;
            byte[] buf = new byte[4096];
            long total = 0;
            while ((e = z.getNextEntry()) != null) {
                if (e.isDirectory()) continue;
                File out = new File(tmp, e.getName()).getCanonicalFile();
                if (!out.getPath().startsWith(tmp.getCanonicalPath() + File.separator))
                    throw new IOException("unsafe path in zip");
                out.getParentFile().mkdirs();
                try (OutputStream o = new FileOutputStream(out)) {
                    int n;
                    while ((n = z.read(buf)) > 0) {
                        if ((total += n) > 10_000_000) throw new IOException("plugin is too large");
                        o.write(buf, 0, n);
                    }
                }
            }
        }
        JSONObject j = info(tmp);
        File dir = new File(folder, j.getString("uuid"));
        delete(dir); // same uuid = update
        if (!tmp.renameTo(dir)) throw new IOException("cannot install plugin");
        return j.getString("name");
    }

    static void delete(File f) {
        File[] inside = f.listFiles();
        if (inside != null) for (File c : inside) delete(c);
        f.delete();
    }
}
