# Fellah Assistant 🌱
Application Android (Java + XML) pour les agriculteurs tunisiens.

- Gestion des parcelles (SQLite) : nom, culture, gouvernorat, surface
- Météo 7 jours via l'API **Open-Meteo** (sans clé)
- Conseils automatiques : irrigation (ET0 x Kc), gel, chaleur, vent / traitements
- Estimation du besoin en eau (mm et m³) selon la surface

## Lancer
1. Android Studio > File > Open > dossier `FellahApp`
2. Attendre la synchro Gradle
3. Run ▶ sur émulateur ou téléphone

## Générer l'APK
Build > Build Bundle(s) / APK(s) > Build APK(s)
Fichier : `app/build/outputs/apk/debug/app-debug.apk`
