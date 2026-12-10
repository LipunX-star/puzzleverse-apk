package com.puzzleverse.app;

import android.accounts.AccountManager;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {
    private WebView webView;
    private ActivityResultLauncher<Intent> googleAccountPickerLauncher;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        googleAccountPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String email = result.getData().getStringExtra(AccountManager.KEY_ACCOUNT_NAME);
                    if (email != null && !email.isEmpty()) {
                        String displayName = email.contains("@") ? email.substring(0, email.indexOf("@")) : email;
                        sendGoogleResultToWeb(email, displayName);
                        return;
                    }
                }
                sendGoogleResultToWeb("", "");
            }
        );

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);

        webView.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");
        webView.setWebViewClient(new WebViewClient());
        setContentView(webView);
        webView.loadUrl("file:///android_asset/puzzleverse.html");

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                dispatchBackToGame();
            }
        });
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            dispatchBackToGame();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void dispatchBackToGame() {
        if (webView == null) {
            finish();
            return;
        }
        webView.evaluateJavascript(
            "(function(){ return window.onAndroidBackPressed ? window.onAndroidBackPressed() : 'exit'; })();",
            value -> {
                if (value == null || value.contains("exit")) {
                    finish();
                }
            }
        );
    }

    private void sendGoogleResultToWeb(String email, String displayName) {
        try {
            JSONObject obj = new JSONObject();
            obj.put("email", email);
            obj.put("displayName", displayName);
            String js = "if(window.onGoogleSignInResult){window.onGoogleSignInResult(" + JSONObject.quote(obj.toString()) + ");}";
            runOnUiThread(() -> webView.evaluateJavascript(js, null));
        } catch (Exception ignored) {
        }
    }

    public class AndroidBridge {
        @JavascriptInterface
        public void startGoogleSignIn() {
            runOnUiThread(() -> {
                try {
                    Intent intent = AccountManager.newChooseAccountIntent(
                        null, null, new String[]{"com.google"}, null, null, null, null
                    );
                    googleAccountPickerLauncher.launch(intent);
                } catch (Exception e) {
                    sendGoogleResultToWeb("", "");
                }
            });
        }

        @JavascriptInterface
        public void signOutGoogle() {
            // Session state cleared in WebView localStorage
        }
    }
}
