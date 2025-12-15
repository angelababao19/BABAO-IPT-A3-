package com.example.babao_ipt;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

public class SignupPage extends AppCompatActivity {

    EditText etSignupEmail, etSignupPassword, etConfirmPassword;
    FirebaseAuth mAuth;
    ImageView goback;
    private Button signupbtn;
    TextView login;
    Button googleBtn;

    GoogleSignInClient mGoogleSignInClient;
    private static final int RC_SIGN_IN = 123;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup_page);

        mAuth = FirebaseAuth.getInstance();
        etSignupEmail = findViewById(R.id.signupEmail);
        etSignupPassword = findViewById(R.id.signupPassword);
        etConfirmPassword = findViewById(R.id.signupConfirm);

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        googleBtn = findViewById(R.id.google_btn);
        googleBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signInWithGoogle();
            }
        });

        goback = findViewById(R.id.goBack);
        goback.setOnClickListener((v) -> {
            Intent intent = new Intent(SignupPage.this, MainActivity.class);
            startActivity(intent);
        });

        signupbtn = findViewById(R.id.signup_btn);
        signupbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = String.valueOf(etSignupEmail.getText());
                String password = String.valueOf(etSignupPassword.getText());
                String confirmPassword = String.valueOf(etConfirmPassword.getText());

                if (TextUtils.isEmpty(email)) {
                    Toast.makeText(SignupPage.this, "Please enter an email", Toast.LENGTH_SHORT).show();
                    etSignupEmail.setError("Email is required");
                    etSignupEmail.requestFocus();
                    return;
                }

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(SignupPage.this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
                    etSignupEmail.setError("A valid email is required");
                    etSignupEmail.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(password)) {
                    Toast.makeText(SignupPage.this, "Please enter a password", Toast.LENGTH_SHORT).show();
                    etSignupPassword.setError("Password is required");
                    etSignupPassword.requestFocus();
                    return;
                }

                if (password.length() < 6) {
                    Toast.makeText(SignupPage.this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                    etSignupPassword.setError("Password too short");
                    etSignupPassword.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(confirmPassword)) {
                    Toast.makeText(SignupPage.this, "Please confirm your password", Toast.LENGTH_SHORT).show();
                    etConfirmPassword.setError("Confirmation is required");
                    etConfirmPassword.requestFocus();
                    return;
                }

                if (!password.equals(confirmPassword)) {
                    Toast.makeText(SignupPage.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                    etConfirmPassword.setError("Passwords must match");
                    etConfirmPassword.requestFocus();
                    etSignupPassword.setText("");
                    etConfirmPassword.setText("");
                    return;
                }

                // --- Create User with Firebase ---
                mAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {

                                if (task.isSuccessful()) {
                                    Toast.makeText(SignupPage.this, "Account created successfully.",
                                            Toast.LENGTH_SHORT).show();

                                    Intent intent = new Intent(SignupPage.this, SignupSuccess.class);
                                    startActivity(intent);
                                    finish();

                                } else {
                                    Toast.makeText(SignupPage.this, "Authentication failed: " + task.getException().getMessage(),
                                            Toast.LENGTH_LONG).show();
                                }
                            }
                        });
            }
        });

        login = findViewById(R.id.logintext);
        login.setOnClickListener((v) -> {
            Intent intent = new Intent(SignupPage.this, LoginPage.class);
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                // Google Sign In was successful, now authenticate with Firebase
                GoogleSignInAccount account = task.getResult(ApiException.class);
                Toast.makeText(this, "Google Sign-In Success", Toast.LENGTH_SHORT).show();
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                // Google Sign In failed
                Toast.makeText(this, "Google sign in failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {

                            FirebaseUser user = mAuth.getCurrentUser();
                            Toast.makeText(SignupPage.this, "Firebase Login Successful", Toast.LENGTH_SHORT).show();

                            Intent intent = new Intent(getApplicationContext(), SignupSuccess.class);
                            startActivity(intent);
                            finish();

                        } else {
                            Toast.makeText(SignupPage.this, "Firebase Authentication Failed.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

}