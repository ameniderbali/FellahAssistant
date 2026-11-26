package tn.iset.fellah;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private DbHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        sessionManager = new SessionManager(this);
        db = new DbHelper(this);

        final EditText etName = findViewById(R.id.etName);
        final EditText etEmail = findViewById(R.id.etEmail);
        final EditText etPassword = findViewById(R.id.etPassword);
        final EditText etConfirmPassword = findViewById(R.id.etConfirmPassword);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();
            String confirmPassword = etConfirmPassword.getText().toString();

            if (TextUtils.isEmpty(name)) {
                etName.setError("Le nom est obligatoire");
                return;
            }
            if (TextUtils.isEmpty(email)) {
                etEmail.setError("L'adresse email est obligatoire");
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Format d'email invalide");
                return;
            }
            if (TextUtils.isEmpty(password)) {
                etPassword.setError("Le mot de passe est obligatoire");
                return;
            }
            if (password.length() < 6) {
                etPassword.setError("Le mot de passe doit contenir au moins 6 caractères");
                return;
            }
            if (!password.equals(confirmPassword)) {
                etConfirmPassword.setError("Les mots de passe ne correspondent pas");
                return;
            }

            if (db.isEmailExists(email)) {
                etEmail.setError("Cet e-mail est déjà utilisé");
                Toast.makeText(RegisterActivity.this, "Cet e-mail est déjà utilisé", Toast.LENGTH_SHORT).show();
                return;
            }

            long userId = db.registerUser(name, email, password);
            if (userId > 0) {
                sessionManager.createSession(userId, name, email);
                Toast.makeText(RegisterActivity.this, "Compte créé avec succès !", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(RegisterActivity.this, "Erreur lors de l'inscription", Toast.LENGTH_SHORT).show();
            }
        });

        tvLogin.setOnClickListener(v -> finish());
    }
}
