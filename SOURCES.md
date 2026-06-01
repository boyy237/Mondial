# SOURCES — MondiaL Fantasy App
## INF 3

---

### Documentation officielle Android

| Source | Notion étudiée |
|--------|---------------|
| https://developer.android.com/guide/components/activities/activity-lifecycle | Cycle de vie des activités (onCreate, onPause, onResume, onSaveInstanceState) |
| https://developer.android.com/guide/topics/ui/layout/recyclerview | RecyclerView, ViewHolder, Adapter personnalisé |
| https://developer.android.com/reference/android/widget/Spinner | Spinner et ArrayAdapter |
| https://developer.android.com/reference/android/widget/RatingBar | RatingBar et récupération de la note |
| https://developer.android.com/reference/android/app/DatePickerDialog | DatePickerDialog |
| https://developer.android.com/reference/android/widget/RadioGroup | RadioGroup et RadioButton |
| https://developer.android.com/training/data-storage/shared-preferences | SharedPreferences : lecture et écriture |
| https://developer.android.com/training/data-storage/app-specific | Fichiers internes (FileInputStream/FileOutputStream) |
| https://developer.android.com/reference/java/net/HttpURLConnection | HttpURLConnection natif pour les appels réseau |
| https://developer.android.com/reference/android/content/Intent | Intent et passage de données entre activités |
| https://developer.android.com/training/basics/intents/result | ActivityResultLauncher pour retour de résultat |
| https://developer.android.com/guide/topics/ui/menus | Toolbar, menu d'options, menu contextuel |
| https://developer.android.com/reference/android/net/ConnectivityManager | Vérification de la connexion réseau |
| https://developer.android.com/reference/java/util/concurrent/Executors | Executors.newSingleThreadExecutor() pour le thread background |

---

### API TMDB

| Source | Notion étudiée |
|--------|---------------|
| https://developers.themoviedb.org/3/getting-started | Authentification et structure des requêtes TMDB |
| https://developers.themoviedb.org/3/search/search-movies | Endpoint de recherche de films par titre |
| https://developers.themoviedb.org/3/discover/movie-discover | Endpoint discover avec filtre genre Fantasy (14) |
| https://developers.themoviedb.org/3/getting-started/images | Construction des URLs d'affiches (w500) |

---

### Bibliothèques

| Source | Notion étudiée |
|--------|---------------|
| https://github.com/bumptech/glide | Glide : chargement asynchrone d'images depuis URL |
| https://developer.android.com/reference/org/json/JSONObject | Parsing JSON natif (JSONObject, JSONArray) |

---

### Ressources complémentaires

| Source | Notion étudiée |
|--------|---------------|
| https://developer.android.com/reference/android/os/Handler | Handler/Looper pour timer SplashActivity |
| https://stackoverflow.com/questions/6343166/how-can-i-fix-android-os-networkonmainthreadexception | Pourquoi les appels réseau doivent être en background |
| https://developer.android.com/training/appbar | Configuration de la Toolbar comme ActionBar |
