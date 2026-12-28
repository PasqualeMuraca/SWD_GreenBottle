# Mutation Testing con PITest

[![Mutation Tests](https://github.com/PasqualeMuraca/SWD_GreenBottle/actions/workflows/mutation.yml/badge.svg)](../README.md)

Questo documento descrive la configurazione di **PITest** e l'analisi dei mutanti generati.
I report `index.html` e `mutations.xml` sono prodotti in `target/pit-reports/`; poiché la directory `target/` non è
versionata,
i dati riportati si riferiscono all'ultima esecuzione completa.

## Configurazione

Per verificare la reale capacità dei test di unità di rilevare regressioni nel codice applicativo, è stato integrato nel
`pom.xml` il plugin `pitest-maven` (versione 1.30.2), con dipendenza `pitest-junit5-plugin` (versione 1.2.3) per JUnit
5:

- **Perimetro di analisi**: l'analisi di mutazione, in linea con la strategia adottata per la coverage, analizza
  l'intero
  progetto (`it.unisa.greenbottle.*` sia per le classi di produzione che per i test).
- **Operatori di mutazione**: i mutanti predefiniti di PITest sono stati mantenuti ed applicati alle classi di
  produzione.
  Sono quindi introdotte modifiche mirate sul bytecode quali inversione dei rami condizionali, rimozione di chiamate a
  metodi void, alterazione dei valori di ritorno e delle operazioni matematiche e modifiche ai confini relazionali.
- **Quality Gate**: sia la soglia minima di mutazione (`mutationThreshold`) che quella di copertura
  (`coverageThreshold`)
  sono
  state impostate all'80%, bloccando la build Maven qualora i valori risultino inferiori.

## Riproduzione e CI

Per l'esecuzione locale vengono usati i seguenti comandi:

```bash
./mvnw -B clean verify
./mvnw -B org.pitest:pitest-maven:mutationCoverage
```

che vanno eseguiti in quest'ordine poiché PITest opera su classi precedentemente compilate da Maven.

PITest ha un workflow dedicato, `.github/workflows/mutation.yml`, attivo su push e pull request verso `master`. Il badge
del
README è nativo del workflow e mostra l'esito del gate (`passing`/`failing`), mentre il punteggio numerico di
riferimento è
presente nel report HTML/XML, che resta scaricabile come artifact.

## Analisi dei risultati

L'esecuzione di PITest sulle 37 classi considerate ha evidenziato risultati molto positivi: su **334 mutazioni generate,
318 sono state uccise** (`KILLED`), per un *mutation score* del 95,2%. La *line coverage* sulle classi mutate si attesta
al
96% (735/762 righe), con una *test strength* del 96,4% (318/330) e ben **29 classi** al 100%. I 109 test selezionati
hanno
eseguito complessivamente 448 run di mutazione.
Per quanto riguarda i 16 mutanti non uccisi, abbiamo 12 sopravvissuti (`SURVIVED`) e 4 senza copertura (`NO_COVERAGE`),
legati a porzioni di codice non eseguite. Complessivamente, rientrano in tre categorie: boundary/condizioni, chiamate
void rimosse ed errori/ritorni non coperti.

## Piano di mantenimento e miglioramento

Per consolidare l'affidabilità della suite e prevenire regressioni, i controlli continueranno a far parte della pipeline
di CI.
Per quanto riguarda le migliorie future:

1. Aggiungere i seguennti test di confine: ordine con quantità pari allo stock, `id = 0` per accettazione ordine e
   visualizzazione stato, e stato `GOLD`/`SILVER` validi e non validi in
   `AbbonamentoController`.
2. Verificare con assertion esplicite gli attributi impostati su
   `HttpServletRequest` (status e message) e i campi `composizioni`/`admin`
   prodotti da `OrdineBuilder.build`.
3. Coprire il ramo di errore di `AbbonamentoController.post` e la gestione `IOException`/500 di `RenderCliente` tramite
   il
   caricamento di risorse iniettabili.
4. Aggiungere test per il ramo `setStatus(200)` di `RegistrazioneController`.
