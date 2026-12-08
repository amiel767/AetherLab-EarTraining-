# GUIDE AGENT — EarTraining

> **Premier document obligatoire : `AGENT_MASTER.md`.** À chaque nouvelle session et
> après toute reprise de contexte, tous les agents, sous-agents et agents délégués
> commencent par lui et suivent son ordre de lecture sans saut. Les six documents
> `AGENT_MASTER.md`, `AGENT_DESIGNER.md`, `DESIGN_AGENT.md`, `DesignKit.md`,
> `AGENTS.md` et `GUIDE_AGENT.md` sont obligatoires à chaque session.
> `AGENT_DESIGNER.md` est relu intégralement avant chaque nouvelle tâche de
> conception ; `DESIGN_AGENT.md` est **obligatoire avant toute tâche visuelle**.
> `DesignKit.md` est la **bibliothèque de conception** : la consulter par section.
>
> **Ordre de démarrage :** `AGENT_MASTER.md` → `AGENT_DESIGNER.md` → `DESIGN_AGENT.md`
> → `DesignKit.md` → `kits/DesignKit/INDEX.md` + `README.md` → `AGENTS.md` → ce guide.
> `PROTOCOLE_AGENT_PRECISION.md` complète la méthode. Ce guide explique **où** sont
> les choses et **comment** les manipuler sans casser.

---

## 1. En une minute

EarTraining est une application **Android native** (Kotlin + Jetpack Compose) pour
l'entraînement auditif musical. Le produit est décrit par `ARCHITECTURE_PLAN.md` :
parcours FEEL → DISCOVER → RECOGNIZE → APPLY → REMEMBER, évaluations riches (pas de
QCM-only), Drone Studio, Pocket Mode audio-first, Musical Playground, Confusion
Laboratory, analytics, instruments et packs audio, trois coachs muets.

**État actuel du dépôt :** le plan produit et l'outillage agent existent ; le code
Android n'est pas encore créé. Ne pas inventer de chemins `app/src/...` ni de
symboles Kotlin. Quand le squelette sera créé, ce guide sera complété avec la carte
du code réelle.

---

## 2. Mettre l'environnement en place (sandbox effacée à chaque session)

```bash
bash tools/agents_restore.sh          # skills + plugins + état de l'environnement
bash tools/install_sdk.sh             # SDK Android minimal (si absent)
```

- JDK 21 : `apt-get install openjdk-21-jdk-headless` →
  `/usr/lib/jvm/java-21-openjdk-amd64`.
- SDK : `/workspace/android-sdk` (`platforms;android-36`, `build-tools;36.0.0`).
- `local.properties` : `sdk.dir=/workspace/android-sdk` seulement.
- **Maven Central renvoie 429** : toujours
  `--init-script tools/gradle-mirror.gradle`.

---

## 3. Compiler

Quand le module `:app` existera :

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export ANDROID_HOME=/workspace/android-sdk
./gradlew :app:compileDebugKotlin --init-script tools/gradle-mirror.gradle
./gradlew :app:assembleDebug --init-script tools/gradle-mirror.gradle
```

- Succès attendu : `BUILD SUCCESSFUL`. Toute autre erreur est une régression.
- **Un seul build Gradle à la fois** : vérifier `pgrep -f gradle` avant de lancer.
- Le build natif (si un moteur audio C++ est ajouté) exigera CMake + NDK ; ne pas
  l'activer sans demande.

---

## 4. Captures d'écran (Roborazzi + Robolectric, pas d'émulateur)

```bash
./gradlew :app:recordRoborazziDebug --tests "com.eartraining.<Screen>CaptureTest" \
  --init-script tools/gradle-mirror.gradle
```

- Il **faut** la tâche `recordRoborazziDebug` : `testDebugUnitTest` seul n'écrit
  **aucun PNG** (le test passe silencieusement).
- **Toujours** passer `--tests` : une boucle de rendu infinie bloque la suite.
- Qualifier paysage obligatoire pour coller au device :
  `@Config(qualifiers = "w851dp-h393dp-440dpi", sdk = [36])`.
  `RobolectricDeviceQualifiers.Pixel6` rend en **portrait** (trompeur).
- Un écran complet peut lever `AppNotIdleException` (animations infinies) :
  `mainClock.autoAdvance = false` puis `advanceTimeBy(...)` avant `captureRoboImage`.
- Sortie : `app/src/test/screenshots/`. Vérifier par `tools/shots_manifest.py`
  (OCR, md5, `diff_bbox`) ou `tools/verify_shots.py`.
- Tests Robolectric en JVM partagée : une exception non capturée peut être
  réattribuée au test suivant. Lancer par petits lots, jamais toute la suite.

---

## 5. Carte du dépôt

| Besoin | Où |
|---|---|
| Vision produit, pédagogie, évaluations, UX | `ARCHITECTURE_PLAN.md` |
| Constitution opérationnelle | `AGENTS/AGENT_MASTER.md` |
| Méthode design et traduction | `AGENTS/AGENT_DESIGNER.md`, `AGENTS/DESIGN_AGENT.md` |
| Directions et motifs visuels | `AGENTS/DesignKit.md` (par section) |
| Composants catalogués | `AGENTS/kits/DesignKit/INDEX.md`, `kits/StudioKit/INDEX.md` |
| Skills | `.agents/skills/` (inventaire : `README.md`) |
| Agents et commandes | `plugins/ear-toolkit/`, `ear-learning/`, `ear-ops/` |
| Outils | `tools/`, registre `tools/TOOLS.md` |
| Mémoire datée | `.openhands/memory/wiki/`, `lessons/`, `MEMORY.md` |
| Journal des messages | `docs/journal/AAAA-MM-JJ.md` |

Chercher un composant avant de dessiner : `python3 tools/design_lookup.py --text
'knob verre arc'`. Chercher un symbole (quand le code existera) :
`python3 tools/where.py <Symbole>`.

---

## 6. Pièges vérifiés (ne pas les re-découvrir)

- **Guillemets doubles mangés par le shell** : utiliser des guillemets **simples**
  (`--text 'abc def'`) et vérifier l'effet sur disque, pas le code de sortie.
- **`/tmp` est effacé** au redémarrage : écrire les artefacts sous `tools/` ou `work/`.
- **Un code de sortie de pipeline est celui du dernier maillon** : `cmd | grep` sort
  en 1 quand il n'y a pas de correspondance ; ce n'est pas un échec de la commande.
- **`design_evidence`** : un `inspect` est invalidé dès que le fichier change.
  Éditer d'abord, puis `inspect`, puis `decision`, puis `verify`.
- **Un rendu qui compile n'est pas un rendu validé** : capture + mesure (contraste,
  dimensions, diff) avant d'annoncer un résultat.
- **Deux builds Gradle en parallèle** font tomber la sandbox.
- **Maven Central 429** : sans le miroir, tout build échoue.

---

## 7. Travailler en parallèle (plusieurs agents sur le même dépôt)

- Ce dépôt peut être modifié par plusieurs conversations. Avant de toucher un
  fichier : `git fetch origin main`, comparer `HEAD...origin/main`.
- Si un autre agent touche **le même fichier** : s'arrêter et demander, ne pas
  écraser.
- Un index rempli (`git status` avec des `A`/`M`) n'est pas du travail perdu :
  vérifier par md5 contre `origin/main`.
- Les journaux et registres `.tsv` / `.jsonl` sont en `merge=union`
  (`.gitattributes`) : deux agents qui écrivent le même jour fusionnent.

---

## 8. Conventions de commit

- Format : `[EarTraining] <résumé> — Compile: OK` (ou `Compile: n/a` pour la doc).
- `Co-authored-by: openhands <openhands@all-hands.dev>`.
- Un commit par étape vérifiée ; ne pas laisser de travail non commité en fin d'étape.
- **Ne pas pousser vers le remote sans demande explicite** de l'utilisateur.
- **Ne JAMAIS déclencher de workflow/release GitHub** sans accord explicite.

---

## 9. Où sont les choses utiles

- **Design** : `AGENTS/DESIGN_AGENT.md` (règles d'or), `AGENTS/DesignKit.md`
  (directions), `AGENTS/kits/*/INDEX.md` (composants), `tools/design_lookup.py`,
  `tools/design_evidence.py`.
- **Captures** : `tools/shots_page.py` (page filtrée WebP), `tools/shots_manifest.py`
  (`SHOTS.txt`), `tools/verify_shots.py` (diff), `tools/serve.py` (port 12000).
- **Mémoire** : `tools/memory_wiki.py`, `tools/lessons.py`, `tools/retro.py`,
  `tools/learn_inbox.py`, `plugins/ear-learning/`.
- **Qualité de la chaîne** : `tools/skill_select.py`, `tools/skill_apply.py`,
  `tools/skill_gate.py`, `tools/toolchain_stress.py`, `tools/scaffold_audit.py`.
- **Conversations** : `tools/conv_*.py`, `tools/reasoning_show.py`,
  `tools/subagent.py`.

---

## 10. Le produit — points à ne pas contredire

Le plan est la référence ; en cas de doute, le relire avant d'inventer. Les
décisions structurantes (Android natif, Feel before naming, audio fondateur, pas de
QCM-only, XP non finalité, Pocket Mode audio-first, représentations interchangeables,
Sample-Pack séparé, trois coachs muets) sont rappelées dans `AGENTS.md`.

Les points encore **à spécifier** (nom commercial, compte/synchronisation, commandes
casque, téléchargement des packs, moteur de synthèse, seuils de maîtrise, durée des
séances, examens, micro/confidentialité, modèle économique) ne doivent pas être
traités comme des décisions prises : poser la question ou proposer, sans imposer.
