package com.example.babao_ipt;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.text.Spanned;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TermsPage extends AppCompatActivity {

    ImageView goBack;
    TextView tvTermsContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_terms_page);

        // Initialize your views
        goBack = findViewById(R.id.goBack);
        tvTermsContent = findViewById(R.id.tvTermsContent); // The TextView for your legal text

        // --- THIS IS THE CRUCIAL FIX ---
        // 1. Get the string resource from strings.xml
        String htmlAsString = getString(R.string.terms_and_privacy_content);

        // 2. Parse the string as HTML
        Spanned htmlAsSpanned;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            // For Android N (API 24) and above, this is the modern way
            htmlAsSpanned = Html.fromHtml(htmlAsString, Html.FROM_HTML_MODE_LEGACY);
        } else {
            // For older versions, this is the deprecated but necessary way
            htmlAsSpanned = Html.fromHtml(htmlAsString);
        }

        // 3. Set the parsed HTML to the TextView
        tvTermsContent.setText(htmlAsSpanned);
        // --- END OF FIX ---


        // Set up your "Go Back" button listener
        goBack.setOnClickListener(v -> {
            // Use finish() to simply close the current activity and go back
            finish();
        });


        // Default window insets listener
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
