package eyal.yanko.triviaschool;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "SignUp";

    private TextInputLayout tilEmail, tilPassword, tilUserName;
    private TextInputEditText etEmail, etPassword, etUserName;
    private Button bSignUp, btBackLogin;
    private TextView tvHiddenRules;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        // Fix: match XML root ID
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.registerLayout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        init();

        btBackLogin.setOnClickListener(view ->
                startActivity(new Intent(RegisterActivity.this, LogInActivity.class))
        );

        bSignUp.setOnClickListener(view -> handleSignUp());
    }

    private void handleSignUp() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String userName = etUserName.getText() != null ? etUserName.getText().toString().trim() : "";

        // Reset errors
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilUserName.setError(null);
        tvHiddenRules.setVisibility(TextView.GONE);

        if (userName.isEmpty()) {
            tilUserName.setError("Username required");
            return;
        }
        if (email.isEmpty()) {
            tilEmail.setError("Email required");
            return;
        }
        if (!isValidEmail(email)) {
            tilEmail.setError("Please enter a valid email address");
            return;
        }
        if (password.isEmpty()) {
            tilPassword.setError("Password required");
            tvHiddenRules.setVisibility(TextView.VISIBLE);
            return;
        }
        if (!isValidPassword(password)) {
            tilPassword.setError("Password must contain letters and numbers, at least 6 characters");
            tvHiddenRules.setVisibility(TextView.VISIBLE);
            return;
        }

        Toast.makeText(this, "Signing Up...", Toast.LENGTH_SHORT).show();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser fbUser = mAuth.getCurrentUser();
                        if (fbUser != null) {
                            Log.d(TAG, "createUserWithEmail:success, UID: " + fbUser.getUid());
                            createUserAndNextActivity(fbUser.getUid(), userName);
                        } else {
                            Log.e(TAG, "Firebase user is null after success!");
                            Toast.makeText(this, "Registration error, please try again.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Exception e = task.getException();
                        Log.w(TAG, "createUserWithEmail:failure", e);

                        if (e instanceof FirebaseAuthWeakPasswordException) {
                            tilPassword.setError("Password too weak! Must be at least 6 characters.");
                            tvHiddenRules.setVisibility(TextView.VISIBLE);
                        } else if (e instanceof FirebaseAuthInvalidCredentialsException) {
                            tilEmail.setError("Invalid email address!");
                        } else if (e instanceof FirebaseAuthUserCollisionException) {
                            tilEmail.setError("This email is already registered!");
                        } else if (e != null) {
                            Toast.makeText(this, "Error: " + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Unknown error occurred.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void createUserAndNextActivity(String uid, String userName) {
        User currentUser = new User(uid, userName);
        GameGlobalsSingleton.getInstance().setCurrentUser(currentUser);

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference userNode = database.getReference("Users").child(uid);
        userNode.setValue(currentUser)
                .addOnCompleteListener(aVoid -> {
                    Log.d(TAG, "User created successfully with uid " + uid);
                    Toast.makeText(this, "User created successfully.", Toast.LENGTH_SHORT).show();
                    Intent go2DBFetchWait = new Intent(this, ChooseLeagueActivity.class);
                    go2DBFetchWait.putExtra("UserName", userName);
                    startActivity(go2DBFetchWait);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to create user in database", e);
                    Toast.makeText(this, "Failed to create user in database.", Toast.LENGTH_SHORT).show();
                });
    }

    private void init() {
        tilEmail = findViewById(R.id.etEmailLayout);
        tilPassword = findViewById(R.id.etPasswordLayout); // ✅ fixed
        tilUserName = findViewById(R.id.etUsernameLayout);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etUserName = findViewById(R.id.etUsername);
        bSignUp = findViewById(R.id.btRegister);
        btBackLogin = findViewById(R.id.btBackLogin);
        tvHiddenRules = findViewById(R.id.tvHiddenRules); // ✅ added
        mAuth = FirebaseAuth.getInstance();
    }

    private boolean isValidPassword(String password) {
        // Password must be at least 6 characters long and contain at least one letter and one digit
        return password.matches(".*[A-Za-z].*") && password.matches(".*\\d.*") && password.length() >= 6;
    }

    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
}
