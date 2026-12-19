# Compilazione automatica APK con GitHub Actions

1. Accedi a https://github.com e crea un repository privato, ad esempio `pizzeria-digital-signage`, con ramo `main`.
2. Estrai lo ZIP. Carica **il contenuto** della cartella PizzeriaDigitalSignage nella radice del repository, inclusa la cartella nascosta `.github`. Il file `.github/workflows/build-apk.yml` deve trovarsi esattamente a quel percorso. Puoi usare GitHub Desktop oppure Git. Con il caricamento web, verifica esplicitamente che il workflow sia presente; se manca, crealo tramite Add file > Create new file, indicando il percorso completo e copiando il contenuto.
3. Apri Actions > Compila APK Pizzeria > Run workflow > Run workflow (ramo main). Anche ogni push su main avvia la compilazione.
4. Attendi il risultato verde. Apri la singola esecuzione e, in Artifacts, scarica Pizzeria-APK. Estrai lo ZIP scaricato: contiene PizzeriaDisplay.apk e PizzeriaManager.apk.
5. Trasferisci i file sui dispositivi e autorizza l'installazione da fonti sconosciute per l'app usata per aprirli. Configura il server come descritto nel README.md.

## Firma e aggiornamenti
Gli APK sono build debug firmate, destinate a test e installazione diretta, non alla pubblicazione sul Play Store. Senza una chiave persistente, GitHub può generare una firma diversa a ogni build: per aggiornare potrebbe essere necessario disinstallare la versione precedente (perdendo dati e configurazione).
Per mantenere la firma, prima della prima build puoi creare una chiave debug con Java keytool:

```
keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
```

In PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path 'debug.keystore').Path))`.
Copia il risultato in Settings > Secrets and variables > Actions > New repository secret, nome `DEBUG_KEYSTORE_BASE64`. Conserva la chiave privatamente; non caricarla nel repository. Questa firma debug non è adatta alla distribuzione commerciale sicura.

## Limiti
Il workflow usa JDK 17, Gradle 8.9, Android SDK 35 e verifica le firme. Non è stato eseguito su GitHub in questo ambiente; eventuali errori di compilazione saranno visibili nei log Actions. Il server non viene distribuito automaticamente. Il codice applicativo rimane quello del prototipo originale. GitHub Actions è soggetto alle quote del proprio account.
