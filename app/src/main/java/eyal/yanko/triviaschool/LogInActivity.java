package eyal.yanko.triviaschool;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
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
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LogInActivity extends AppCompatActivity {

    private static final String TAG = "Login";
    private TextInputLayout tilEmail, tilPassword, tilUserName;
    private TextInputEditText etEmail, etPassword, etUserName;
    private Button btLogin, btBackRegister;
    private FirebaseAuth mAuth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_log_in);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        init();

        btBackRegister.setOnClickListener(v -> {
            startActivity(new Intent(LogInActivity.this, RegisterActivity.class));
            finish();
        });

        btLogin.setOnClickListener(v -> {
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
            String usernameEntered = etUserName.getText() != null ? etUserName.getText().toString().trim() : "";

            tilEmail.setError(null);
            tilPassword.setError(null);
            tilUserName.setError(null);

            if (usernameEntered.isEmpty()) {
                tilUserName.setError("Username required");
                return;
            }
            if (email.isEmpty()) {
                tilEmail.setError("Email required");
                return;
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.setError("Enter a valid email");
                return;
            }
            if (password.isEmpty()) {
                tilPassword.setError("Password required");
                return;
            }

            Toast.makeText(this, "Logging in...", Toast.LENGTH_SHORT).show();

            // Firebase Auth
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser fbUser = mAuth.getCurrentUser();
                            if (fbUser != null) {
                                checkUsername(fbUser.getUid(), usernameEntered);
                            }
                        } else {
                            Exception e = task.getException();
                            Log.w(TAG, "signInWithEmail:failure", e);

                            if (e instanceof FirebaseAuthInvalidUserException) {
                                tilEmail.setError("No account found with this email");
                            } else if (e instanceof FirebaseAuthInvalidCredentialsException) {
                                tilPassword.setError("Incorrect password");
                            } else {
                                Toast.makeText(this, "Error: " + e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        });
    }
    private void init() {
        tilEmail = findViewById(R.id.etEmailLoginLayout);
        tilPassword = findViewById(R.id.etPasswordLoginLayout);
        tilUserName = findViewById(R.id.etUserNameLoginLayout);

        etEmail = findViewById(R.id.etEmailLogin);
        etPassword = findViewById(R.id.etPasswordLogin);
        etUserName = findViewById(R.id.etUserNameLogin);

        btLogin = findViewById(R.id.btLogin2);
        btBackRegister = findViewById(R.id.btBackRegister);

        mAuth = FirebaseAuth.getInstance();
    }

    private void checkUsername(String uid, String usernameEntered) {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(uid);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    if (user.getUserName().equals(usernameEntered)) {
                        // שם משתמש נכון -> ממשיכים
                        GameGlobalsSingleton.getInstance().setCurrentUser(user);
                        Toast.makeText(LogInActivity.this, "Welcome " + user.getUserName(), Toast.LENGTH_SHORT).show();
                        Intent gotoChooseLevel = new Intent(LogInActivity.this, ChooseLeagueActivity.class);
                        gotoChooseLevel.putExtra("UserName", user.getUserName());
                        startActivity(gotoChooseLevel);
                        finish();
                    } else {
                        tilUserName.setError("Username does not match this account");
                        mAuth.signOut();
                    }
                } else {
                    Toast.makeText(LogInActivity.this, "User data not found!", Toast.LENGTH_SHORT).show();
                    mAuth.signOut();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(LogInActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}