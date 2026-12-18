# Pipeline CI/CD – GreenBottle

Descrizione del workflow GitHub Actions definito in `.github/workflows/ci.yml`.

## Panoramica

La pipeline `CI/CD Pipeline` verifica ad ogni modifica che il progetto (Spring Boot, Java 21):
1. si compili;
2. superi i test automatici;
3. produca il JAR eseguibile;
4. renda il JAR scaricabile come artefatto.

Nonostante il nome, non c'è alcuna fase di deploy: il workflow si ferma a build e test.

## Trigger

```yaml
on:
  push:
    branches: [ master ]
  pull_request:
    branches: [ master ]
```

Viene eseguita ad ogni `push` su `master` e ad ogni pull request verso `master`, così nessuna modifica arriva sul branch principale senza validazione.

## Permessi

`permissions: contents: read` limita il `GITHUB_TOKEN` alla sola lettura del repository (principio del minimo privilegio): la pipeline legge il codice e non deve scriverci.

## Job `build-and-test`

Unico job, su runner `ubuntu-latest` ("Build and Test with Java 21").

### Servizio MySQL

I test di integrazione e JPA si aspettano un database su `localhost:3306`, quindi il job avvia un container di servizio:
- immagine `mysql:8.0`;
- database `greenbottledb`, utente `root` / password `root` (coerenti con `application.properties`);
- porta `3306:3306` mappata sull'host;
- health check `mysqladmin ping` ogni 10s (timeout 5s, 10 tentativi) per attendere che MySQL sia pronto prima dei test.

### Step

| # | Step | Comando | Funzione |
|---|---|---|---|
| 1 | Checkout code | `actions/checkout@v4` | Scarica il codice sul runner. |
| 2 | Set up JDK 21 | `actions/setup-java@v4` | Installa Temurin 21 e abilita la cache Maven. |
| 3 | Make Maven wrapper executable | `chmod +x mvnw` | Rende eseguibile lo script su Linux. |
| 4 | Run tests | `./mvnw -B clean test` | Pulisce e lancia tutti i test (`-B` = batch mode). |
| 5 | Upload test reports | `actions/upload-artifact@v4` | Carica i report Surefire (`target/surefire-reports/`), anche se i test falliscono (`if: always()`). |
| 6 | Build application | `./mvnw -B package -DskipTests` | Crea il JAR (test già eseguiti). |
| 7 | Upload JAR artifact | `actions/upload-artifact@v4` | Carica il JAR, solo `if: success()`. |

### Artefatto

- nome: `greenbottle-<SHA del commit>` (build univoche);
- file: `target/greenbottle-0.0.1-SNAPSHOT.jar` (da `artifactId`/`version` del `pom.xml`);
- retention: 30 giorni.

## Flusso

```
push / PR su master
  -> runner ubuntu-latest + servizio MySQL 8.0 (health check)
  -> checkout + JDK 21 + cache Maven + chmod mvnw
  -> ./mvnw -B clean test   (se fallisce: job fallito, nessun JAR)
  -> ./mvnw -B package -DskipTests
  -> upload JAR (30 giorni) -> SUCCESS
```

Se uno step fallisce, i successivi non partono e il job risulta fallito (PR bloccata se il branch è protetto; push segnalato in rosso).

## Test eseguiti

| Area | Classi |
|---|---|
| Avvio | `GreenBottleApplicationTests` |
| Abbonamenti | `SottoscrizioneAbbonamentoTest` |
| Accesso | `RegistrazioneTest` |
| Area personale | `VisualizzaStoricoOrdiniTest` |
| Catalogo | `FiltraProdottiTest` |
| Ordini | `CreazioneOrdineTest`, `AccettazioneOrdineAdminTest`, `VisualizzaStatoOrdineTest` |
| JPA | `dataJPATests`: `AbbonamentoTest`, `CatalogoTest`, `OrdineTest`, `UtentiTest` |
| Unitari (Mockito) | `unitTest`: `EncryptorUtilTest`, `SessionCarrelloTest`, `OrdineDirectorTest`, `AccettazioneOrdineAdminControllerTest`, `FiltroFormTest`, `RegistrazioneFormTest`, `OrdineFormTest`, `AbbonamentoFormTest`, `DataFormTest` |

## Riproduzione locale

1. Avviare MySQL 8.0 con database `greenbottledb` e utente `root`/`root`;
2. Installare JDK 21;
3. Eseguire `./mvnw -B clean test` e `./mvnw -B package -DskipTests` (su Windows `mvnw.cmd`).

## Osservazioni

- Nessun deploy automatico: eventualmente aggiungere un job con `needs: build-and-test`.
- Credenziali in chiaro (`root`/`root`): accettabili per un DB usa-e-getta, meglio Secrets in produzione.
- JaCoCo (`docs/JaCoCo`) e Checkstyle (`google_checks.xml`) presenti ma non eseguiti dalla pipeline.
- `clean test` + `package` compila due volte: basterebbe `./mvnw -B clean package`.
- Action fissate a `@v4`: si possono fissare a uno SHA specifico.
