package com.example.babao_ipt;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ResetSuccess extends AppCompatActivity {

    TextView terms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reset_success);

        Button backToLoginBtn = findViewById(R.id.reset_success_btn); // Use your actual button ID

        backToLoginBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ResetSuccess.this, LoginPage.class);
            startActivity(intent);
            finish(); // Close this success page
        });

        terms = findViewById(R.id.termstext);
        terms.setOnClickListener((v) -> {
            Intent intent = new Intent(ResetSuccess.this, TermsPage.class);
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}