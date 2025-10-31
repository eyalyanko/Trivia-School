package eyal.yanko.triviaschool;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class WaitActivity extends AppCompatActivity {

    private TextView txtLeagueName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_wait);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.waitLayout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txtLeagueName = findViewById(R.id.txtLeagueName);

        // Get league name from intent
        String league = getIntent().getStringExtra("league");
        if (league != null) {
            txtLeagueName.setText("Loading " + league + " Trivia...");
        } else {
            txtLeagueName.setText("Loading Trivia...");
        }
    }
}
