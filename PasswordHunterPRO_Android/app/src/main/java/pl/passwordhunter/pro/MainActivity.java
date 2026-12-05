package pl.passwordhunter.pro;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.model.FileHeader;

public class MainActivity extends Activity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private TextView status;
    private EditText passwordInput, hashInput;
    private Uri zipUri, dictUri;
    private TextView zipLabel, dictLabel;
    private static final int PICK_ZIP = 10, PICK_DICT = 11;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        showHome();
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
    private TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setTextColor(0xFF182230);
        return t;
    }
    private Button button(String value) {
        Button b = new Button(this); b.setText(value); return b;
    }
    private LinearLayout page(String title, String subtitle) {
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPadding(dp(20), dp(24), dp(20), dp(20));
        outer.setBackgroundColor(0xFFF4F7FB);
        TextView h = text(title, 26, true); outer.addView(h);
        TextView s = text(subtitle, 14, false);
        s.setTextColor(0xFF526174); s.setPadding(0, dp(5), 0, dp(18)); outer.addView(s);
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        outer.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(outer);
        return content;
    }
    private void add(LinearLayout box, View v) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(10); box.addView(v, p);
    }
    private EditText edit(String hint, boolean multi) {
        EditText e = new EditText(this); e.setHint(hint);
        e.setSingleLine(!multi);
        if (multi) e.setMinLines(3);
        e.setPadding(dp(12), dp(8), dp(12), dp(8));
        e.setBackgroundColor(0xFFFFFFFF);
        return e;
    }
    private void showHome() {
        LinearLayout c = page("PasswordHunter PRO", "Narzędzia offline • Android");
        add(c, text("Wybierz moduł. Pracuj wyłącznie na własnych plikach i danych.", 15, false));
        Button strength = button("1  •  Tester siły hasła");
        strength.setOnClickListener(v -> showStrength()); add(c, strength);
        Button hashes = button("2  •  Audyt formatu hashy");
        hashes.setOnClickListener(v -> showHash()); add(c, hashes);
        Button zip = button("3  •  Odzyskiwanie własnego ZIP");
        zip.setOnClickListener(v -> showZip()); add(c, zip);
        add(c, text("Prywatność: analiza odbywa się lokalnie na urządzeniu. Aplikacja nie łączy się z kontami internetowymi i nie wysyła haseł.", 13, false));
    }
    private void showStrength() {
        LinearLayout c = page("Tester siły hasła", "Wpisane hasło jest analizowane lokalnie i nie jest zapisywane.");
        passwordInput = edit("Wpisz hasło do oceny", false);
        passwordInput.setInputType(0x00000081);
        add(c, passwordInput);
        status = text("", 15, false); add(c, status);
        Button run = button("Oceń hasło");
        run.setOnClickListener(v -> {
            String p = passwordInput.getText().toString();
            if (p.isEmpty()) { status.setText("Wpisz hasło."); return; }
            int classes = 0, alphabet = 0;
            if (p.matches("(?s).*\\p{Lower}.*")) { classes++; alphabet += 26; }
            if (p.matches("(?s).*\\p{Upper}.*")) { classes++; alphabet += 26; }
            if (p.matches("(?s).*\\d.*")) { classes++; alphabet += 10; }
            if (p.matches("(?s).*[^\\p{Alnum}].*")) { classes++; alphabet += 33; }
            int score = Math.min(40, p.length()*4) + classes*10;
            if (p.chars().distinct().count() == p.length()) score += 10;
            String low = p.toLowerCase(Locale.ROOT);
            if (low.matches("password|password123|123456|123456789|qwerty|admin|letmein|welcome|iloveyou")) score = 5;
            if (low.matches(".*(0123|1234|2345|abcd|qwer|asdf).*")) score -= 15;
            score = Math.max(0, Math.min(100, score));
            String rating = score < 25 ? "Bardzo słabe" : score < 45 ? "Słabe" : score < 70 ? "Średnie" : score < 85 ? "Mocne" : "Bardzo mocne";
            double entropy = alphabet > 0 ? p.length() * (Math.log(alphabet)/Math.log(2)) : 0;
            status.setText("Ocena orientacyjna: " + rating + " (" + score + "/100)\\nSzacowana entropia: " + String.format(Locale.US,"%.1f",entropy) + " bitów\\n\\nZalecenie: używaj unikalnych haseł o długości co najmniej 14–16 znaków i menedżera haseł.");
        });
        add(c, run);
        Button back = button("Wróć"); back.setOnClickListener(v -> showHome()); add(c, back);
    }
    private void showHash() {
        LinearLayout c = page("Audyt hashy", "Rozpoznanie jest orientacyjne — sama długość nie potwierdza algorytmu.");
        hashInput = edit("Wklej ciąg szesnastkowy", false); add(c, hashInput);
        status = text("", 15, false); add(c, status);
        Button run = button("Sprawdź format");
        run.setOnClickListener(v -> {
            String h = hashInput.getText().toString().trim().toLowerCase(Locale.ROOT);
            if (!h.matches("[0-9a-f]+")) { status.setText("Nieprawidłowy format. Oczekiwano znaków 0–9 i a–f."); return; }
            String label;
            switch(h.length()) {
                case 32: label = "Możliwy MD5 — przestarzały, niezalecany."; break;
                case 40: label = "Możliwy SHA-1 — przestarzały do zastosowań bezpieczeństwa."; break;
                case 64: label = "Możliwy SHA-256."; break;
                case 96: label = "Możliwy SHA-384."; break;
                case 128: label = "Możliwy SHA-512."; break;
                default: label = "Nieznany lub niestandardowy format.";
            }
            status.setText(label + "\\nHashy nie da się odszyfrować. Wiele algorytmów może mieć podobny zapis.");
        });
        add(c, run);
        Button back = button("Wróć"); back.setOnClickListener(v -> showHome()); add(c, back);
    }
    private void showZip() {
        LinearLayout c = page("Odzyskiwanie własnego ZIP", "Testuje hasła z wybranego pliku tekstowego. Tylko własne archiwa.");
        zipLabel = text("Nie wybrano archiwum ZIP.", 14, false); add(c, zipLabel);
        Button pickZip = button("Wybierz archiwum ZIP");
        pickZip.setOnClickListener(v -> choose(PICK_ZIP, "application/zip")); add(c, pickZip);
        dictLabel = text("Nie wybrano słownika TXT.", 14, false); add(c, dictLabel);
        Button pickDict = button("Wybierz słownik TXT");
        pickDict.setOnClickListener(v -> choose(PICK_DICT, "text/plain")); add(c, pickDict);
        status = text("", 14, false); add(c, status);
        Button start = button("Rozpocznij test słownika");
        start.setOnClickListener(v -> runZipAudit()); add(c, start);
        Button back = button("Wróć"); back.setOnClickListener(v -> showHome()); add(c, back);
    }
    private void choose(int code, String mime) {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE); i.setType(mime);
        startActivityForResult(i, code);
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        if (request == PICK_ZIP) { zipUri = data.getData(); zipLabel.setText("Archiwum: " + zipUri.getLastPathSegment()); }
        if (request == PICK_DICT) { dictUri = data.getData(); dictLabel.setText("Słownik: " + dictUri.getLastPathSegment()); }
    }
    private File copyToCache(Uri uri, String name) throws Exception {
        File out = new File(getCacheDir(), name);
        try (InputStream in = getContentResolver().openInputStream(uri);
             OutputStream os = new FileOutputStream(out)) {
            if (in == null) throw new IOException("Nie można odczytać wybranego pliku.");
            byte[] buf = new byte[8192]; int n;
            while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
        }
        return out;
    }
    private void runZipAudit() {
        if (zipUri == null || dictUri == null) { status.setText("Najpierw wybierz archiwum ZIP i słownik TXT."); return; }
        status.setText("Test trwa… Nie zamykaj aplikacji.");
        worker.execute(() -> {
            String result;
            try {
                File archive = copyToCache(zipUri, "selected.zip");
                File dictionary = copyToCache(dictUri, "dictionary.txt");
                ZipFile zf = new ZipFile(archive);
                if (!zf.isValidZipFile()) throw new IOException("Wybrany plik nie jest prawidłowym ZIP.");
                java.util.List<FileHeader> headers = zf.getFileHeaders();
                FileHeader target = null;
                for (FileHeader h : headers) if (h.isEncrypted()) { target = h; break; }
                if (target == null) throw new IOException("Nie znaleziono zaszyfrowanego wpisu w archiwum.");
                long tested = 0; String found = null;
                try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(dictionary), "UTF-8"))) {
                    String candidate;
                    while ((candidate = br.readLine()) != null) {
                        if (candidate.isEmpty()) continue;
                        tested++;
                        try {
                            ZipFile attempt = new ZipFile(archive, candidate.toCharArray());
                            FileHeader h = attempt.getFileHeader(target.getFileName());
                            try (InputStream is = attempt.getInputStream(h)) { is.read(); }
                            found = candidate; break;
                        } catch (Exception wrong) { /* następny wpis słownika */ }
                        if (tested % 250 == 0) {
                            final long count = tested;
                            runOnUiThread(() -> status.setText("Sprawdzono wpisów: " + count));
                        }
                    }
                }
                result = found != null ? "Znaleziono hasło do własnego archiwum: " + found + "\\nSprawdzono wpisów: " + tested
                        : "Nie znaleziono hasła w słowniku.\\nSprawdzono wpisów: " + tested;
            } catch (Exception e) { result = "Błąd: " + e.getMessage(); }
            final String output = result;
            runOnUiThread(() -> status.setText(output));
        });
    }
    @Override protected void onDestroy() { worker.shutdownNow(); super.onDestroy(); }
}
