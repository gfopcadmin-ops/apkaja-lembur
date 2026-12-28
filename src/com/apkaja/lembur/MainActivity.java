package com.apkaja.lembur;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Kalkulator Lembur & THR - APK Aja (com.apkaja.lembur)
 * Upah sejam = upah sebulan / 173 (PP 35/2021 Pasal 32).
 * Hari kerja: jam ke-1 x1,5, jam berikutnya x2 (Pasal 31 ayat 1).
 * Hari istirahat mingguan/libur resmi:
 *   - pola 5 hari kerja: jam 1-8 x2, jam 9 x3, jam 10-12 x4
 *   - pola 6 hari kerja: jam 1-7 x2, jam 8 x3, jam 9-11 x4
 * THR: masa kerja >= 12 bulan dapat 1x upah sebulan; 1-11 bulan prorata (masa/12).
 * Offline, tanpa iklan, tanpa izin.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF0B1B14;
    private static final int CARD = 0xFF14291F;
    private static final int ACCENT = 0xFF2ECC71;
    private static final int GOLD = 0xFFE9C46A;
    private static final int TEXT = 0xFFF2F7F4;
    private static final int MUTED = 0xFF8FA79C;
    private static final int DARK = 0xFF06231A;

    private SharedPreferences prefs;
    private EditText inUpah, inJamKerja, inJamLibur, inMasa;
    private RadioGroup rgPola;
    private RadioButton rb5, rb6;
    private TextView tvBig, tvDetail;

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable round(int fill, int stroke, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(radiusDp));
        if (stroke != 0) g.setStroke(dp(1.2f), stroke);
        return g;
    }

    private TextView label(String s, int color, float size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private EditText num(String hint, String value, boolean decimal) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setInputType(decimal ? InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL : InputType.TYPE_CLASS_NUMBER);
        e.setTextColor(TEXT);
        e.setHintTextColor(0xFF6B8579);
        e.setTextSize(17);
        e.setSingleLine(true);
        e.setBackground(round(0xFF0D211A, 0x332ECC71, 12));
        e.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 1);
        lp.leftMargin = dp(3);
        lp.rightMargin = dp(3);
        e.setLayoutParams(lp);
        return e;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("lembur", MODE_PRIVATE);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(24));
        sv.addView(root);

        root.addView(label("Kalkulator Lembur & THR", GOLD, 23, true));
        root.addView(label("Rumus 1/173 \u2022 PP 35/2021 \u2022 THR prorata \u2014 offline, tanpa iklan, tanpa izin", MUTED, 12, false));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(CARD, 0, 22));
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(18);
        root.addView(card, clp);

        card.addView(label("1. Upah sebulan (Rp)", TEXT, 15, true));
        card.addView(label("Upah pokok + tunjangan tetap. Contoh: 5000000", MUTED, 12, false));
        LinearLayout r1 = new LinearLayout(this);
        r1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r1lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r1lp.topMargin = dp(6);
        card.addView(r1, r1lp);
        inUpah = num("5000000", prefs.getString("upah", ""), false);
        r1.addView(inUpah);

        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(14);
        card.addView(label("2. Jam lembur di hari kerja", TEXT, 15, true), tlp);
        LinearLayout r2 = new LinearLayout(this);
        r2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r2lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2lp.topMargin = dp(6);
        card.addView(r2, r2lp);
        inJamKerja = num("2", prefs.getString("jk", ""), true);
        r2.addView(inJamKerja);

        LinearLayout.LayoutParams tlp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp2.topMargin = dp(14);
        card.addView(label("3. Jam lembur di hari libur / akhir pekan", TEXT, 15, true), tlp2);
        LinearLayout r3 = new LinearLayout(this);
        r3.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r3lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r3lp.topMargin = dp(6);
        card.addView(r3, r3lp);
        inJamLibur = num("0", prefs.getString("jl", ""), true);
        r3.addView(inJamLibur);

        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.topMargin = dp(12);
        card.addView(label("Pola hari kerja", TEXT, 15, true), plp);
        rgPola = new RadioGroup(this);
        rgPola.setOrientation(RadioGroup.HORIZONTAL);
        rb5 = new RadioButton(this);
        rb5.setText("5 hari kerja");
        rb5.setTextColor(TEXT);
        rb5.setTextSize(14);
        rb5.setButtonTintList(ColorStateList.valueOf(ACCENT));
        rb6 = new RadioButton(this);
        rb6.setText("6 hari kerja");
        rb6.setTextColor(TEXT);
        rb6.setTextSize(14);
        rb6.setButtonTintList(ColorStateList.valueOf(ACCENT));
        rgPola.addView(rb5);
        rgPola.addView(rb6);
        card.addView(rgPola);
        if ("6".equals(prefs.getString("pola", "5"))) rb6.setChecked(true); else rb5.setChecked(true);

        LinearLayout.LayoutParams tlp3 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp3.topMargin = dp(14);
        card.addView(label("4. Masa kerja untuk THR (bulan)", TEXT, 15, true), tlp3);
        card.addView(label("Isi 12 atau lebih jika sudah bekerja minimal 1 tahun.", MUTED, 12, false));
        LinearLayout r4 = new LinearLayout(this);
        r4.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r4lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r4lp.topMargin = dp(6);
        card.addView(r4, r4lp);
        inMasa = num("12", prefs.getString("masa", ""), true);
        r4.addView(inMasa);

        TextView btn = label("Hitung Lembur & THR", DARK, 17, true);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(round(ACCENT, 0, 16));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
        blp.topMargin = dp(18);
        card.addView(btn, blp);
        btn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { hitung(); }
        });

        LinearLayout res = new LinearLayout(this);
        res.setOrientation(LinearLayout.VERTICAL);
        res.setBackground(round(0xFF0D211A, 0x552ECC71, 22));
        res.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(16);
        root.addView(res, rlp);
        res.addView(label("Hasil", GOLD, 12, true));
        tvBig = label("\u2014", TEXT, 20, true);
        LinearLayout.LayoutParams vblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vblp.topMargin = dp(4);
        res.addView(tvBig, vblp);
        tvDetail = label("Isi upah bulanan lalu tekan Hitung.", MUTED, 13, false);
        tvDetail.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(8);
        res.addView(tvDetail, dlp);

        LinearLayout note = new LinearLayout(this);
        note.setOrientation(LinearLayout.VERTICAL);
        note.setBackground(round(CARD, 0, 18));
        note.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = dp(14);
        root.addView(note, nlp);
        note.addView(label("Aturan yang dipakai", TEXT, 14, true));
        TextView nt = label("\u2022 Upah sejam = upah sebulan \u00f7 173.\n"
                + "\u2022 Lembur hari kerja: jam ke-1 = 1,5\u00d7 upah sejam, jam berikutnya = 2\u00d7.\n"
                + "\u2022 Lembur hari istirahat mingguan/libur resmi, pola 5 hari kerja: jam 1\u20138 = 2\u00d7, jam 9 = 3\u00d7, jam 10\u201312 = 4\u00d7.\n"
                + "\u2022 Pola 6 hari kerja: jam 1\u20137 = 2\u00d7, jam 8 = 3\u00d7, jam 9\u201311 = 4\u00d7.\n"
                + "\u2022 Batas lembur 4 jam/hari dan 18 jam/minggu.\n"
                + "\u2022 THR: masa kerja \u226512 bulan = 1\u00d7 upah sebulan; 1\u201311 bulan = (masa kerja \u00f7 12) \u00d7 upah sebulan.", MUTED, 13, false);
        nt.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams ntlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ntlp.topMargin = dp(6);
        note.addView(nt, ntlp);
        TextView dis = label("Hasil adalah estimasi sesuai PP 35/2021 (Pasal 31\u201332) dan Permenaker 6/2016. Kebijakan perusahaan atau perjanjian kerja bisa berbeda.", 0xFFB8C7BF, 12, false);
        LinearLayout.LayoutParams dislp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dislp.topMargin = dp(8);
        note.addView(dis, dislp);

        TextView footer = label("APK Aja \u2022 apkaja.com \u2022 v1.0.0", 0xFF56706A, 11, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(18);
        root.addView(footer, flp);

        setContentView(sv);
        if (inUpah.getText().length() > 0) hitung();
    }

    private String rp(double v) {
        DecimalFormat df = new DecimalFormat("#,##0", new DecimalFormatSymbols(new Locale("in", "ID")));
        return "Rp" + df.format(Math.round(v));
    }

    private double numOr(String s, double dflt) {
        if (s == null) return dflt;
        s = s.trim().replace(',', '.');
        if (s.isEmpty()) return dflt;
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            return -1;
        }
    }

    /** Pengali untuk satu jam lembur di hari libur sesuai pola kerja. */
    private double faktorLibur(int jamKe, boolean limaHari) {
        if (limaHari) {
            if (jamKe <= 8) return 2;
            if (jamKe == 9) return 3;
            if (jamKe <= 12) return 4;
            return 0;
        } else {
            if (jamKe <= 7) return 2;
            if (jamKe == 8) return 3;
            if (jamKe <= 11) return 4;
            return 0;
        }
    }

    private void hitung() {
        String su = inUpah.getText().toString().trim();
        if (su.isEmpty()) {
            tvBig.setText("Isi upah dulu");
            tvDetail.setText("Masukkan upah sebulan (angka tanpa titik), misalnya 5000000.");
            return;
        }
        double upah;
        try {
            upah = Double.parseDouble(su);
        } catch (Exception e) {
            tvBig.setText("Upah tidak valid");
            tvDetail.setText("Masukkan angka saja, misalnya 5000000.");
            return;
        }
        if (upah <= 0) {
            tvBig.setText("Upah tidak valid");
            tvDetail.setText("Upah sebulan harus lebih dari 0.");
            return;
        }
        double jk = numOr(inJamKerja.getText().toString(), 0);
        double jl = numOr(inJamLibur.getText().toString(), 0);
        double masa = numOr(inMasa.getText().toString(), 0);
        if (jk < 0 || jl < 0 || masa < 0) {
            tvBig.setText("Angka tidak valid");
            tvDetail.setText("Jam lembur dan masa kerja diisi angka (boleh desimal memakai titik).");
            return;
        }
        boolean lima = rgPola.getCheckedRadioButtonId() != rb6.getId();

        double sejam = upah / 173.0;
        // Lembur hari kerja
        double lemburKerja = 0;
        int jamKerjaBatas = (int) Math.floor(jk + 1e-9);
        for (int i = 1; i <= jamKerjaBatas; i++) {
            lemburKerja += sejam * (i == 1 ? 1.5 : 2.0);
        }
        double sisa = jk - jamKerjaBatas;
        if (sisa > 0.0001) lemburKerja += sejam * 2.0 * sisa;

        // Lembur hari libur
        double lemburLibur = 0;
        int maxLibur = lima ? 12 : 11;
        int penuh = (int) Math.floor(jl + 1e-9);
        int terpakai = 0;
        for (int i = 1; i <= penuh; i++) {
            double f = faktorLibur(i, lima);
            if (f > 0) { lemburLibur += sejam * f; terpakai = i; }
        }
        double sisaLibur = jl - penuh;
        if (sisaLibur > 0.0001 && terpakai < maxLibur) {
            lemburLibur += sejam * faktorLibur(terpakai + 1, lima) * sisaLibur;
        }
        boolean liburLewat = jl > maxLibur + 1e-6;

        // THR
        double thr = 0;
        String thrNote;
        if (masa >= 12) { thr = upah; thrNote = "1\u00d7 upah sebulan (masa kerja \u226512 bulan)"; }
        else if (masa >= 1) { thr = upah * masa / 12.0; thrNote = "prorata (" + trim(masa) + " \u00f7 12) \u00d7 upah"; }
        else { thrNote = "belum berhak (masa kerja kurang dari 1 bulan)"; }

        prefs.edit().putString("upah", su).putString("jk", inJamKerja.getText().toString())
                .putString("jl", inJamLibur.getText().toString()).putString("masa", inMasa.getText().toString())
                .putString("pola", rb6.isChecked() ? "6" : "5").apply();

        double totalLembur = lemburKerja + lemburLibur;
        tvBig.setText("Total lembur: " + rp(totalLembur));
        StringBuilder sb = new StringBuilder();
        sb.append("Upah sejam (1/173): ").append(rp(sejam)).append("\n");
        sb.append("Lembur hari kerja (").append(trim(jk)).append(" jam): ").append(rp(lemburKerja)).append("\n");
        sb.append("Lembur hari libur (").append(trim(jl)).append(" jam, pola ").append(lima ? "5" : "6").append(" hari): ").append(rp(lemburLibur)).append("\n");
        if (liburLewat) sb.append("  \u26a0 Jam libur melebihi batas ").append(maxLibur).append(" jam/hari (kelebihannya tidak dihitung).\n");
        sb.append("THR: ").append(rp(thr)).append(" \u2014 ").append(thrNote).append("\n");
        sb.append("Total lembur + THR: ").append(rp(totalLembur + thr));
        tvDetail.setText(sb.toString());
    }

    private String trim(double v) {
        if (Math.abs(v - Math.rint(v)) < 1e-9) return String.valueOf((long) Math.rint(v));
        return String.valueOf(v).replace('.', ',');
    }
}