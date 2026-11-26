package tn.iset.fellah;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddParcelActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);

        final SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        final EditText etName = findViewById(R.id.etName);
        final EditText etArea = findViewById(R.id.etArea);
        final Spinner spCrop = findViewById(R.id.spCrop);
        final Spinner spCity = findViewById(R.id.spCity);
        Button btnSave = findViewById(R.id.btnSave);

        spCrop.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Tunisia.CROPS));
        spCity.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Tunisia.CITIES));

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String areaStr = etArea.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                etName.setError("Nom obligatoire");
                return;
            }
            double area;
            try {
                area = Double.parseDouble(areaStr);
            } catch (NumberFormatException e) {
                etArea.setError("Surface invalide");
                return;
            }
            if (area <= 0) {
                etArea.setError("La surface doit être > 0");
                return;
            }

            long userId = sessionManager.getUserId();
            Parcel p = new Parcel(0, userId, name, spCrop.getSelectedItemPosition(),
                    spCity.getSelectedItemPosition(), area);
            new DbHelper(this).insert(p, userId);
            Toast.makeText(this, "Parcelle enregistrée", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
