package com.cjl.app;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import com.cjl.Shell;

public class MainActivity extends Activity {
    private Shell shell;
    private LinearLayout root;
    private LinearLayout home, halamanTerminal;
    private EditText editor;
    private TextView tombolPlay;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        shell = new Shell(getFilesDir());
        shell.input = this::ask;
        shell.light = level -> runOnUiThread(() -> {
            android.view.WindowManager.LayoutParams layar = getWindow().getAttributes();
            layar.screenBrightness = Math.max(level.floatValue() / 100f, 0.01f);
            getWindow().setAttributes(layar);
        });
        shell.browser = url -> runOnUiThread(() -> {
            try {
                startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)));
            } catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(this, "tidak ada browser", Toast.LENGTH_LONG).show();
            }
        });
        shell.download = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS);
        if (android.os.Build.VERSION.SDK_INT < 30)
            requestPermissions(new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);

        getWindow().setStatusBarColor(0xFF161B22);
        getWindow().setNavigationBarColor(0xFF0D1117);

        // halaman utama: editor satu layar penuh
        editor = new EditText(this);
        editor.setTypeface(Typeface.MONOSPACE);
        editor.setTextSize(15);
        editor.setTextColor(0xFFE6EDF3);
        editor.setBackgroundColor(0xFF0D1117);
        editor.setPadding(dp(14), dp(14), dp(14), dp(14));
        editor.setGravity(android.view.Gravity.TOP);
        editor.setHorizontallyScrolling(true);
        editor.setInputType(android.text.InputType.TYPE_CLASS_TEXT
            | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
            | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        editor.setText("Func_():\n  name = Freeakpe-(\"enter name: \") .f\n  Send.get#<< \"hello: \":\"+ name +\" <<#");
        LinearLayout utama = halaman("CJL", "☰", v -> bukaMenu(), "▶");
        utama.addView(editor, new LinearLayout.LayoutParams(-1, 0, 1));

        // halaman output
        LinearLayout output = halaman("Output", "←", v -> tampil(home), null);
        TextView hasil = layarHitam();
        ScrollView gulung = new ScrollView(this);
        gulung.addView(hasil);
        output.addView(gulung, new LinearLayout.LayoutParams(-1, 0, 1));

        // halaman terminal
        halamanTerminal = halaman("Terminal", "←", v -> tampil(home), null);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), 0, dp(14), dp(14));
        terminal("Terminal 1 · Library & Marketplace", "baypass install name");
        terminal("Terminal 2 · Run", "cjl run main.cjl");
        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        halamanTerminal.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        home = utama;
        tombolPlay.setOnClickListener(v -> {
            tampil(output);
            hasil.setText("");
            try {
                shell.save("main.cjl", editor.getText().toString());
                new Thread(() -> {
                    String isi = shell.exec("cjl run main.cjl");
                    runOnUiThread(() -> hasil.setText(isi));
                }).start();
            } catch (Exception e) {
                hasil.setText("ERROR: " + e.getMessage());
            }
        });
        tampil(home);
    }

    private LinearLayout halaman(String judul, String kiri, android.view.View.OnClickListener aksi, String kanan) {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(0xFF0D1117);
        page.setFitsSystemWindows(true);
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(android.view.Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(0xFF161B22);
        bar.setPadding(dp(6), dp(6), dp(10), dp(6));
        TextView nav = tombol(kiri, 24, 0x00000000);
        nav.setOnClickListener(aksi);
        bar.addView(nav, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView t = tombol(judul, 20, 0x00000000);
        t.setGravity(android.view.Gravity.CENTER_VERTICAL);
        t.setPadding(dp(8), 0, 0, 0);
        bar.addView(t, new LinearLayout.LayoutParams(0, dp(48), 1));
        if (kanan != null) {
            tombolPlay = tombol(kanan, 22, 0xFF238636);
            bar.addView(tombolPlay, new LinearLayout.LayoutParams(dp(56), dp(44)));
        }
        page.addView(bar);
        return page;
    }

    private TextView tombol(String isi, int ukuran, int warna) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(ukuran);
        t.setTextColor(0xFFFFFFFF);
        t.setGravity(android.view.Gravity.CENTER);
        t.setBackground(kotak(warna));
        return t;
    }

    private TextView layarHitam() {
        TextView t = new TextView(this);
        t.setTypeface(Typeface.MONOSPACE);
        t.setTextSize(15);
        t.setTextColor(0xFF3FB950);
        t.setPadding(dp(14), dp(14), dp(14), dp(14));
        t.setTextIsSelectable(true);
        return t;
    }

    // menu garis tiga: berisi gambar terminal
    private void bukaMenu() {
        TextView ikon = tombol(">_\nTerminal", 22, 0xFF161B22);
        ikon.setTypeface(Typeface.MONOSPACE);
        ikon.setPadding(dp(24), dp(24), dp(24), dp(24));
        LinearLayout isi = new LinearLayout(this);
        isi.setOrientation(LinearLayout.VERTICAL);
        TextView plugin = tombol("🧩\nPlugins", 22, 0xFF161B22);
        plugin.setPadding(dp(24), dp(24), dp(24), dp(24));
        isi.addView(ikon);
        isi.addView(plugin);
        android.app.AlertDialog menu = new android.app.AlertDialog.Builder(this).create();
        ikon.setOnClickListener(v -> {
            menu.dismiss();
            tampil(halamanTerminal);
        });
        TextView bantuan = tombol("?\nHelp", 22, 0xFF161B22);
        bantuan.setPadding(dp(24), dp(24), dp(24), dp(24));
        isi.addView(bantuan);
        bantuan.setOnClickListener(v -> {
            menu.dismiss();
            LinearLayout page = halaman("Help", "←", x -> tampil(home), null);
            TextView layar = layarHitam();
            layar.setText(com.cjl.Help.TEXT);
            ScrollView gulung = new ScrollView(this);
            gulung.addView(layar);
            page.addView(gulung, new LinearLayout.LayoutParams(-1, 0, 1));
            tampil(page);
        });
        TextView pasar = tombol("🛒\nMarketplace", 22, 0xFF161B22);
        pasar.setPadding(dp(24), dp(16), dp(24), dp(16));
        isi.addView(pasar, 0);
        pasar.setOnClickListener(v -> {
            menu.dismiss();
            bukaMarket();
        });
        ScrollView bisaGeser = new ScrollView(this);
        bisaGeser.addView(isi);
        menu.setView(bisaGeser);
        plugin.setOnClickListener(v -> {
            menu.dismiss();
            bukaPlugin();
        });
        menu.show();
    }

    private java.io.File folderPlugin() {
        java.io.File f = new java.io.File(getFilesDir(), "plugins");
        f.mkdirs();
        return f;
    }

    private void bukaPlugin() {
        LinearLayout page = halaman("Plugins", "←", v -> tampil(home), null);
        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        daftar.setPadding(dp(14), dp(14), dp(14), dp(14));

        TextView impor = tombol("+ Import plugin (.zip)", 16, 0xFF238636);
        impor.setPadding(0, dp(12), 0, dp(12));
        impor.setOnClickListener(v -> {
            android.content.Intent pilih = new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);
            pilih.addCategory(android.content.Intent.CATEGORY_OPENABLE);
            pilih.setType("*/*");
            startActivityForResult(pilih, 7);
        });
        daftar.addView(impor);
        daftar.addView(teks("Tap: run · Hold: delete", 13, 0xFF8B949E));

        java.io.File[] isi = folderPlugin().listFiles();
        if (isi != null) for (java.io.File dir : isi) {
            org.json.JSONObject info;
            try {
                info = Plugins.info(dir);
            } catch (Exception e) {
                continue; // bukan plugin yang lengkap
            }
            String nama = info.optString("name");
            TextView item = teks(nama + "  v" + info.optString("version") + "  (" + info.optString("language") + ")", 16, 0xFFE6EDF3);
            android.graphics.Bitmap ikon = android.graphics.BitmapFactory.decodeFile(new java.io.File(dir, "icon_plugins.png").getPath());
            if (ikon != null) {
                android.graphics.drawable.BitmapDrawable d = new android.graphics.drawable.BitmapDrawable(getResources(), ikon);
                d.setBounds(0, 0, dp(40), dp(40));
                item.setCompoundDrawables(d, null, null, null);
                item.setCompoundDrawablePadding(dp(12));
            }
            item.setOnClickListener(v -> jalankanPlugin(dir, info.optString("main")));
            item.setOnLongClickListener(v -> {
                new android.app.AlertDialog.Builder(this).setTitle("Delete " + nama + "?")
                    .setPositiveButton("Delete", (d, w) -> { Plugins.delete(dir); bukaPlugin(); })
                    .setNegativeButton("Cancel", null).show();
                return true;
            });
            daftar.addView(item);
        }
        ScrollView gulung = new ScrollView(this);
        gulung.addView(daftar);
        page.addView(gulung, new LinearLayout.LayoutParams(-1, 0, 1));
        tampil(page);
    }

    @Override
    protected void onActivityResult(int kode, int hasil, android.content.Intent data) {
        if (kode != 7 || hasil != RESULT_OK || data == null) return;
        try (java.io.InputStream in = getContentResolver().openInputStream(data.getData())) {
            String nama = Plugins.install(in, folderPlugin());
            Toast.makeText(this, "installed: " + nama, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "not a valid plugin: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
        bukaPlugin();
    }

    private void jalankanPlugin(java.io.File dir, String main) {
        LinearLayout page = halaman("Plugin output", "←", v -> bukaPlugin(), null);
        TextView layar = layarHitam();
        ScrollView gulung = new ScrollView(this);
        gulung.addView(layar);
        page.addView(gulung, new LinearLayout.LayoutParams(-1, 0, 1));
        tampil(page);
        if (main.endsWith(".cjl")) {
            new Thread(() -> {
                String isi = shell.exec("cjl run plugins/" + dir.getName() + "/" + main);
                runOnUiThread(() -> layar.setText(isi));
            }).start();
        } else if (main.endsWith(".js")) {
            try {
                String kode = new String(java.nio.file.Files.readAllBytes(new java.io.File(dir, main).toPath()), "UTF-8");
                android.webkit.WebView web = new android.webkit.WebView(this);
                web.getSettings().setJavaScriptEnabled(true);
                web.setWebChromeClient(new android.webkit.WebChromeClient() {
                    @Override
                    public boolean onConsoleMessage(android.webkit.ConsoleMessage c) {
                        layar.append(c.message() + "\n");
                        return true;
                    }
                });
                web.setWebViewClient(new android.webkit.WebViewClient() {
                    @Override
                    public void onPageFinished(android.webkit.WebView v, String url) {
                        v.evaluateJavascript(kode, null);
                    }
                });
                page.addView(web, new LinearLayout.LayoutParams(1, 1)); // hanya untuk menjalankan JS
                web.loadData("<html></html>", "text/html", "UTF-8");
            } catch (java.io.IOException e) {
                layar.setText("cannot open " + main);
            }
        } else layar.setText("Python plugins are not supported yet");
    }

    private void pesan(String isi) {
        Toast.makeText(this, isi, Toast.LENGTH_LONG).show();
    }

    private void bukaMarket() {
        LinearLayout page = halaman("Marketplace", "←", v -> tampil(home), "+");
        tombolPlay.setOnClickListener(v -> kirimKode());
        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        daftar.setPadding(dp(14), dp(14), dp(14), dp(14));
        TextView status = teks("Loading...", 14, 0xFF8B949E);
        daftar.addView(status);
        ScrollView gulung = new ScrollView(this);
        gulung.addView(daftar);
        page.addView(gulung, new LinearLayout.LayoutParams(-1, 0, 1));
        tampil(page);

        new Thread(() -> {
            try {
                java.util.List<String> names = shell.market();
                runOnUiThread(() -> {
                    status.setText(names.isEmpty() ? "Nothing here yet. Press + to add." : "Tap to view the code");
                    for (String nama : names) {
                        TextView item = teks("📄  " + nama, 18, 0xFFE6EDF3);
                        item.setOnClickListener(v -> lihatKode(nama));
                        daftar.addView(item);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> status.setText("Cannot load marketplace. Check your internet."));
            }
        }).start();
    }

    // kode ditampilkan dulu supaya bisa dibaca sebelum dipakai
    private void lihatKode(String nama) {
        new Thread(() -> {
            try {
                String kode = shell.view(nama);
                boolean program = kode.contains("Func_():");
                runOnUiThread(() -> new android.app.AlertDialog.Builder(this)
                    .setTitle(nama)
                    .setMessage(kode)
                    .setPositiveButton(program ? "Open in editor" : "Install library", (d, w) -> {
                        if (program) {
                            editor.setText(kode);
                            tampil(home);
                        } else try {
                            shell.installLibrary(nama, kode);
                            pesan("installed. Use: kip@ " + nama);
                        } catch (java.io.IOException e) {
                            pesan("cannot install");
                        }
                    })
                    .setNegativeButton("Close", null)
                    .show());
            } catch (Exception e) {
                runOnUiThread(() -> pesan("cannot download " + nama));
            }
        }).start();
    }

    // membuka GitHub dengan kode sudah terisi; pemilik market yang menyetujui
    private void kirimKode() {
        EditText nama = new EditText(this);
        nama.setHint("name_of_your_code");
        new android.app.AlertDialog.Builder(this)
            .setTitle("Share the code in your editor")
            .setView(nama)
            .setPositiveButton("Continue", (d, w) -> {
                String n = nama.getText().toString().trim();
                if (!n.matches("[A-Za-z0-9_-]+")) {
                    pesan("use letters, numbers, _ or -");
                    return;
                }
                try {
                    String kode = editor.getText().toString();
                    String web = shell.server()
                        .replace("raw.githubusercontent.com", "github.com")
                        .replaceFirst("(github\\.com/[^/]+/[^/]+)/", "$1/new/")
                        .replaceAll("/$", "") + "?filename=" + n + ".cjl";
                    String isi = android.net.Uri.encode(kode);
                    if (isi.length() < 6000) web += "&value=" + isi;
                    else {
                        ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                            .setPrimaryClip(android.content.ClipData.newPlainText("code", kode));
                        pesan("code copied, paste it on GitHub");
                    }
                    startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse(web)));
                } catch (Exception e) {
                    pesan("cannot open GitHub");
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void tampil(LinearLayout page) {
        setContentView(page);
        page.requestApplyInsets();
    }

    @Override
    public void onBackPressed() {
        if (home.getParent() == null) tampil(home);
        else super.onBackPressed();
    }

    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }

    private android.graphics.drawable.GradientDrawable kotak(int warna) {
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setColor(warna);
        g.setCornerRadius(dp(10));
        return g;
    }

    private TextView teks(String isi, int ukuran, int warna) {
        TextView t = new TextView(this);
        t.setText(isi);
        t.setTextSize(ukuran);
        t.setTextColor(warna);
        t.setPadding(dp(2), dp(12), 0, dp(6));
        return t;
    }

    private TextView terminal(String title, String hint) {
        root.addView(teks(title, 13, 0xFF8B949E));
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(kotak(0xFF010409));
        box.setPadding(dp(12), dp(10), dp(12), dp(4));
        TextView out = new TextView(this);
        out.setTypeface(Typeface.MONOSPACE);
        out.setTextSize(13);
        out.setTextColor(0xFF3FB950);
        out.setMinLines(4);
        out.setTextIsSelectable(true);
        EditText in = new EditText(this);
        in.setHint("$ " + hint);
        in.setTypeface(Typeface.MONOSPACE);
        in.setTextSize(13);
        in.setTextColor(0xFFE6EDF3);
        in.setHintTextColor(0xFF6E7681);
        in.setSingleLine();
        in.setImeOptions(EditorInfo.IME_ACTION_GO);
        in.setOnEditorActionListener((v, id, ev) -> {
            send(in.getText().toString(), out);
            in.setText("");
            return true;
        });
        box.addView(out);
        box.addView(in);
        root.addView(box);
        return out;
    }

    private void send(String cmd, TextView out) {
        out.append("$ " + (cmd.trim().startsWith("export ") ? "export ***" : cmd) + "\n"); // key disembunyikan
        new Thread(() -> {
            String result = shell.exec(cmd);
            runOnUiThread(() -> out.append(result + "\n"));
        }).start();
    }

    // dipanggil dari thread program, menunggu jawaban pengguna
    private String ask(String prompt) {
        java.util.concurrent.ArrayBlockingQueue<String> answer = new java.util.concurrent.ArrayBlockingQueue<>(1);
        runOnUiThread(() -> {
            EditText field = new EditText(this);
            new android.app.AlertDialog.Builder(this)
                .setTitle(prompt)
                .setView(field)
                .setCancelable(false)
                .setPositiveButton("OK", (d, w) -> answer.add(field.getText().toString()))
                .show();
        });
        try {
            return answer.take();
        } catch (InterruptedException e) {
            return "";
        }
    }
}
