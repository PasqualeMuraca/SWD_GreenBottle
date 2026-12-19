# Pipeline CI/CD – GreenBottle

Descrizione del workflow GitHub Actions definito in `.github/workflows/ci.yml`.

## Panoramica

La pipeline `CI/CD Pipeline` verifica ad ogni modifica che il progetto (Spring Boot, Java 21):
1. rispetti lo stile di codice (Checkstyle);
2. si compili;
3. superi i test automatici;
4. produca il JAR eseguibile;
5. renda il JAR scaricabile come artefatto.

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

Il job avvia un container di servizio MySQL:
- immagine `mysql:8.0`;
- database `greenbottledb`, utente `root` / password `root` (coerenti con `application.properties`);
- porta `3306:3306` mappata sull'host;
- health check `mysqladmin ping` ogni 10s (timeout 5s, 10 tentativi).

I test **non** usano questo servizio: girano su H2 in memoria (vedi sotto). MySQL resta nel job per allineare l'ambiente a `docker-compose.yml` e avere un DB pronto all'uso, ma nessuno step si connette ad esso.

### Database dei test

I test usano H2 in memoria:
- dipendenza `com.h2database:h2` con scope `test` nel `pom.xml`;
- configurazione in `src/test/resources/application.properties`, che sovrascrive `src/main/resources/application.properties` durante i test;
- URL `jdbc:h2:mem:greenbottletest;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;MODE=MySQL` con `ddl-auto=create-drop`.

Così i test sono indipendenti da un MySQL esterno e ripetibili in locale e in CI. MySQL 8.0 resta necessario per eseguire l'applicazione (vedi `docker-compose.yml`).

### Step

| # | Step | Comando | Funzione |
|---|---|---|---|
| 1 | Checkout code | `actions/checkout@v4` | Scarica il codice sul runner. |
| 2 | Set up JDK 21 | `actions/setup-java@v4` | Installa Temurin 21 e abilita la cache Maven. |
| 3 | Make Maven wrapper executable | `chmod +x mvnw` | Rende eseguibile lo script su Linux. |
| 4 | Check code style | `./mvnw -B checkstyle:check` | Esegue Checkstyle (`google_checks.xml`, severità `warning`) su sorgenti e test. |
| 5 | Run tests | `./mvnw -B clean test` | Pulisce e lancia tutti i test su H2 (`-B` = batch mode). |
| 6 | Upload test reports | `actions/upload-artifact@v4` | Carica i report Surefire (`target/surefire-reports/`), anche se i test falliscono (`if: always()`). |
| 7 | Build application | `./mvnw -B package -DskipTests` | Crea il JAR (test già eseguiti). |
| 8 | Upload JAR artifact | `actions/upload-artifact@v4` | Carica il JAR, solo `if: success()`. |

### Artefatto

- nome: `greenbottle-<SHA del commit>` (build univoche);
- file: `target/greenbottle-0.0.1-SNAPSHOT.jar` (da `artifactId`/`version` del `pom.xml`);
- retention: 30 giorni.

## Flusso

```
push / PR su master
  -> runner ubuntu-latest + servizio MySQL 8.0 (health check, non usato dai test)
  -> checkout + JDK 21 + cache Maven + chmod mvnw
  -> ./mvnw -B checkstyle:check   (se fallisce: job fallito, nessun JAR)
  -> ./mvnw -B clean test         (H2 in memoria; se fallisce: job fallito, nessun JAR)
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
| Unitari (Mockito) | `unitTest`: 30 classi, tra cui `EncryptorUtilTest`, `SessionCarrelloTest`, `OrdineDirectorTest`, `FiltroFormTest`, `RegistrazioneFormTest`, `OrdineFormTest`, `AbbonamentoFormTest`, `DataFormTest`, `LoginFormTest`, i test dei controller (`LoginControllerTest`, `RegistrazioneControllerTest`, `ProdottoControllerTest`, `DashboardAdminControllerTest`, `AggiungiAlCarrelloControllerTest`, ...) e dei filtri (`AdminFilterTest`, `ClienteFilterTest`, `FilterConfigTest`) |

Totale: 177 test.

## Riproduzione locale

1. Installare JDK 21 (non serve alcun database per i test);
2. Eseguire `./mvnw -B checkstyle:check` e `./mvnw -B clean test` (su Windows `mvnw.cmd`);
3. Per il JAR: `./mvnw -B package -DskipTests`.

## Osservazioni

- Nessun deploy automatico: eventualmente aggiungere un job con `needs: build-and-test`.
- Il servizio MySQL è avviato ma non usato dai test (che girano su H2): va tenuto presente se in futuro si aggiungono test di integrazione su MySQL reale.
- `clean test` + `package` compila due volte: basterebbe `./mvnw -B clean package`.
- Action fissate a `@v4`: si possono fissare a uno SHA specifico.
