package tn.iset.fellah;

import java.util.Locale;

/** Moteur de conseils agricoles basé sur la météo et la culture. */
public class AdviceEngine {

    public static class Advice {
        public int level;          // 0 = OK, 1 = attention, 2 = alerte
        public String text;
        public double irrigationMm; // besoin en irrigation (mm)
    }

    public static Advice compute(int crop, double tmin, double tmax, double rain, double wind, double et0) {
        Advice a = new Advice();
        StringBuilder sb = new StringBuilder();

        if (tmin <= Tunisia.FROST[crop]) {
            a.level = 2;
            sb.append("❄ Risque de gel : protégez la culture. ");
        }
        if (tmax >= Tunisia.HEAT[crop]) {
            a.level = Math.max(a.level, 1);
            sb.append("🔥 Forte chaleur : irriguez tôt le matin ou le soir. ");
        }

        double need = et0 * Tunisia.KC[crop] - rain * 0.8;
        if (need < 0) need = 0;
        a.irrigationMm = need;

        if (rain >= 5) {
            sb.append("🌧 Pluie prévue : pas d'irrigation nécessaire. ");
        } else if (need >= 1) {
            sb.append(String.format(Locale.US,
                    "💧 Irrigation conseillée : %.1f mm (%.0f m³/ha). ", need, need * 10));
        } else {
            sb.append("✔ Pas d'irrigation nécessaire. ");
        }

        if (wind >= 30) {
            a.level = Math.max(a.level, 1);
            sb.append("💨 Vent fort : évitez les traitements.");
        } else if (rain < 1) {
            sb.append("Conditions favorables aux traitements.");
        }

        a.text = sb.toString().trim();
        return a;
    }
}
