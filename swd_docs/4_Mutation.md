# Mutation Testing con PITest

[![Mutation Tests](https://github.com/PasqualeMuraca/SWD_GreenBottle/actions/workflows/mutation.yml/badge.svg)](../README.md)

Report locale generato in `target/pit-reports/index.html` (HTML) e
`target/pit-reports/mutations.xml` (XML). La directory `target/` non è
versionata: i dati seguenti si riferiscono all'ultima esecuzione completa.

## Configurazione

Plugin `org.pitest:pitest-maven` versione **1.30.2** in `pom.xml`, con
dipendenza `org.pitest:pitest-junit5-plugin` versione **1.2.3** per JUnit 5.

| Parametro | Valore |
|---|---|
| `targetClasses` | `it.unisa.greenbottle.*` |
| `targetTests` | `it.unisa.greenbottle.*` |
| `mutationThreshold` | 80% |
| `coverageThreshold` | 80% |
| `timeoutConstant` | 5000 ms |
| `timeoutFactor` | 1.5 |
| `outputFormats` | `HTML`, `XML` |

I mutanti predefiniti di PITest (condizioni, boundary, ritorni, chiamate void,
operazioni matematiche) sono applicati alle classi di produzione; i test
unitari, web e di persistenza esistenti uccidono i mutanti. I report sono
prodotti in `target/pit-reports/`.

```bash
./mvnw -B clean verify
./mvnw -B org.pitest:pitest-maven:mutationCoverage
```

L'ordine è importante: PITest usa le classi compilate da Maven; dopo
`mutationCoverage` il report HTML/XML viene caricato come artifact in CI e il
goal fallisce se la mutation score scende sotto l'80%.

PITest gira in un workflow dedicato, `.github/workflows/mutation.yml`, su push
e pull request verso `master`. Il badge del README è il badge nativo del
workflow e mostra l'esito del gate (`passing`/`failing`); il report HTML/XML
resta scaricabile come artifact `pitest-reports`. Il punteggio numerico di
riferimento è riportato in questo documento.

## Risultati

| Metrica | Valore | Soglia | Esito |
|---|---|---|---|
| Mutazioni generate | 334 | – | – |
| Uccise (KILLED) | 318 (95,2%) | 80% | PASS |
| Sopravvissute (SURVIVED) | 12 | – | – |
| Senza copertura (NO_COVERAGE) | 4 | – | – |
| Test strength | 96,4% (318/330) | – | – |
| Line coverage classi mutate | 735/762 (96%) | 80% | PASS |
| Classi | 37 (29 al 100%) | – | – |

Tutti i gate PITest sono superati: mutation score **95,2%** e coverage
**96%**. I 109 test selezionati hanno eseguito 448 run di mutazione.

### Aree con punteggio più basso

| Classe | Uccise / Totali | Score |
|---|---|---|
| `RenderCliente` | 8/10 | 80,0% |
| `AbbonamentoController` | 18/22 | 81,8% |
| `AggiungiAlCarrelloController` | 5/6 | 83,3% |
| `VisualizzaStoricoOrdiniController` | 22/26 | 84,6% |
| `AccettazioneOrdineAdminController` | 7/8 | 87,5% |
| `RegistrazioneController` | 7/8 | 87,5% |
| `OrdineBuilder` | 21/23 | 91,3% |
| `VisualizzaStatoOrdineController` | 17/18 | 94,4% |

Le altre 29 classi sono al 100%.

### Mutanti sopravvissuti o non coperti

- **Boundary/condizioni:** `AccettazioneOrdineAdminController.post` (linea 44,
  `id <= 0` → `< 0`), `VisualizzaStatoOrdineController.get` (linea 57,
  `id < 0` → `<= 0`), `AggiungiAlCarrelloController.post` (linea 39,
  quantità uguale alla disponibilità), `VisualizzaStoricoOrdiniController.get`
  (linea 117, condizione negata), `AbbonamentoController.get` (linee 78-79,
  validazione tipo vuoto/SILVER/GOLD).
- **Chiamate void rimosse:** `VisualizzaStoricoOrdiniController.get` (linee
  95, 104, 105: `request.setAttribute`), `OrdineBuilder.build` (linee 103,
  106: `setComposizioni`/`setAdmin`), `RegistrazioneController.post` (linea 84:
  `response.setStatus`).
- **Ritorni/errori non coperti:** `AbbonamentoController.post` (linee 152, 154:
  `sendError` e `return "error"`), `RenderCliente.getImage` (linea 46: `500`),
  `RenderCliente.loadDefaultImage` (linea 67: `printStackTrace`).

## Piano di miglioramento

1. Aggiungere test di confine con quantità pari allo stock
   (`AggiungiAlCarrelloController`), `id = 0` per accettazione ordine e
   visualizzazione stato, e stato `GOLD`/`SILVER` validi e non validi in
   `AbbonamentoController`.
2. Verificare con assertion esplicite gli attributi impostati su
   `HttpServletRequest` (status e message) e i campi `composizioni`/`admin`
   prodotti da `OrdineBuilder.build`.
3. Coprire il ramo di errore di `AbbonamentoController.post` (o eliminare il
   codice morto) e la gestione `IOException`/500 di `RenderCliente` tramite
   caricamento risorsa iniettabile.
4. Aggiungere test per il ramo `setStatus(200)` di `RegistrazioneController` e
   per i casi limite evidenziati; rieseguire PITest in CI per prevenire
   regressioni.
