# Datenschutzrichtlinie — KitSheet

**Entwickler:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adresse:** 89 Queens Head Road, Birmingham, Vereinigtes Königreich  
**Paket:** `com.northfield.kitsheet`  
**Gültig ab:** 28. Dezember 2026

## 1. Offline-Speicherung
KitSheet speichert Ihre Pelican-Kofferbestände, Geräteseriennummern, Tagessatz-Vorlagen und Dreh-Dispos lokal auf Ihrem Gerät über Android Room und DataStore. Für die Kernfunktionen ist kein Konto oder Login erforderlich.

## 2. Kameraberechtigungen
`android.permission.CAMERA` wird ausschließlich dann verwendet, wenn Sie den Serien- und Koffer-Scanner öffnen, um Geräteetiketten oder Kofferinhalte zu fotografieren. Fotos werden niemals hochgeladen, es sei denn, Sie lösen die Gemini AI-Analyse im Pro-Modus ausdrücklich aus.

## 3. Optionaler Cloud-Sync & Gemini AI (Pro)
Wenn Sie sich in den Pro-Einstellungen mit Google anmelden, werden Ihre Daten über die Firebase Identity Platform (`kit-sheet-mjbgx`) authentifiziert und ausschließlich mit Ihrem privaten Benutzerdatensatz in Cloud Firestore (`kit-sheet`) synchronisiert. Bei der Nutzung des Gemini AI Brief-Extractors oder Foto-Audits werden übermittelte Texte oder Bilder über Firebase AI Logic (`gemini-2.5-flash`) verarbeitet, um strukturierte Daten zurückzugeben.

## 4. Käufe und Werbung
In-App-Abonnements und lebenslange Freischaltungen werden sicher über Google Play Billing abgewickelt. KitSheet enthält **keinerlei Drittanbieter-Werbe-SDKs** und **keinerlei Verhaltensverfolgung**.

## 5. Kontakt und Datenlöschung
Um die Löschung optionaler Cloud-synchronisierter Datensätze anzufordern oder Datenschutzfragen zu stellen, schreiben Sie an `maanindersinghsidhu@gmail.com`.
