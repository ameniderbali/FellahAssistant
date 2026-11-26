package tn.iset.fellah;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DbHelper db;
    private SessionManager sessionManager;
    private ListView listView;
    private TextView tvEmpty;
    private final List<Parcel> parcels = new ArrayList<>();
    private ParcelAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        db = new DbHelper(this);
        listView = findViewById(R.id.listParcels);
        tvEmpty = findViewById(R.id.tvEmpty);
        TextView tvUserWelcome = findViewById(R.id.tvUserWelcome);
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnAdd = findViewById(R.id.btnAdd);

        tvUserWelcome.setText("Bonjour, " + sessionManager.getUserName());

        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Déconnexion")
                    .setMessage("Voulez-vous vraiment vous déconnecter ?")
                    .setPositiveButton("Déconnexion", (dialog, which) -> {
                        sessionManager.logout();
                        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });

        adapter = new ParcelAdapter();
        listView.setAdapter(adapter);

        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddParcelActivity.class)));

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent i = new Intent(MainActivity.this, DetailActivity.class);
            i.putExtra("parcel_id", parcels.get(position).id);
            startActivity(i);
        });

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            final Parcel p = parcels.get(position);
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Supprimer")
                    .setMessage("Supprimer la parcelle « " + p.name + " » ?")
                    .setPositiveButton("Supprimer", (d, w) -> {
                        db.delete(p.id, sessionManager.getUserId());
                        loadData();
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager != null && sessionManager.isLoggedIn()) {
            loadData();
        }
    }

    private void loadData() {
        parcels.clear();
        parcels.addAll(db.getAllForUser(sessionManager.getUserId()));
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(parcels.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private class ParcelAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return parcels.size();
        }

        @Override
        public Object getItem(int position) {
            return parcels.get(position);
        }

        @Override
        public long getItemId(int position) {
            return parcels.get(position).id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(MainActivity.this)
                        .inflate(R.layout.item_parcel, parent, false);
            }
            Parcel p = parcels.get(position);
            ((TextView) convertView.findViewById(R.id.tvName)).setText(p.name);
            ((TextView) convertView.findViewById(R.id.tvInfo)).setText(
                    Tunisia.CROPS[p.crop] + " • " + Tunisia.CITIES[p.city] + " • "
                            + String.format(Locale.US, "%.2f ha", p.area));
            return convertView;
        }
    }
}
