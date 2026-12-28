# Code Coverage con JaCoCo

[![Coverage](https://codecov.io/gh/PasqualeMuraca/SWD_GreenBottle/branch/master/graph/badge.svg)](https://app.codecov.io/gh/PasqualeMuraca/SWD_GreenBottle)

Questo documento descrive la configurazione di **JaCoCo** e l'analisi dei risultati di copertura dei test per
**GreenBottle**.
La coverage è disponibile tramite Codecov al seguente link: https://app.codecov.io/gh/PasqualeMuraca/SWD_GreenBottle,
mentre i report sono generati in `target/site/jacoco/`. La directory `target/`, inoltre, non è versionata quindi i dati
riportati fanno riferimento all'ultima esecuzione.

## Configurazione

L'analisi della code coverage è affidata al plugin `jacoco-maven-plugin`, versione 0.8.16, e configurato nel `pom.xml`
con
tre esecuzioni configurate:

- `prepare-agent` (fase `initialize`): strumenta i test tramite la property `jacoco.argLine`;
- `report` (fase `test`): genera i report HTML ed XML in `target/site/jacoco`;
- `check` (fase `verify`): verifica i quality gate e fa fallire la build in caso di violazione.

## Soglie impostate

È stato scelto di applicare la coverage all'intero progetto, per cui usiamo l'elemento `BUNDLE`, e abbiamo selezionato
le
seguenti soglie:

- `Line`: minimo 80%
- `Branch`: minimo 75%
- `Class`: 100%

Inoltre, in `maven-surefire-plugin` l'`argLine` usa `@{jacoco.argLine}` (per effettuare late property replacement)
insieme
all'agent Mockito e a `-Xshare:off`, così che l'esecuzione standalone di PITest non fallisca quando la property non è
ancora impostata.

## Analisi dei risultati

A seguito del rafforzamento dei test di unità preesistenti e dell'aggiunta dei nuovi (per un totale di 215 test), i
quality gate sono tutti superati con successo (build terminata con `BUILD SUCCESS`):

- Line coverage al 98,5% (775/787).
- Branch coverage al 94,7% (216/228).
- Class coverage al 100% (51/51).
- Vale la pensa specificare anche la coverage per le istruzioni (98,9%) ed i metodi (98,0%).

Per quanto riguarda metodi e righe non coperte, si tratta principalmente di:

- Costruttori impliciti non eseguiti in `OrdineDirector` ed `EncryptorUtil`, oltre al metodo `main` in
  `GreenBottleApplication`.
- Branch non raggiungibili dal normale flusso MVC, come `AbbonamentoController.post`, o casi di errori specifici come il
  ramo 500 con `IOException` in `RenderCliente`.

## Riproduzione e CI

```bash
./mvnw -B clean verify          # test + report JaCoCo + quality gate
```

In `.github/workflows/ci.yml` il job esegue `clean verify`, pubblica i file HTML/XML
come artifact e carica `target/site/jacoco/jacoco.xml` su Codecov usando il token segreto `CODECOV_TOKEN`. Il badge
Codecov nell'anteprima di questo README punta a
tale documento.

## Piano di mantenimento e miglioramento della coverage

Per consolidare l'affidabilità della suite e prevenire regressioni, i controlli con JaCoCo resteranno attivi nella
pipeline.
Per quanto riguarda le migliorie future:

1. Testare il ramo 500 di `RenderCliente` rendendo iniettabile il caricamento
   dell'immagine di default per simularne l'assenza.
2. Coprire il ramo di errore di `AbbonamentoController.post` ed i branch mancanti di `LogoutController`,
   `SessionCarrello` e `VisualizzaCatalogoController`.
3. Valutare un test di bootstrap per `GreenBottleApplication` e l'introduzione di costruttori
   espliciti/privati per le classi utility, per evitare esclusioni artificiali dal report.
