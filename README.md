# SimpleBrowser

Ein einfacher, anpassbarer Android-Browser (Kotlin + WebView). Open Source unter MIT-Lizenz.

## Funktionen
- **Suchmaschine wählbar**: DuckDuckGo, Google, Bing, Brave, Ecosia, Startpage, Qwant oder eigene Adresse (`%s` = Suchbegriff)
- **Personalisierung**: Hell/Dunkel/System, sechs Akzentfarben, Textgröße, Webseiten abdunkeln
- **Schnellzugriff (Speed Dial)** als Startseite mit eigenen Lesezeichen (lange drücken zum Entfernen)
- Eigene Startseite einstellbar
- Desktop-Seite, JavaScript an/aus, Seite teilen
- Einfacher Werbeblocker (kleine Domain-Liste)
- **Einführung beim ersten Start**: erklärt, dass die optionalen Geräteadmin-Rechte aktuell für nichts benutzt werden
- Adminrechte jederzeit in den Einstellungen erteilen oder entziehen

## Bauen
**Android Studio:** Ordner öffnen, Gradle-Sync abwarten, Run.

**Kommandozeile** (Gradle 8.7+, JDK 17, Android SDK):
```
gradle assembleDebug
```
APK: `app/build/outputs/apk/debug/`

**GitHub Actions:** Jeder Push auf `main` baut automatisch eine APK (Reiter *Actions* → Artifacts).
Ein Tag wie `v1.1` hängt die APK zusätzlich an ein GitHub-Release.

> Tipp: In Android Studio einmal `gradle wrapper` im Terminal ausführen und die Dateien `gradlew`, `gradlew.bat`
> und `gradle/wrapper/` mit einchecken.

## Anpassen
- Package-Name `de.example.simplebrowser` in `app/build.gradle.kts`, Manifest und Kotlin-Dateien ändern.
- In `LICENSE` deinen Namen eintragen.

## Datenschutz
Die App sammelt keine Daten und hat keine Tracker. Einstellungen und Lesezeichen liegen nur lokal auf dem Gerät.

## Mitmachen
Issues und Pull Requests sind willkommen.
