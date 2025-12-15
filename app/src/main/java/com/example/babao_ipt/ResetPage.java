package com.example.babao_ipt;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;

public class ResetPage extends AppCompatActivity {

    // 1. Declare UI elements and Firebase Auth
    ImageView goback;
    private Button sendbtn;
    TextView terms;
    private EditText etResetEmail;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reset_page);

        // 2. Initialize UI elements and Firebase Auth
        goback = findViewById(R.id.goBack);
        sendbtn = findViewById(R.id.enter_btn);
        etResetEmail = findViewById(R.id.resetEmail); // Make sure this ID matches your XML
        progressBar = findViewById(R.id.progressBar); // Add a ProgressBar to your XML for feedback
        mAuth = FirebaseAuth.getInstance();

        // --- Listeners ---
        goback.setOnClickListener((v) -> {
            // Go back to the login page
            Intent intent = new Intent(ResetPage.this, LoginPage.class);
            startActivity(intent);
            finish();
        });

        // 3. Modify the 'sendbtn' OnClickListener
        sendbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etResetEmail.getText().toString().trim();

                // --- Input Validation ---
                if (TextUtils.isEmpty(email)) {
                    Toast.makeText(ResetPage.this, "Please enter your email", Toast.LENGTH_SHORT).show();
                    etResetEmail.setError("Email is required");
                    etResetEmail.requestFocus();
                    return;
                }

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(ResetPage.this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
                    etResetEmail.setError("A valid email is required");
                    etResetEmail.requestFocus();
                    return;
                }
                // --- End of Validation ---

                // Show progress bar to indicate that something is happening
                progressBar.setVisibility(View.VISIBLE);

                // --- Send Password Reset Email via Firebase ---
                mAuth.sendPasswordResetEmail(email)
                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                // Hide the progress bar
                                progressBar.setVisibility(View.GONE);

                                if (task.isSuccessful()) {
                                    // If the email was sent successfully
                                    Toast.makeText(ResetPage.this, "Password reset email sent. Please check your inbox.", Toast.LENGTH_LONG).show();

                                    // Navigate to the success page as planned
                                    Intent intent = new Intent(ResetPage.this, ResetSuccess.class);
                                    startActivity(intent);
                                    finish(); // Close this page
                                } else {
                                    // If sending failed (e.g., user not found, network error)
                                    // Show a detailed error message from Firebase
                                    Toast.makeText(ResetPage.this, "Failed to send reset email: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                                }
                            }
                        });
            }
        });

        terms = findViewById(R.id.termstext);
        terms.setOnClickListener((v) -> {
            Intent intent = new Intent(ResetPage.this, TermsPage.class);
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
