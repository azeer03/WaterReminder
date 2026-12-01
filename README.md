# WaterReminder (Android / Kotlin)

## Lancer le projet
1. Décompresser l'archive, puis dans Android Studio : **File → Open** → dossier `WaterReminder`.
2. Attendre la **synchronisation Gradle** (Android Studio télécharge Gradle 8.7 et les dépendances).
   - Android Studio Koala (2024.1) ou plus récent, JDK 17 (inclus).
   - Installer le SDK **Android 14 (API 34)** si demandé.
3. Choisir un émulateur ou un téléphone (Android 8.0+), puis **Run ▶**.

## Structure
- `data/` : Room (WaterEntry, WaterDao, AppDatabase) + PrefsManager (SharedPreferences)
- `reminder/` : WorkManager (ReminderWorker, ReminderScheduler) + notifications
- `ui/` : Splash, Onboarding, Main (BottomNavigation), Home, Stats (MPAndroidChart), Settings, AddWaterBottomSheet
- `res/` : layouts XML, couleurs/thème Material 3, icônes vectorielles

## Pour tester les rappels rapidement
WorkManager impose 15 min minimum entre deux exécutions périodiques. Pour tester tout de suite,
remplacer temporairement dans `ReminderScheduler` par :
`wm.enqueue(OneTimeWorkRequestBuilder<ReminderWorker>().build())`
(et vérifier que l'heure actuelle est dans la plage début/fin des réglages).
