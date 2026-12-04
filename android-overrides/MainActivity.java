package com.tawasal.app;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import android.view.Window;
import android.webkit.JavascriptInterface;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    private long lastBack = 0;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        // شاشة كاملة: التطبيق يترسم تحت شريط الحالة وشريط التنقل
        WindowCompat.setDecorFitsSystemWindows(window, false);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) window.setNavigationBarContrastEnforced(false);
        applyBars(false);
        // الصفحة بتبعت الوضع (نهاري/ليلي) والشريطين يتلونوا بنفس لون التطبيق
        getBridge().getWebView().addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void setTheme(final boolean dark) {
                runOnUiThread(() -> applyBars(dark));
            }
        }, "TawasalNative");
        // زر الرجوع: يرجّع للصفحة اللي قبلها، وعلى الصفحة الأولى يطلب ضغطة تانية للخروج
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                getBridge().getWebView().evaluateJavascript(
                    "(function(){try{return window.tawasalBack?window.tawasalBack():false}catch(e){return false}})()",
                    value -> {
                        if ("true".equals(value)) return;
                        long now = System.currentTimeMillis();
                        if (now - lastBack < 2000) {
                            finish();
                        } else {
                            lastBack = now;
                            Toast.makeText(MainActivity.this, "اضغط مرة أخرى للخروج", Toast.LENGTH_SHORT).show();
                        }
                    });
            }
        });
        // مسافات آمنة للشريطين + لوحة المفاتيح
        View root = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, ime.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private void applyBars(boolean dark) {
        Window window = getWindow();
        window.getDecorView().setBackgroundColor(dark ? 0xFF0F172A : Color.WHITE);
        WindowInsetsControllerCompat c = WindowCompat.getInsetsController(window, window.getDecorView());
        c.setAppearanceLightStatusBars(!dark);
        c.setAppearanceLightNavigationBars(!dark);
    }
}
