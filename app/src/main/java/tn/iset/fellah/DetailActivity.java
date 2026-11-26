package tn.iset.fellah;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Affiche la météo (API Open-Meteo) et les conseils agricoles pour une parcelle. */
public class DetailActivity extends AppCompatActivity {

    private Parcel parcel;
    private TextView tvTitle, tvNow, tvError, tvTodayAdvice, tvTotal, tvForecastTitle;
    private LinearLayout cardToday, daysContainer;
    private View progress;
    private Button btnRetry;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        tvTitle = findViewById(R.id.tvTitle);
        tvNow = findViewById(R.id.tvNow);
        tvError = findViewById(R.id.tvError);
        tvTodayAdvice = findViewById(R.id.tvTodayAdvice);
        tvTotal = findViewById(R.id.tvTotal);
        tvForecastTitle = findViewById(R.id.tvForecastTitle);
        cardToday = findViewById(R.id.cardToday);
        daysContainer = findViewById(R.id.daysContainer);
        progress = findViewById(R.id.progress);
        btnRetry = findViewById(R.id.btnRetry);

        SessionManager sessionManager = new SessionManager(this);
        long userId = sessionManager.getUserId();
        long id = getIntent().getLongExtra("parcel_id", -1);
        parcel = new DbHelper(this).getById(id, userId);
        if (parcel == null) {
            finish();
            return;
        }

        tvTitle.setText(parcel.name + " — " + Tunisia.CROPS[parcel.crop]);
        btnRetry.setOnClickListener(v -> loadWeather());
        loadWeather();
    }

    private void loadWeather() {
        progress.setVisibility(View.VISIBLE);
        tvError.setVisibility(View.GONE);
        btnRetry.setVisibility(View.GONE);
        cardToday.setVisibility(View.GONE);
        tvTotal.setVisibility(View.GONE);
        tvForecastTitle.setVisibility(View.GONE);
        daysContainer.removeAllViews();

        new Thread(() -> {
            try {
                String json = download(buildUrl());
                final JSONObject root = new JSONObject(json);
                runOnUiThread(() -> showData(root));
            } catch (Exception e) {
                final String msg = "Impossible de récupérer la météo. Vérifiez votre connexion Internet.";
                runOnUiThread(() -> showError(msg));
            }
        }).start();
    }

    private String buildUrl() {
        return "https://api.open-meteo.com/v1/forecast"
                + "?latitude=" + Tunisia.LAT[parcel.city]
                + "&longitude=" + Tunisia.LON[parcel.city]
                + "&current=temperature_2m,wind_speed_10m"
                + "&daily=temperature_2m_max,temperature_2m_min,precipitation_sum,"
                + "wind_speed_10m_max,et0_fao_evapotranspiration"
                + "&timezone=Africa%2FTunis&forecast_days=7";
    }

    private String download(String urlStr) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        conn.setRequestMethod("GET");
        try {
            if (conn.getResponseCode() != 200) {
                throw new Exception("HTTP " + conn.getResponseCode());
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }

    private void showError(String msg) {
        progress.setVisibility(View.GONE);
        tvError.setText(msg);
        tvError.setVisibility(View.VISIBLE);
        btnRetry.setVisibility(View.VISIBLE);
    }

    private void showData(JSONObject root) {
        try {
            JSONObject cur = root.getJSONObject("current");
            tvNow.setText(String.format(Locale.US, "%s • Maintenant : %.1f °C, vent %.0f km/h",
                    Tunisia.CITIES[parcel.city],
                    cur.getDouble("temperature_2m"), cur.getDouble("wind_speed_10m")));

            JSONObject d = root.getJSONObject("daily");
            JSONArray time = d.getJSONArray("time");
            JSONArray tmax = d.getJSONArray("temperature_2m_max");
            JSONArray tmin = d.getJSONArray("temperature_2m_min");
            JSONArray rain = d.getJSONArray("precipitation_sum");
            JSONArray wind = d.getJSONArray("wind_speed_10m_max");
            JSONArray et0 = d.getJSONArray("et0_fao_evapotranspiration");

            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            SimpleDateFormat out = new SimpleDateFormat("EEEE dd/MM", Locale.FRENCH);

            double totalMm = 0;
            LayoutInflater inflater = LayoutInflater.from(this);

            for (int i = 0; i < time.length(); i++) {
                double mx = tmax.optDouble(i, 0);
                double mn = tmin.optDouble(i, 0);
                double r = rain.optDouble(i, 0);
                double w = wind.optDouble(i, 0);
                double e = et0.optDouble(i, 0);

                AdviceEngine.Advice a = AdviceEngine.compute(parcel.crop, mn, mx, r, w, e);
                totalMm += a.irrigationMm;

                if (i == 0) {
                    tvTodayAdvice.setText(a.text);
                    cardToday.setBackgroundColor(levelColor(a.level));
                    cardToday.setVisibility(View.VISIBLE);
                }

                View row = inflater.inflate(R.layout.item_day, daysContainer, false);
                String dateLabel = time.getString(i);
                try {
                    Date date = in.parse(time.getString(i));
                    if (date != null) {
                        String s = out.format(date);
                        dateLabel = s.substring(0, 1).toUpperCase(Locale.FRENCH) + s.substring(1);
                    }
                } catch (Exception ignored) {
                }
                ((TextView) row.findViewById(R.id.tvDayDate)).setText(dateLabel);
                ((TextView) row.findViewById(R.id.tvDayData)).setText(
                        String.format(Locale.US, "%.0f° / %.0f° • Pluie %.1f mm • Vent %.0f km/h",
                                mn, mx, r, w));
                ((TextView) row.findViewById(R.id.tvDayAdvice)).setText(a.text);
                row.setBackgroundColor(levelColor(a.level));
                daysContainer.addView(row);
            }

            double m3 = totalMm * 10 * parcel.area; // 1 mm sur 1 ha = 10 m³
            tvTotal.setText(String.format(Locale.US,
                    "Besoin en eau sur 7 jours : %.1f mm  ≈  %.0f m³ pour %.2f ha",
                    totalMm, m3, parcel.area));
            tvTotal.setVisibility(View.VISIBLE);
            tvForecastTitle.setVisibility(View.VISIBLE);
            progress.setVisibility(View.GONE);
        } catch (Exception ex) {
            showError("Données météo invalides. Réessayez plus tard.");
        }
    }

    private int levelColor(int level) {
        switch (level) {
            case 2:
                return Color.parseColor("#F8D7DA");
            case 1:
                return Color.parseColor("#FFF3CD");
            default:
                return Color.parseColor("#DFF5E1");
        }
    }
}
