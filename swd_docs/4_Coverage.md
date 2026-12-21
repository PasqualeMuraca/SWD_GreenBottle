# Code Coverage con JaCoCo

[![Coverage](https://codecov.io/gh/PasqualeMuraca/SWD_GreenBottle/branch/master/graph/badge.svg)](https://app.codecov.io/gh/PasqualeMuraca/SWD_GreenBottle)

Report locale generato da Maven in `target/site/jacoco/index.html` (HTML) e
`target/site/jacoco/jacoco.xml` (XML, usato da Codecov in CI). La directory
`target/` non è versionata: i dati di questo documento sono quelli dell'ultima
esecuzione completa.

## Configurazione

Plugin `org.jacoco:jacoco-maven-plugin` versione **0.8.16** in `pom.xml`:

| Execution | Fase | Goal | Funzione |
|---|---|---|---|
| `prepare-agent` | `initialize` | `prepare-agent` | Strumenta i test tramite la property `jacoco.argLine` |
| `report` | `test` | `report` | Genera report HTML e XML in `target/site/jacoco` |
| `check` | `verify` | `check` | Verifica i quality gate e fa fallire la build se violati |

Quality gate (elemento `BUNDLE`, cioè l'intero progetto):

| Contatore | Soglia minima |
|---|---|
| `LINE` (COVEREDRATIO) | 80% |
| `BRANCH` (COVEREDRATIO) | 75% |
| `CLASS` (COVEREDRATIO) | 100% |

In `maven-surefire-plugin` l'argLine usa `@{jacoco.argLine}` (late property
replacement) insieme all'agent Mockito e a `-Xshare:off`, così l'esecuzione
standalone di PITest non fallisce quando la property non è ancora impostata.

## Risultati (215 test, tutti verdi)

| Contatore | Coperti / Totali | Percentuale | Soglia | Esito |
|---|---|---|---|---|
| Istruzioni | 3024 / 3059 | 98,9% | – | – |
| Linee | 775 / 787 | 98,5% | 80% | PASS |
| Branch | 216 / 228 | 94,7% | 75% | PASS |
| Metodi | 146 / 149 | 98,0% | – | – |
| Classi | 51 / 51 | 100% | 100% | PASS |

Tutti i gate JaCoCo sono superati (`mvnw clean verify` termina con BUILD SUCCESS).

### Classi con copertura più bassa

| Classe | Linee | Branch | Note |
|---|---|---|---|
| `GreenBottleApplication` | 1/3 (33,3%) | 100% | `main` non testato |
| `RenderCliente` | 13/17 (76,5%) | 5/6 (83,3%) | ramo 500 e `IOException` non coperti |
| `EncryptorUtil` | 14/15 (93,3%) | 100% | costruttore implicito non eseguito |
| `AbbonamentoController` | 45/47 (95,7%) | 18/22 (81,8%) | ramo di errore `post` non coperto |
| `OrdineDirector` | 47/48 (97,9%) | 100% | costruttore implicito non eseguito |
| `CreazioneOrdineController` | 103/105 (98,1%) | 37/40 (92,5%) | `typeMismatch` generico non testato |
| `VisualizzaCatalogoController` | 41/41 (100%) | 15/16 (93,8%) | un branch non coperto |

Altre classi con branch parzialmente scoperti: `LogoutController` (2/4),
`SessionCarrello` (17/18), `CreazioneOrdineController` (37/40) e
`AbbonamentoController` (18/22).

### Metodi/righe non coperti

- `GreenBottleApplication.main` (linea 13).
- `OrdineDirector.<init>` e `EncryptorUtil.<init>` (costruttori di default).
- `RenderCliente.getImage`: ritorno `500 INTERNAL_SERVER_ERROR` (linea 46) e
  `RenderCliente.loadDefaultImage`: gestione `IOException` (linee 65-68).
- `CreazioneOrdineController.post`: messaggio `typeMismatch` generico per campi
  diversi da `isSupporto`/`isRitiro` (linee 136-137).
- `AbbonamentoController.post`: ramo `else` con `sendError(404)` e `return "error"`
  (linee 152-154), oggi non raggiungibile dal normale flusso MVC.
- Branch mancanti in `SessionCarrello.getRealCarrello` (linea 35),
  `VisualizzaCatalogoController` (linea 90), `LogoutController` (linee 32/35),
  `AbbonamentoController.get` (linee 78-79) e `CreazioneOrdineController`
  (linee 84, 131, 155).

## Riproduzione e CI

```bash
./mvnw -B clean verify          # test + report JaCoCo + quality gate
```

In `.github/workflows/ci.yml` il job esegue `clean verify`, pubblica HTML/XML
come artifact e carica `target/site/jacoco/jacoco.xml` su Codecov usando il
segreto `CODECOV_TOKEN`. Il badge Codecov nell'anteprima del README punta a
questo documento.

## Piano di miglioramento

1. Testare il ramo 500 di `RenderCliente` rendendo iniettabile il caricamento
   dell'immagine di default (es. `ResourceLoader` sul classpath invece del
   percorso filesystem fisso) e simulando l'assenza della risorsa.
2. Aggiungere test per il ramo di errore di `AbbonamentoController.post` (o
   rimuovere il blocco difensivo morto) e per il `typeMismatch` generico di
   `CreazioneOrdineController`.
3. Coprire i branch di `LogoutController`, `SessionCarrello`,
   `VisualizzaCatalogoController` e i casi limite di validazione.
4. Valutare un test di bootstrap per `GreenBottleApplication` e costruttori
   espliciti/privati per le utility, senza esclusioni artificiali dal report.
