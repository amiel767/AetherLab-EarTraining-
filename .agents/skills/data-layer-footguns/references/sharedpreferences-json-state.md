# SharedPreferences + JSON blobs : version, isolation par cle, sweep, writer

Mesure sur `app/src/main/java/com/soundstage/mixer/model/AppStatePersistence.kt`
(1133 lignes, **62 cles**, 8 `apply()`, 0 `commit()`, **0 version de schema**) : 21 des 26
references Room/SQL/reseau/paging ne s'appliquent pas a ce fichier. Voici ce qui s'applique.

## Trap 1 — une cle corrompue efface TOUT l'etat

`:595-597` parse `tracks_json` **sans try interne**, alors que `:664-665` isole `fx` :

```kotlin
val tracksJson = prefs.getString(KEY_TRACKS_JSON, null)
if (tracksJson != null) { val array = JSONArray(tracksJson)   // pas de try
```

Le `catch` global `:1004-1006` renvoie `null` : theme, audio, echelle et patches sont
perdus a cause d'une seule cle.

Correctif : decoder **par cle**, avec un repli qui conserve le reste.

```kotlin
val tracks = runCatching { JSONArray(prefs.getString(K, "[]")!!) }
    .getOrElse { Log.w(TAG, "tracks_json illisible, on garde le reste"); JSONArray() }
```

## Trap 2 — pas de version de schema

`grep -c 'schema_version|version'` = **0**. Une migration de forme de blob ne peut pas etre
detectee : l'ancien JSON est relu comme s'il avait la nouvelle forme.

Correctif : `KEY_SCHEMA = "schema_version"`, ecrit a chaque sauvegarde, lu en premier, et
une fonction `migrate(from, to)` par palier. Un champ version que personne ne branche est
pire que rien.

## Trap 3 — le sweep « tout ce qui finit par `_json` »

`:107-109` (`clearRestorableState`) :

```kotlin
prefs.all.keys.filter { it.endsWith("_json") || it in stateKeys }.forEach { editor.remove(it) }
```

Le commentaire dit « session seulement », mais `patches_json`, `drum_kits_json`,
`midi_mappings_json`, `keyboard_mappings_json` finissent aussi par `_json` : ce que
l'utilisateur a cree part avec la session.

Correctif : une **liste explicite** de cles de session (`SESSION_KEYS`), jamais un motif
large ; un test qui verifie qu'une cle authored survit a `clearRestorableState()`.

## Trap 4 — plusieurs writers, aucun ordre

`saveAppState` (`:483-552`) et `saveString` (`:1054-1068`) ouvrent des editors concurrents ;
8 `apply()` et 0 `commit()`. Deux sauvegardes rapprochees peuvent s'ecraser partiellement.

Correctif : un seul writer (mutex ou file d'ecriture unique), et un `apply()` par
transaction logique plutot qu'un par cle.

## Trap 5 — l'early-return qui jette un etat valide

`:561-563` sort tot si `BPM` et `tracks_json` sont absents — un etat compose uniquement de
reglages (theme, audio, echelle) est alors ignore.

Correctif : tester la presence d'**au moins une** cle connue, pas deux cles privilegiees.
