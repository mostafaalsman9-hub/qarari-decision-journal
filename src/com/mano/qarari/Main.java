package com.mano.qarari;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0B1020"), CARD = Color.parseColor("#161D38"), GOLD = Color.parseColor("#F5C451"),
            TXT = Color.parseColor("#EEF1FF"), SUB = Color.parseColor("#9AA3C7"), GREEN = Color.parseColor("#3DDC97"), RED = Color.parseColor("#FF6B7A");
    SharedPreferences sp; JSONArray data; LinearLayout list, stats;
    SimpleDateFormat fmt = new SimpleDateFormat("yyyy/MM/dd", Locale.US);

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int sp_, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(sp_); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); t.setGravity(Gravity.START); return t;
    }
    LinearLayout.LayoutParams lp(int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        sp = getSharedPreferences("d", 0);
        try { data = new JSONArray(sp.getString("items", "[]")); } catch (Exception e) { data = new JSONArray(); }
        FrameLayout root = new FrameLayout(this); root.setBackgroundColor(BG); root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        ScrollView sv = new ScrollView(this); sv.setFillViewport(true);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL); col.setPadding(dp(16), dp(40), dp(16), dp(110));
        TextView title = tv("⚖️ قراري", 30, GOLD, true); col.addView(title);
        col.addView(tv("سجّل قرارك، راجعه بعدين، وشوف دقة حكمك فعلاً", 14, SUB, false));
        stats = new LinearLayout(this); stats.setOrientation(LinearLayout.VERTICAL); stats.setPadding(dp(16), dp(16), dp(16), dp(16)); stats.setBackground(bg(Color.parseColor("#2A2F6B"), 20));
        col.addView(stats, lp(16));
        list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL); col.addView(list, lp(8));
        sv.addView(col); root.addView(sv);
        TextView fab = tv("＋ قرار جديد", 17, Color.parseColor("#1A1300"), true); fab.setGravity(Gravity.CENTER);
        fab.setBackground(bg(GOLD, 28)); fab.setPadding(dp(26), dp(14), dp(26), dp(14));
        FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL); fp.bottomMargin = dp(28);
        root.addView(fab, fp); fab.setOnClickListener(v -> addDialog());
        setContentView(root); render();
    }

    void save() { sp.edit().putString("items", data.toString()).apply(); render(); }

    void render() {
        stats.removeAllViews(); list.removeAllViews();
        int n = data.length(), rev = 0; double conf = 0, hit = 0; long now = System.currentTimeMillis(); int due = 0;
        for (int i = 0; i < n; i++) {
            JSONObject o = data.optJSONObject(i);
            if (o.optInt("res", -1) >= 0) { rev++; conf += o.optInt("conf"); hit += o.optInt("res") == 0 ? 100 : o.optInt("res") == 1 ? 50 : 0; }
            else if (o.optLong("due") <= now) due++;
        }
        stats.addView(tv("📊 " + n + " قرار  •  ✅ " + rev + " تمت مراجعته  •  ⏰ " + due + " مستحق", 14, TXT, true));
        if (rev > 0) {
            int c = (int) (conf / rev), h = (int) (hit / rev);
            stats.addView(tv("ثقتك المتوسطة: " + c + "٪   |   النتيجة الفعلية: " + h + "٪", 16, GOLD, true), lp(8));
            String m = c - h > 15 ? "تميل للثقة الزائدة. خفّف توقعاتك شوية." : h - c > 15 ? "حكمك أحسن من ثقتك. ثق في نفسك أكتر." : "ثقتك قريبة من الواقع. حكمك متوازن.";
            stats.addView(tv(m, 14, TXT, false), lp(4));
        } else stats.addView(tv("راجع أول قرار علشان تظهر دقتك.", 14, SUB, false), lp(8));
        if (n == 0) { TextView e = tv("🗒️\nمفيش قرارات لسه.\nاضغط ＋ وسجّل أول قرار.", 16, SUB, false); e.setGravity(Gravity.CENTER); list.addView(e, lp(40)); }
        for (int i = n - 1; i >= 0; i--) {
            final int idx = i; JSONObject o = data.optJSONObject(i);
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(14), dp(16), dp(14)); c.setBackground(bg(CARD, 18));
            c.addView(tv(o.optString("t"), 17, TXT, true));
            int res = o.optInt("res", -1);
            String st = res >= 0 ? (res == 0 ? "✅ حصل زي ما توقعت" : res == 1 ? "🟡 حصل جزئياً" : "❌ ما حصلش") : (o.optLong("due") <= now ? "⏰ وقت المراجعة جه" : "🕐 المراجعة: " + fmt.format(new Date(o.optLong("due"))));
            TextView s = tv(st + "   •   ثقة " + o.optInt("conf") + "٪", 13, res == 0 ? GREEN : res == 2 ? RED : SUB, false); c.addView(s, lp(4));
            c.setOnClickListener(v -> detail(idx)); list.addView(c, lp(10));
        }
    }

    EditText input(String hint, boolean multi) {
        EditText e = new EditText(this); e.setHint(hint); e.setTextColor(TXT); e.setHintTextColor(SUB); e.setTextSize(15);
        e.setBackground(bg(Color.parseColor("#0F1530"), 12)); e.setPadding(dp(12), dp(10), dp(12), dp(10)); e.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        e.setGravity(Gravity.START | Gravity.TOP); if (multi) { e.setMinLines(2); } else e.setSingleLine(true); return e;
    }

    void addDialog() {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(18), dp(18), dp(18), dp(8)); f.setBackgroundColor(CARD); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final EditText t = input("القرار (مثال: أقبل وظيفة جديدة)", false), why = input("ليه؟ والبدائل اللي فكرت فيها", true), exp = input("إيه اللي تتوقع إنه يحصل؟", true);
        f.addView(t); f.addView(why, lp(8)); f.addView(exp, lp(8));
        final int[] conf = {70};
        final TextView ct = tv("ثقتك إن توقعك صح: 70٪", 14, GOLD, true); f.addView(ct, lp(10));
        SeekBar sb = new SeekBar(this); sb.setMax(100); sb.setProgress(70); f.addView(sb);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) { conf[0] = p; ct.setText("ثقتك إن توقعك صح: " + p + "٪"); }
            public void onStartTrackingTouch(SeekBar s) {} public void onStopTrackingTouch(SeekBar s) {} });
        f.addView(tv("راجع بعد:", 14, SUB, false), lp(8));
        final RadioGroup rg = new RadioGroup(this); rg.setOrientation(LinearLayout.HORIZONTAL);
        int[] days = {7, 30, 90}; String[] nm = {"أسبوع", "شهر", "٣ شهور"};
        for (int i = 0; i < 3; i++) { RadioButton r = new RadioButton(this); r.setText(nm[i]); r.setTextColor(TXT); r.setId(100 + i); rg.addView(r); }
        rg.check(101); f.addView(rg);
        ScrollView sv = new ScrollView(this); sv.addView(f);
        new AlertDialog.Builder(this).setView(sv).setPositiveButton("حفظ", (d, w) -> {
            if (t.getText().toString().trim().isEmpty()) { Toast.makeText(this, "اكتب القرار الأول", Toast.LENGTH_SHORT).show(); return; }
            try {
                JSONObject o = new JSONObject(); o.put("t", t.getText().toString().trim()); o.put("why", why.getText().toString().trim());
                o.put("exp", exp.getText().toString().trim()); o.put("conf", conf[0]); o.put("res", -1);
                o.put("due", System.currentTimeMillis() + days[rg.getCheckedRadioButtonId() - 100] * 86400000L);
                data.put(o); save();
            } catch (Exception e) {}
        }).setNegativeButton("إلغاء", null).show();
    }

    void detail(int idx) {
        JSONObject o = data.optJSONObject(idx);
        String msg = "💭 السبب والبدائل:\n" + o.optString("why", "-") + "\n\n🎯 توقعك:\n" + o.optString("exp", "-") + "\n\n📈 ثقتك: " + o.optInt("conf") + "٪";
        AlertDialog.Builder b = new AlertDialog.Builder(this).setTitle(o.optString("t")).setMessage(msg);
        if (o.optInt("res", -1) < 0) {
            b.setPositiveButton("✅ حصل", (d, w) -> setRes(idx, 0)).setNeutralButton("🟡 جزئياً", (d, w) -> setRes(idx, 1)).setNegativeButton("❌ ما حصلش", (d, w) -> setRes(idx, 2));
        } else b.setPositiveButton("حذف", (d, w) -> { data.remove(idx); save(); }).setNegativeButton("إغلاق", null);
        AlertDialog ad = b.create(); ad.getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL); ad.show();
    }

    void setRes(int idx, int r) { try { data.optJSONObject(idx).put("res", r); } catch (Exception e) {} save(); }
}
