package com.sajid.app;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import java.util.Calendar;
import java.util.Locale;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Vibrator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.media.AudioManager;
import android.media.ToneGenerator;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout root, content, nav, pageContent;
    private int page = 0;
    private boolean dark = false, vibration = true, sound = false;
    private boolean running = false, paused = false;
    private boolean reminderEnabled = false;
    private int reminderHour = 8, reminderMinute = 0;
    private int tasbeeh = 0, remaining = 4, phase = 0;
    private String selectedDhikr = "سبحان الله";
    private CountDownTimer timer;
    private TextView breathPhase, breathTimer, breathDhikr, tasbeehNumber;
    private Button breathStart;
    private final String[] adhkar = {"سبحان الله", "الحمد لله", "لا إله إلا الله", "الله أكبر", "أستغفر الله", "اللهم صلِّ وسلم على نبينا محمد"};

    private int bg, surface, text, muted, accent, accentSoft, line;
    private int runAccent, runAccentSoft, runBorder;

    private CountDownTimer muscleTimer;
    private TextView muscleTitle, musclePhaseLabel, muscleCountdown, muscleInstruction;
    private ImageView muscleImage;
    private LinearLayout muscleSelector;
    private Button muscleStart;
    private boolean muscleRunning = false, musclePaused = false;
    private int muscleIndex = 0, musclePhase = 0, muscleRemaining = 5;
    private final String[] muscleNames = {"الفك", "الصدر", "الذراعان", "الساقان والقدمان"};
    private final String[] muscleInstructions = {
        "أطبق الفك بلطف دون ضغط على الأسنان، ثم أرخِ عضلات الوجه.",
        "شد خفيف ومريح لعضلات الصدر دون حبس النفس، ثم اتركها تسترخي.",
        "شد عضلات الذراعين بلطف دون إجهاد أو ألم، ثم أرخِهما.",
        "شد عضلات الساقين والقدمين بلطف دون تشنج، ثم أرخِهما."
    };

    // Running Calculator state
    private float totalRunKm = 0f;
    private int totalRunMinutes = 0;
    private int totalRunCalories = 0;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("sajid_prefs", MODE_PRIVATE);
        reminderEnabled = prefs.getBoolean("reminder_enabled", false);
        reminderHour = prefs.getInt("reminder_hour", 8);
        reminderMinute = prefs.getInt("reminder_minute", 0);
        createNotificationChannel();
        requestNotificationPermission();
        if (reminderEnabled) scheduleReminder();
        dark = prefs.getBoolean("dark", false);
        vibration = prefs.getBoolean("vibration", true);
        sound = prefs.getBoolean("sound", false);
        tasbeeh = prefs.getInt("tasbeeh", 0);
        selectedDhikr = prefs.getString("dhikr", "سبحان الله");
        totalRunKm = prefs.getFloat("total_run_km", 0f);
        totalRunMinutes = prefs.getInt("total_run_min", 0);
        totalRunCalories = prefs.getInt("total_run_cal", 0);
        applyPalette();
        showPage(0);
    }

    private void applyPalette() {
        if (dark) {
            bg = Color.rgb(17, 29, 27); surface = Color.rgb(28, 43, 39); text = Color.rgb(239, 245, 239);
            muted = Color.rgb(171, 190, 181); accent = Color.rgb(119, 190, 159); accentSoft = Color.rgb(43, 75, 63); line = Color.rgb(54, 72, 65);
            runAccent = Color.rgb(230, 126, 34); runAccentSoft = Color.rgb(74, 47, 24); runBorder = Color.rgb(130, 78, 35);
        } else {
            bg = Color.rgb(244, 247, 243); surface = Color.WHITE; text = Color.rgb(36, 55, 47);
            muted = Color.rgb(111, 130, 119); accent = Color.rgb(54, 126, 99); accentSoft = Color.rgb(224, 239, 229); line = Color.rgb(226, 234, 227);
            runAccent = Color.rgb(211, 84, 0); runAccentSoft = Color.rgb(253, 237, 224); runBorder = Color.rgb(245, 203, 167);
        }
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }

    private void showPage(int which) {
        page = which;
        applyPalette();
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(bg);
        setContentView(root);
        LinearLayout header = new LinearLayout(this); header.setOrientation(LinearLayout.VERTICAL); header.setPadding(dp(22), dp(20), dp(22), dp(10));
        TextView brand = label("سَاجِد", 25, text, true); header.addView(brand);
        TextView sub = label("تنفّس بهدوء، واسترخِ، واحسب ركضك، واذكر الله", 13, muted, false); header.addView(sub);
        root.addView(header);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true);
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(dp(18), dp(8), dp(18), dp(20)); pageContent = content;
        scroll.addView(content); root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        if (which == 0) homePage();
        else if (which == 1) breathingPage();
        else if (which == 2) tasbeehPage();
        else if (which == 3) musclePage();
        else if (which == 4) runningPage();
        else settingsPage();
        buildNav();
    }

    private void homePage() {
        card();
        TextView welcome = label("أهلاً بك في ساجد", 22, text, true); content.addView(welcome);
        addSpace(content, 8);
        content.addView(label("تنفّس بهدوء، واحسب نشاطك في الركض، واذكر الله، ولا تستعجل. اجعل اللحظة مريحة لك.", 15, muted, false));
        closeCard();
        addSpace(content, 14);
        sectionTitle("ابدأ من هنا");

        // زر حساب الركض المميز (بلون برتقالي دافئ مغاير للأزرق/الأخضر)
        runActionCard("🏃  حساب الركض", "احسب المسافة، السرعة، الوقت، والسعرات الحرارية", "افتح حاسبة الركض", () -> showPage(4));

        actionCard("🌿  تمرين التنفس", "شهيق ٤ • توقف ٢ • زفير ٦ ثوانٍ", "ابدأ التمرين", () -> showPage(1));
        actionCard("📿  المسبحة الإلكترونية", "عداد بسيط يحفظ عدد تسبيحاتك", "افتح المسبحة", () -> showPage(2));
        actionCard("🌱  استرخاء العضلات", "شد ٥ ثوانٍ ثم استرخاء ١٠ ثوانٍ", "ابدأ تمارين العضلات", () -> showPage(3));
        addSpace(content, 8);
        card(); content.addView(label("تذكير لطيف", 16, accent, true));
        content.addView(label("لا تضغط على نفسك. أوقف التمرين أو خذ نفساً طبيعياً متى احتجت.", 14, muted, false)); closeCard();
    }

    private void runningPage() {
        sectionTitle("حساب الركض");

        // بطاقة السجل التراكمي
        card();
        TextView statsTitle = label("إجمالي سجل الركض المحفوظ", 17, runAccent, true);
        statsTitle.setGravity(Gravity.CENTER);
        content.addView(statsTitle);
        addSpace(content, 10);

        LinearLayout statsRow = new LinearLayout(this);
        statsRow.setOrientation(LinearLayout.HORIZONTAL);
        statsRow.setGravity(Gravity.CENTER);

        LinearLayout colDist = new LinearLayout(this);
        colDist.setOrientation(LinearLayout.VERTICAL);
        colDist.setGravity(Gravity.CENTER);
        TextView valDist = label(arabicDigits(String.format(Locale.US, "%.2f", totalRunKm)), 22, text, true);
        valDist.setGravity(Gravity.CENTER);
        TextView lblDist = label("كم", 12, muted, false);
        lblDist.setGravity(Gravity.CENTER);
        colDist.addView(valDist); colDist.addView(lblDist);

        LinearLayout colTime = new LinearLayout(this);
        colTime.setOrientation(LinearLayout.VERTICAL);
        colTime.setGravity(Gravity.CENTER);
        TextView valTime = label(arabicNumber(totalRunMinutes), 22, text, true);
        valTime.setGravity(Gravity.CENTER);
        TextView lblTime = label("دقيقة", 12, muted, false);
        lblTime.setGravity(Gravity.CENTER);
        colTime.addView(valTime); colTime.addView(lblTime);

        LinearLayout colCal = new LinearLayout(this);
        colCal.setOrientation(LinearLayout.VERTICAL);
        colCal.setGravity(Gravity.CENTER);
        TextView valCal = label(arabicNumber(totalRunCalories), 22, text, true);
        valCal.setGravity(Gravity.CENTER);
        TextView lblCal = label("سعرة", 12, muted, false);
        lblCal.setGravity(Gravity.CENTER);
        colCal.addView(valCal); colCal.addView(lblCal);

        statsRow.addView(colDist, new LinearLayout.LayoutParams(0, -2, 1));
        statsRow.addView(colTime, new LinearLayout.LayoutParams(0, -2, 1));
        statsRow.addView(colCal, new LinearLayout.LayoutParams(0, -2, 1));
        content.addView(statsRow);
        closeCard();

        addSpace(content, 12);

        // بطاقة حاسبة الجلسة الحالية
        card();
        TextView calcTitle = label("احسب جلسة الركض", 18, text, true);
        content.addView(calcTitle);
        addSpace(content, 10);

        content.addView(label("المسافة المقطوعة (بالكيلومتر)", 13, muted, false));
        addSpace(content, 4);
        EditText distanceInput = inputField("مثال: 5.0");
        content.addView(distanceInput);
        addSpace(content, 10);

        content.addView(label("مدة الركض (بالدقائق)", 13, muted, false));
        addSpace(content, 4);
        EditText timeInput = inputField("مثال: 30");
        content.addView(timeInput);
        addSpace(content, 10);

        content.addView(label("الوزن بالكيلوجرام (اختياري لحساب السعرات بدقة)", 13, muted, false));
        addSpace(content, 4);
        EditText weightInput = inputField("70");
        weightInput.setText(prefs.getString("user_weight", "70"));
        content.addView(weightInput);
        addSpace(content, 14);

        TextView resultBox = label("أدخل المسافة والوقت ثم اضغط على زر احسب", 15, text, true);
        resultBox.setGravity(Gravity.CENTER);
        resultBox.setPadding(dp(12), dp(12), dp(12), dp(12));
        resultBox.setBackground(round(runAccentSoft, 14, runBorder));
        content.addView(resultBox);
        addSpace(content, 14);

        final float[] lastSessionKm = {0f};
        final int[] lastSessionMin = {0};
        final int[] lastSessionCal = {0};

        Button calcBtn = runButton("احسب النتيجة الآن", true);
        content.addView(calcBtn);
        calcBtn.setOnClickListener(v -> {
            String dStr = distanceInput.getText().toString().trim().replace(',', '.');
            String tStr = timeInput.getText().toString().trim().replace(',', '.');
            String wStr = weightInput.getText().toString().trim().replace(',', '.');
            if (dStr.isEmpty() || tStr.isEmpty()) {
                Toast.makeText(this, "يرجى إدخال المسافة والمدة أولاً", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                float dist = Float.parseFloat(dStr);
                float mins = Float.parseFloat(tStr);
                float weight = wStr.isEmpty() ? 70f : Float.parseFloat(wStr);
                if (dist <= 0 || mins <= 0 || weight <= 0) {
                    Toast.makeText(this, "يرجى إدخال أرقام صحيحة أكبر من الصفر", Toast.LENGTH_SHORT).show();
                    return;
                }
                prefs.edit().putString("user_weight", String.valueOf((int) weight)).apply();

                float speedKmh = dist / (mins / 60f);
                float paceMinPerKm = mins / dist;
                int paceMin = (int) paceMinPerKm;
                int paceSec = Math.round((paceMinPerKm - paceMin) * 60f);
                if (paceSec == 60) { paceMin++; paceSec = 0; }
                int calories = Math.round(dist * weight * 1.036f);

                lastSessionKm[0] = dist;
                lastSessionMin[0] = Math.round(mins);
                lastSessionCal[0] = calories;

                String summary = "السرعة المتوسطة: " + arabicDigits(String.format(Locale.US, "%.2f", speedKmh)) + " كم/ساعة\n"
                        + "الإيقاع (Pace): " + arabicNumber(paceMin) + ":" + arabicDigits(String.format(Locale.US, "%02d", paceSec)) + " دقيقة/كم\n"
                        + "السعرات المحروقة: " + arabicNumber(calories) + " سعرة حرارية";
                resultBox.setText(summary);
                if (vibration) vibrate(25);
                if (sound) tone();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "صيغة الرقم غير صحيحة", Toast.LENGTH_SHORT).show();
            }
        });

        addSpace(content, 10);
        Button saveRunBtn = runButton("إضافة الجلسة إلى السجل", false);
        content.addView(saveRunBtn);
        saveRunBtn.setOnClickListener(v -> {
            if (lastSessionKm[0] <= 0f) {
                Toast.makeText(this, "اضغط على (احسب النتيجة الآن) أولاً", Toast.LENGTH_SHORT).show();
                return;
            }
            totalRunKm += lastSessionKm[0];
            totalRunMinutes += lastSessionMin[0];
            totalRunCalories += lastSessionCal[0];
            prefs.edit()
                .putFloat("total_run_km", totalRunKm)
                .putInt("total_run_min", totalRunMinutes)
                .putInt("total_run_cal", totalRunCalories)
                .apply();
            Toast.makeText(this, "تم حفظ جلسة الركض في سجلك", Toast.LENGTH_SHORT).show();
            showPage(4);
        });

        addSpace(content, 8);
        Button clearRunBtn = button("تصفير سجل الركض", false);
        content.addView(clearRunBtn);
        clearRunBtn.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("تصفير سجل الركض؟")
            .setMessage("هل تريد مسح إجمالي المسافة والوقت والسعرات المحفوظة؟")
            .setNegativeButton("إلغاء", null)
            .setPositiveButton("تصفير", (d, w) -> {
                totalRunKm = 0f; totalRunMinutes = 0; totalRunCalories = 0;
                prefs.edit().putFloat("total_run_km", 0f).putInt("total_run_min", 0).putInt("total_run_cal", 0).apply();
                showPage(4);
            }).show());

        closeCard();
    }

    private void breathingPage() {
        sectionTitle("تمرين التنفس");
        card();
        TextView intro = label("تنفّس بشكل طبيعي ومريح", 17, text, true); intro.setGravity(Gravity.CENTER); content.addView(intro);
        addSpace(content, 16);
        breathPhase = label("استعد", 25, accent, true); breathPhase.setGravity(Gravity.CENTER); content.addView(breathPhase);
        breathTimer = label("٤", 58, text, true); breathTimer.setGravity(Gravity.CENTER); content.addView(breathTimer);
        addSpace(content, 8);
        TextView pattern = label("شهيق ٤ ثوانٍ   •   توقف ٢ ثانية   •   زفير ٦ ثوانٍ", 13, muted, false); pattern.setGravity(Gravity.CENTER); content.addView(pattern);
        addSpace(content, 14);
        breathDhikr = label("أثناء الزفير: " + selectedDhikr, 15, accent, true); breathDhikr.setGravity(Gravity.CENTER); content.addView(breathDhikr);
        addSpace(content, 16);
        breathStart = button("ابدأ التمرين", true); content.addView(breathStart);
        breathStart.setOnClickListener(v -> { if (!running) startBreathing(); else if (paused) resumeBreathing(); else pauseBreathing(); });
        addSpace(content, 10);
        Button stop = button("إنهاء التمرين", false); content.addView(stop); stop.setOnClickListener(v -> stopBreathing());
        closeCard();
        addSpace(content, 12);
        Button choose = button("اختيار الذكر", false); content.addView(choose); choose.setOnClickListener(v -> chooseDhikr());
    }

    private void startBreathing() {
        running = true; paused = false; phase = 0; remaining = 4;
        if (breathStart != null) breathStart.setText("إيقاف مؤقت");
        updateBreath(); tick();
    }
    private void resumeBreathing() { paused = false; breathStart.setText("إيقاف مؤقت"); tick(); }
    private void pauseBreathing() { paused = true; if (timer != null) timer.cancel(); breathStart.setText("متابعة التمرين"); breathPhase.setText("متوقف مؤقتاً"); }
    private void stopBreathing() {
        if (timer != null) timer.cancel(); running = false; paused = false; phase = 0; remaining = 4;
        if (breathStart != null) breathStart.setText("ابدأ التمرين");
        if (breathPhase != null) breathPhase.setText("استعد"); if (breathTimer != null) breathTimer.setText("٤");
    }
    private void tick() {
        if (!running || paused) return;
        timer = new CountDownTimer(remaining * 1000L, 1000L) {
            @Override public void onTick(long ms) { remaining = (int)Math.ceil(ms / 1000.0); updateBreath(); }
            @Override public void onFinish() { advancePhase(); }
        }.start();
    }
    private void advancePhase() {
        if (!running || paused) return;
        phase = (phase + 1) % 3;
        remaining = phase == 0 ? 4 : (phase == 1 ? 2 : 6);
        updateBreath(); if (vibration) vibrate(35); if (sound) tone(); tick();
    }
    private void updateBreath() {
        if (breathPhase == null) return;
        String stage = phase == 0 ? "شهيق" : (phase == 1 ? "توقف" : "زفير");
        breathPhase.setText(stage); breathTimer.setText(arabicNumber(remaining));
        breathDhikr.setVisibility(phase == 2 ? View.VISIBLE : View.INVISIBLE);
        breathDhikr.setText("أثناء الزفير: " + selectedDhikr);
    }
    private void chooseDhikr() {
        new AlertDialog.Builder(this).setTitle("اختر الذكر أثناء الزفير").setSingleChoiceItems(adhkar, java.util.Arrays.asList(adhkar).indexOf(selectedDhikr), (d, which) -> {
            selectedDhikr = adhkar[which]; prefs.edit().putString("dhikr", selectedDhikr).apply(); d.dismiss();
            if (breathDhikr != null) breathDhikr.setText("أثناء الزفير: " + selectedDhikr);
        }).setNegativeButton("إلغاء", null).show();
    }

    private void musclePage() {
        sectionTitle("تمارين استرخاء العضلات");
        card();
        TextView intro = label("اختر العضلة التي تريد تمرينها بنفسك", 17, accent, true);
        intro.setGravity(Gravity.CENTER); content.addView(intro);
        addSpace(content, 8);
        TextView note = label("لن ينتقل التطبيق إلى عضلة أخرى تلقائياً. اختر منطقة جديدة متى أردت. اجعل الشد خفيفاً ومريحاً، ولا تحبس نفسك. أوقف التمرين إذا شعرت بألم أو دوخة.", 13, muted, false);
        content.addView(note);
        closeCard(); addSpace(content, 12);

        card();
        content.addView(label("اختر منطقة التمرين", 16, text, true));
        addSpace(content, 8);
        String[] shortNames = {"الفك", "الصدر", "الذراع", "الساقان والقدمان"};
        muscleSelector = new LinearLayout(this);
        muscleSelector.setOrientation(LinearLayout.VERTICAL);
        for (int row = 0; row < 2; row++) {
            LinearLayout lineRow = new LinearLayout(this);
            lineRow.setOrientation(LinearLayout.HORIZONTAL);
            for (int col = 0; col < 2; col++) {
                final int idx = row * 2 + col;
                if (idx >= muscleNames.length) break;
                Button choice = button(shortNames[idx], idx == muscleIndex);
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, -2, 1);
                cp.setMargins(dp(3), dp(3), dp(3), dp(3));
                lineRow.addView(choice, cp);
                choice.setOnClickListener(v -> selectMuscle(idx));
            }
            muscleSelector.addView(lineRow);
        }
        content.addView(muscleSelector);
        closeCard(); addSpace(content, 12);

        card();
        muscleTitle = label(muscleNames[muscleIndex], 23, text, true);
        muscleTitle.setGravity(Gravity.CENTER); content.addView(muscleTitle);
        addSpace(content, 8);
        muscleImage = new ImageView(this);
        muscleImage.setAdjustViewBounds(true);
        muscleImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        muscleImage.setImageResource(muscleImageResource(muscleIndex));
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(-1, dp(175));
        content.addView(muscleImage, imageParams);
        addSpace(content, 8);
        musclePhaseLabel = label("استعد", 20, accent, true);
        musclePhaseLabel.setGravity(Gravity.CENTER); content.addView(musclePhaseLabel);
        muscleCountdown = label("٥", 58, text, true);
        muscleCountdown.setGravity(Gravity.CENTER); content.addView(muscleCountdown);
        addSpace(content, 8);
        muscleInstruction = label(muscleInstructions[muscleIndex], 14, muted, false);
        muscleInstruction.setGravity(Gravity.CENTER); content.addView(muscleInstruction);
        addSpace(content, 16);
        muscleStart = button("ابدأ التمرين", true); content.addView(muscleStart);
        muscleStart.setOnClickListener(v -> {
            if (!muscleRunning) startMuscleExercise();
            else if (musclePaused) resumeMuscleExercise();
            else pauseMuscleExercise();
        });
        addSpace(content, 8);
        Button stop = button("إنهاء التمرين", false); content.addView(stop);
        stop.setOnClickListener(v -> stopMuscleExercise());
        closeCard();
        addSpace(content, 10);
        TextView timing = label("كل دورة: شدّ لطيف ٥ ثوانٍ ← استرخاء ١٠ ثوانٍ. تتكرر الدورة للمنطقة المختارة فقط حتى تغيّر اختيارك.", 13, muted, false);
        content.addView(timing);
    }

    private int muscleImageResource(int index) {
        switch (index) {
            case 0: return getResources().getIdentifier("muscle_jaw", "drawable", getPackageName());
            case 1: return getResources().getIdentifier("muscle_chest", "drawable", getPackageName());
            case 2: return getResources().getIdentifier("muscle_arm", "drawable", getPackageName());
            case 3: return getResources().getIdentifier("muscle_legs", "drawable", getPackageName());
            default: return getResources().getIdentifier("muscle_legs", "drawable", getPackageName());
        }
    }

    private void selectMuscle(int index) {
        if (muscleTimer != null) muscleTimer.cancel();
        muscleRunning = false;
        musclePaused = false;
        muscleIndex = index;
        musclePhase = 0;
        muscleRemaining = 5;
        if (muscleTitle != null) muscleTitle.setText(muscleNames[index]);
        if (muscleImage != null) muscleImage.setImageResource(muscleImageResource(index));
        if (musclePhaseLabel != null) musclePhaseLabel.setText("استعد");
        if (muscleCountdown != null) muscleCountdown.setText("٥");
        if (muscleInstruction != null) muscleInstruction.setText(muscleInstructions[index]);
        if (muscleStart != null) muscleStart.setText("ابدأ التمرين");
        showPage(3);
    }

    private void startMuscleExercise() {
        muscleRunning = true; musclePaused = false; musclePhase = 0; muscleRemaining = 5;
        if (muscleStart != null) muscleStart.setText("إيقاف مؤقت");
        updateMuscle(); muscleTick();
    }

    private void resumeMuscleExercise() {
        musclePaused = false;
        if (muscleStart != null) muscleStart.setText("إيقاف مؤقت");
        muscleTick();
    }

    private void pauseMuscleExercise() {
        musclePaused = true;
        if (muscleTimer != null) muscleTimer.cancel();
        if (muscleStart != null) muscleStart.setText("متابعة التمرين");
        if (musclePhaseLabel != null) musclePhaseLabel.setText("متوقف مؤقتاً");
    }

    private void stopMuscleExercise() {
        if (muscleTimer != null) muscleTimer.cancel();
        muscleRunning = false; musclePaused = false; musclePhase = 0; muscleRemaining = 5;
        if (muscleStart != null) muscleStart.setText("ابدأ التمرين");
        if (muscleTitle != null) muscleTitle.setText(muscleNames[muscleIndex]);
        if (musclePhaseLabel != null) musclePhaseLabel.setText("استعد");
        if (muscleCountdown != null) muscleCountdown.setText("٥");
        if (muscleInstruction != null) muscleInstruction.setText(muscleInstructions[muscleIndex]);
    }

    private void muscleTick() {
        if (!muscleRunning || musclePaused) return;
        muscleTimer = new CountDownTimer(muscleRemaining * 1000L, 1000L) {
            @Override public void onTick(long ms) {
                muscleRemaining = (int)Math.ceil(ms / 1000.0);
                updateMuscle();
            }
            @Override public void onFinish() { advanceMuscle(); }
        }.start();
    }

    private void advanceMuscle() {
        if (!muscleRunning || musclePaused) return;
        if (musclePhase == 0) {
            musclePhase = 1;
            muscleRemaining = 10;
        } else {
            musclePhase = 0;
            muscleRemaining = 5;
        }
        updateMuscle();
        if (vibration) vibrate(35);
        if (sound) tone();
        muscleTick();
    }

    private void updateMuscle() {
        if (muscleTitle == null) return;
        muscleTitle.setText(muscleNames[muscleIndex]);
        musclePhaseLabel.setText(musclePhase == 0 ? "شدّ العضلة بلطف" : "استرخاء");
        muscleCountdown.setText(arabicNumber(muscleRemaining));
        muscleInstruction.setText(muscleInstructions[muscleIndex]);
    }

    private void tasbeehPage() {
        sectionTitle("المسبحة الإلكترونية");
        card();
        TextView hint = label("سبّح على مهل وطمأنينة", 16, muted, false); hint.setGravity(Gravity.CENTER); content.addView(hint);
        addSpace(content, 20);
        tasbeehNumber = label(arabicNumber(tasbeeh), 64, text, true); tasbeehNumber.setGravity(Gravity.CENTER); content.addView(tasbeehNumber);
        TextView caption = label("إجمالي التسبيحات", 13, muted, false); caption.setGravity(Gravity.CENTER); content.addView(caption);
        addSpace(content, 20);
        Button count = button("تسبيح  +", true); count.setTextSize(20); content.addView(count);
        count.setOnClickListener(v -> { tasbeeh++; prefs.edit().putInt("tasbeeh", tasbeeh).apply(); tasbeehNumber.setText(arabicNumber(tasbeeh)); if (vibration) vibrate(22); if (sound) tone(); });
        addSpace(content, 12);
        Button reset = button("تصفير العداد", false); content.addView(reset);
        reset.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("تصفير العداد؟").setMessage("هل تريد إعادة العداد إلى الصفر؟").setNegativeButton("إلغاء", null).setPositiveButton("تصفير", (d,w) -> { tasbeeh=0; prefs.edit().putInt("tasbeeh",0).apply(); tasbeehNumber.setText("٠"); }).show());
        closeCard();
    }

    private void settingsPage() {
        sectionTitle("الإعدادات");
        card();
        content.addView(label("منبّه ساجد", 18, text, true));
        addSpace(content, 6);
        content.addView(label("اختر وقتاً يصلك فيه إشعار يومي لتذكيرك بالتنفس والاسترخاء والركض.", 13, muted, false));
        addSpace(content, 12);
        Button timeButton = button("وقت التذكير: " + formatTime(reminderHour, reminderMinute), false);
        content.addView(timeButton);
        timeButton.setOnClickListener(v -> new TimePickerDialog(this, (view, hour, minute) -> {
            reminderHour = hour; reminderMinute = minute;
            prefs.edit().putInt("reminder_hour", hour).putInt("reminder_minute", minute).apply();
            timeButton.setText("وقت التذكير: " + formatTime(hour, minute));
            if (reminderEnabled) scheduleReminder();
        }, reminderHour, reminderMinute, false).show());
        addSpace(content, 8);
        Button reminderButton = button(reminderEnabled ? "إيقاف التذكير اليومي" : "تفعيل التذكير اليومي", true);
        content.addView(reminderButton);
        reminderButton.setOnClickListener(v -> {
            reminderEnabled = !reminderEnabled;
            prefs.edit().putBoolean("reminder_enabled", reminderEnabled).apply();
            if (reminderEnabled) { scheduleReminder(); requestNotificationPermission(); Toast.makeText(this, "تم تفعيل تذكير ساجد", Toast.LENGTH_SHORT).show(); }
            else { cancelReminder(); Toast.makeText(this, "تم إيقاف التذكير", Toast.LENGTH_SHORT).show(); }
            showPage(5);
        });
        closeCard();
        addSpace(content, 12);
        settingRow("الوضع الداكن", dark ? "مفعّل" : "متوقف", () -> { dark = !dark; prefs.edit().putBoolean("dark", dark).apply(); showPage(5); });
        settingRow("الاهتزاز", vibration ? "مفعّل" : "متوقف", () -> { vibration = !vibration; prefs.edit().putBoolean("vibration", vibration).apply(); showPage(5); });
        settingRow("الصوت الخفيف", sound ? "مفعّل" : "متوقف", () -> { sound = !sound; prefs.edit().putBoolean("sound", sound).apply(); showPage(5); });
        addSpace(content, 14);
        card(); content.addView(label("عن ساجد", 17, text, true)); addSpace(content, 6);
        content.addView(label("تطبيق للتنفس الهادئ والاسترخاء العضلي وحساب الركض والذكر والمسبحة مع تذكير يومي. يعمل دون إنترنت.", 14, muted, false));
        addSpace(content, 10);
        content.addView(label("تطبيق ساجد الشخصي — يعمل بالكامل دون اتصال", 13, accent, true)); closeCard();
        addSpace(content, 12);
        TextView version = label("الإصدار 1.0", 12, muted, false); version.setGravity(Gravity.CENTER); content.addView(version);
    }

    private String formatTime(int hour, int minute) {
        Calendar c = Calendar.getInstance(); c.set(Calendar.HOUR_OF_DAY, hour); c.set(Calendar.MINUTE, minute);
        return String.format(java.util.Locale.getDefault(), "%02d:%02d", hour, minute);
    }
    private PendingIntent reminderPendingIntent() {
        android.content.Intent intent = new android.content.Intent(this, ReminderReceiver.class);
        return PendingIntent.getBroadcast(this, 821, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
    private void scheduleReminder() {
        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
        if (am == null) return;
        Calendar when = Calendar.getInstance();
        when.set(Calendar.HOUR_OF_DAY, reminderHour); when.set(Calendar.MINUTE, reminderMinute); when.set(Calendar.SECOND, 0); when.set(Calendar.MILLISECOND, 0);
        if (when.getTimeInMillis() <= System.currentTimeMillis()) when.add(Calendar.DAY_OF_YEAR, 1);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when.getTimeInMillis(), reminderPendingIntent());
    }
    private void cancelReminder() {
        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
        if (am != null) am.cancel(reminderPendingIntent());
    }
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            android.app.NotificationChannel channel = new android.app.NotificationChannel("sajid_reminders", "تذكير ساجد", android.app.NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("إشعار يومي بموعد التنفس والاسترخاء والركض");
            android.app.NotificationManager manager = getSystemService(android.app.NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 830);
        }
    }

    private void settingRow(String title, String state, Runnable action) {
        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(16), dp(16), dp(16), dp(16));
        row.setBackground(round(surface, 18, line));
        TextView name = label(title, 16, text, true); row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        TextView value = label(state + "   ›", 14, accent, true); row.addView(value);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.bottomMargin=dp(10); content.addView(row,lp); row.setOnClickListener(v -> action.run());
    }
    private void actionCard(String title, String desc, String action, Runnable run) {
        card(); content.addView(label(title, 18, text, true)); addSpace(content, 5); content.addView(label(desc, 13, muted, false)); addSpace(content, 12);
        Button b=button(action,true); content.addView(b); b.setOnClickListener(v -> run.run()); closeCard(); addSpace(content,10);
    }
    private void runActionCard(String title, String desc, String action, Runnable run) {
        card(); content.addView(label(title, 18, runAccent, true)); addSpace(content, 5); content.addView(label(desc, 13, muted, false)); addSpace(content, 12);
        Button b=runButton(action,true); content.addView(b); b.setOnClickListener(v -> run.run()); closeCard(); addSpace(content,10);
    }
    private void sectionTitle(String s) { TextView t=label(s,19,text,true); t.setPadding(dp(2),dp(4),dp(2),dp(12)); content.addView(t); }
    private void card() { LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(18),dp(18),dp(18),dp(18)); c.setBackground(round(surface,22,line)); pageContent.addView(c,new LinearLayout.LayoutParams(-1,-2)); content=c; }
    private void closeCard() { content=pageContent; }
    private void buildNav() {
        nav = new LinearLayout(this); nav.setOrientation(LinearLayout.HORIZONTAL); nav.setPadding(dp(4),dp(8),dp(4),dp(8)); nav.setBackgroundColor(surface);
        String[] names={"الرئيسية","التنفس","التسبيح","العضلات","الركض","الإعدادات"};
        String[] icons={"⌂","◉","۞","◇","🏃","⚙"};
        for(int i=0;i<6;i++){
            final int index=i;
            LinearLayout item=new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            int itemColor = (i == 4) ? (i == page ? runAccent : runAccent) : (i == page ? accent : muted);
            TextView ic=label(icons[i],19,itemColor,true);
            ic.setGravity(Gravity.CENTER);
            TextView tx=label(names[i],10,itemColor,i==page || i==4);
            tx.setGravity(Gravity.CENTER);
            item.addView(ic);
            item.addView(tx);
            nav.addView(item,new LinearLayout.LayoutParams(0,-2,1));
            item.setOnClickListener(v -> {
                if (running && page==1 && index!=1) stopBreathing();
                if (muscleRunning && page==3 && index!=3) stopMuscleExercise();
                showPage(index);
            });
        }
        root.addView(nav);
    }
    private EditText inputField(String hintText) {
        EditText et = new EditText(this);
        et.setHint(hintText);
        et.setHintTextColor(muted);
        et.setTextColor(text);
        et.setTextSize(16);
        et.setGravity(Gravity.RIGHT);
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        et.setPadding(dp(14), dp(12), dp(14), dp(12));
        et.setBackground(round(bg, 14, line));
        return et;
    }
    private TextView label(String s,int size,int color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); t.setGravity(Gravity.RIGHT); t.setTextDirection(View.TEXT_DIRECTION_RTL); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t; }
    private Button button(String s,boolean primary){ Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextSize(15); b.setTextColor(primary?Color.WHITE:accent); b.setBackground(round(primary?accent:accentSoft,16,primary?accent:line)); b.setPadding(dp(12),dp(9),dp(12),dp(9)); return b; }
    private Button runButton(String s,boolean primary){ Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextSize(15); b.setTextColor(primary?Color.WHITE:runAccent); b.setBackground(round(primary?runAccent:runAccentSoft,16,primary?runAccent:runBorder)); b.setPadding(dp(12),dp(9),dp(12),dp(9)); return b; }
    private GradientDrawable round(int color,int radius,int stroke){ GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); d.setStroke(dp(1),stroke); return d; }
    private void addSpace(LinearLayout box,int h){ View v=new View(this); box.addView(v,new LinearLayout.LayoutParams(1,dp(h))); }
    private int dp(float n){ return (int)(n*getResources().getDisplayMetrics().density+0.5f); }
    private String arabicNumber(int n){ return arabicDigits(String.valueOf(n)); }
    private String arabicDigits(String s){ return s.replace('0','٠').replace('1','١').replace('2','٢').replace('3','٣').replace('4','٤').replace('5','٥').replace('6','٦').replace('7','٧').replace('8','٨').replace('9','٩'); }
    private void vibrate(long ms){ try { Vibrator v=(Vibrator)getSystemService(Context.VIBRATOR_SERVICE); if(v!=null && v.hasVibrator()) v.vibrate(ms); } catch(Exception ignored){} }
    private void tone(){ try { ToneGenerator t=new ToneGenerator(AudioManager.STREAM_SYSTEM,35); t.startTone(ToneGenerator.TONE_PROP_BEEP,65); } catch(Exception ignored){} }
    @Override protected void onPause(){ super.onPause(); if(timer!=null) timer.cancel(); if(running && !paused){ paused=true; if(breathStart!=null) breathStart.setText("متابعة التمرين"); }
        if(muscleTimer!=null) muscleTimer.cancel(); if(muscleRunning && !musclePaused){ musclePaused=true; if(muscleStart!=null) muscleStart.setText("متابعة التمرين"); } }
    @Override protected void onDestroy(){ if(timer!=null)timer.cancel(); if(muscleTimer!=null)muscleTimer.cancel(); super.onDestroy(); }
}