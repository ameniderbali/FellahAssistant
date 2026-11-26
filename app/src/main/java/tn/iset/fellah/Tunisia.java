package tn.iset.fellah;

/** Données de référence : gouvernorats (coordonnées) et cultures (coefficients agronomiques). */
public class Tunisia {

    public static final String[] CITIES = {
            "Sidi Bouzid", "Tunis", "Sfax", "Sousse", "Kairouan", "Kasserine", "Gafsa", "Gabès",
            "Médenine", "Tozeur", "Kébili", "Béja", "Jendouba", "Le Kef", "Siliana", "Zaghouan",
            "Nabeul", "Bizerte", "Mahdia", "Monastir", "Tataouine", "Ariana", "Ben Arous", "Manouba"
    };

    public static final double[] LAT = {
            35.04, 36.81, 34.74, 35.83, 35.68, 35.17, 34.43, 33.88,
            33.35, 33.92, 33.70, 36.73, 36.50, 36.17, 36.08, 36.40,
            36.45, 37.27, 35.50, 35.78, 32.93, 36.86, 36.75, 36.81
    };

    public static final double[] LON = {
            9.49, 10.18, 10.76, 10.64, 10.10, 8.83, 8.78, 10.10,
            10.50, 8.13, 8.97, 9.18, 8.78, 8.71, 9.37, 10.14,
            10.74, 9.87, 11.06, 10.83, 10.45, 10.19, 10.23, 10.10
    };

    public static final String[] CROPS = {
            "Olivier", "Blé", "Tomate", "Piment", "Pomme de terre", "Pastèque", "Amandier"
    };

    /** Coefficient cultural Kc (besoin en eau = ET0 x Kc). */
    public static final double[] KC = {0.65, 0.85, 1.05, 0.95, 1.05, 0.90, 0.80};

    /** Température minimale en dessous de laquelle il y a risque de gel pour la culture. */
    public static final double[] FROST = {-2, 0, 5, 6, 1, 6, -1};

    /** Température maximale au-dessus de laquelle il y a stress thermique. */
    public static final double[] HEAT = {42, 35, 35, 36, 32, 40, 42};
}
