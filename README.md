# Pizzeria Digital Signage — prototipo 1.0
Due moduli Android Kotlin, un server Python 3 senza dipendenze esterne.

## Compilazione
Installare Android Studio con SDK 35, JDK 17 e Gradle 8.9. Aprire questa cartella come progetto Gradle. Se necessario creare il wrapper con `gradle wrapper --gradle-version 8.9`. Sincronizzare, poi Build > Generate App Bundles or APKs > Generate APKs, oppure `gradle :display:assembleDebug :manager:assembleDebug`. Gli APK debug si trovano nei rispettivi moduli in build/outputs/apk/debug. Non sono inclusi APK precompilati.

## Server
Su un PC o mini-PC sempre acceso nella pizzeria, dalla cartella server, impostare una chiave casuale lunga almeno 24 caratteri (generabile con `python -c "import secrets; print(secrets.token_hex(32))"`). Linux/macOS: `export PIZZERIA_TOKEN='CHIAVE_GENERATA'`; PowerShell: `$env:PIZZERIA_TOKEN='CHIAVE_GENERATA'`. Avviare `python server.py`. Consentire la porta 8080 solo sulla rete privata. Usare l'indirizzo LAN del PC, ad esempio http://192.168.1.20:8080 (esempio, sostituire).
Per accesso remoto configurare un dominio e Caddy con HTTPS, o un tunnel HTTPS autenticato a livello applicativo, verso LO STESSO server. Non esporre la porta 8080 su Internet. L'HTTP locale non cifra la chiave: usare una rete privata fidata o HTTPS anche in LAN. Non usare due server indipendenti. Il server è un prototipo, senza ruoli distinti, rate limiting o gestione automatica dello spazio; non esporlo in produzione senza revisione di sicurezza.

## Uso
Installare display sulla TV e manager sul telefono. Inserire in entrambi gli URL locale e remoto, la stessa chiave e un ID (tv1, tv2...). Sulla TV premere OK per modificare configurazione. Nel Manager caricare l'ID, aggiungere slide, scegliere foto/video dal dispositivo, attendere conferma del caricamento prima di salvare la slide, poi pubblicare. Per cambiare TV inserire un altro ID e caricare. Le modifiche non pubblicate vengono perse quando si cambia TV. La pausa si pubblica immediatamente. Le TV interrogano il server ogni cinque secondi circa e conservano localmente l'ultima playlist scaricata. Foto e video fino a 100 MB lato server; preferire JPEG/PNG e MP4 H.264. Il video si ripete fino alla durata della slide. Menu e offerte sono testo libero e prezzo, non un catalogo strutturato. Il tasto freccia sposta una slide verso l'alto.

## Limiti e verifica
Prototipo sorgente, non compilato né testato su Android in questo ambiente. Nessun avvio automatico al boot, transizioni, programmazione oraria, anteprima grafica o rilevamento automatico delle TV. Nessuna garanzia di 4K: dipende dal dispositivo. Upload e download in memoria, non adatti a file molto grandi. La pausa riporta alla prima slide e non è un fermo immagine esatto. Modifiche concorrenti: ultima pubblicazione prevale. I file multimediali non vengono eliminati automaticamente. Conservare backup della cartella data. Per installazione commerciale servono test su hardware reale e firma release.
