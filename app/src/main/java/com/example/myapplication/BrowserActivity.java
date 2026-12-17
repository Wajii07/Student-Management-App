package com.example.myapplication;
import android.os.Bundle;
import android.net.Uri;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceError;
import android.webkit.WebSettings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.OnBackPressedCallback;
public class BrowserActivity extends AppCompatActivity {
    private WebView browserWebView;
    private EditText urlInput;
    private ProgressBar browserProgress;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browser);
        // Connect XML views with Java
        browserWebView = findViewById(R.id.browserWebView);
        urlInput = findViewById(R.id.urlInput);
        browserProgress = findViewById(R.id.browserProgress);

        Button goButton = findViewById(R.id.goButton);
        Button backButton = findViewById(R.id.backButton);
        Button forwardButton = findViewById(R.id.forwardButton);
        Button refreshButton = findViewById(R.id.refreshButton);

        // Configure WebView settings
        WebSettings settings = browserWebView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);

        // Restrict access to local files
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);

        settings.setMixedContentMode(
                WebSettings.MIXED_CONTENT_NEVER_ALLOW
        );

        // Keep websites inside the application
        browserWebView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    WebResourceRequest request) {

                String scheme = request.getUrl().getScheme();

                return !"https".equalsIgnoreCase(scheme);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);

                urlInput.setText(url);
            }

            @Override
            public void onReceivedError(
                    WebView view,
                    WebResourceRequest request,
                    WebResourceError error) {

                super.onReceivedError(view, request, error);

                if (request.isForMainFrame()) {

                    Toast.makeText(
                            BrowserActivity.this,
                            "Unable to load website. Check your internet.",
                            Toast.LENGTH_LONG
                    ).show();
                }
            }
        });

        // Display webpage loading progress
        browserWebView.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onProgressChanged(
                    WebView view, int newProgress) {

                browserProgress.setProgress(newProgress);

                if (newProgress < 100) {
                    browserProgress.setVisibility(View.VISIBLE);
                } else {
                    browserProgress.setVisibility(View.GONE);
                }
            }
        });

        // Go button
        goButton.setOnClickListener(v -> loadWebsite());

        // Keyboard Go action
        urlInput.setOnEditorActionListener((v, actionId, event) -> {

            if (actionId == EditorInfo.IME_ACTION_GO) {

                loadWebsite();
                return true;
            }

            return false;
        });

        // Back button
        backButton.setOnClickListener(v -> {

            if (browserWebView.canGoBack()) {

                browserWebView.goBack();

            } else {

                Toast.makeText(this,
                        "No previous page",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Forward button
        forwardButton.setOnClickListener(v -> {

            if (browserWebView.canGoForward()) {

                browserWebView.goForward();

            } else {

                Toast.makeText(this,
                        "No next page",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Refresh button
        refreshButton.setOnClickListener(v -> {
            browserWebView.reload();
        });

        // Handle device back button
        getOnBackPressedDispatcher().addCallback(
                this, new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {

                        if (browserWebView.canGoBack()) {

                            browserWebView.goBack();

                        } else {

                            finish();
                        }
                    }
                });

        // Load default website
        if (savedInstanceState == null) {

            browserWebView.loadUrl(
                    "https://www.wikipedia.org"
            );

        } else {

            browserWebView.restoreState(savedInstanceState);
        }
    }

    // Load website entered by the user
    private void loadWebsite() {

        String url = urlInput.getText().toString().trim();

        if (url.isEmpty()) {

            urlInput.setError("Enter a website URL");
            return;
        }

        // Automatically add HTTPS
        if (!url.contains("://")) {
            url = "https://" + url;
        }

        Uri uri = Uri.parse(url);

        // Validate website URL
        if (!"https".equalsIgnoreCase(uri.getScheme())
                || uri.getHost() == null
                || !uri.getHost().contains(".")
                || url.contains(" ")) {

            urlInput.setError("Enter a valid HTTPS website URL");
            return;
        }

        browserWebView.loadUrl(url);

        // Hide keyboard after loading URL
        InputMethodManager keyboard =
                (InputMethodManager) getSystemService(
                        Context.INPUT_METHOD_SERVICE
                );

        if (keyboard != null) {

            keyboard.hideSoftInputFromWindow(
                    urlInput.getWindowToken(), 0
            );
        }

        urlInput.clearFocus();
    }

    // Preserve browsing state during configuration changes
    @Override
    protected void onSaveInstanceState(Bundle outState) {

        browserWebView.saveState(outState);
        super.onSaveInstanceState(outState);
    }

    // Release WebView resources
    @Override
    protected void onDestroy() {

        if (browserWebView != null) {

            browserWebView.stopLoading();

            if (browserWebView.getParent()
                    instanceof android.view.ViewGroup) {

                ((android.view.ViewGroup)
                        browserWebView.getParent())
                        .removeView(browserWebView);
            }

            browserWebView.destroy();
        }

        super.onDestroy();
    }
}
