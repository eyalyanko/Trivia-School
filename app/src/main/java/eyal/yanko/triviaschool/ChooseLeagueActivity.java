package eyal.yanko.triviaschool;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ChooseLeagueActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_choose_league);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Buttons
        Button btnNBA = findViewById(R.id.btnNBA);
        Button btnEuroLeague = findViewById(R.id.btnEuroLeague);
        Button btnWinnersLeague = findViewById(R.id.btnWinnersLeague);

        // Click listeners
        btnNBA.setOnClickListener(v -> openWaitActivity("NBA"));
        btnEuroLeague.setOnClickListener(v -> openWaitActivity("EuroLeague"));
        btnWinnersLeague.setOnClickListener(v -> openWaitActivity("WinnersLeague"));
    }

    private void openWaitActivity(String leagueName) {
        Intent intent = new Intent(ChooseLeagueActivity.this, WaitActivity.class);
        intent.putExtra("league", leagueName);
        startActivity(intent);
    }
}
