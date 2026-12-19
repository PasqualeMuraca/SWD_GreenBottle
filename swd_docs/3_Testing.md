# Testing – GreenBottle

Documento di riferimento per la strategia di test del progetto.

## Introduzione
Nel progetto originale era già presente una test suite con Junit e Mockito. È stata migliorata ed estesa ai fini del 
corso di SWD nelle modalità di seguito presentate.

## Strumenti e versioni

| Strumento | Versione | Uso |
|---|---|---|
| Java | 21 | Linguaggio del progetto |
| Spring Boot | 3.4.1 | Gestisce le versioni delle dipendenze di test |
| JUnit Jupiter | 6.1.3 | Definizione ed esecuzione dei test |
| Mockito | 5.24.0 | Mock delle dipendenze esterne |
| Maven Surefire | gestito dal parent | Esecuzione dei test in locale e in CI |

Le versioni di JUnit e Mockito sono indicate nel `../pom.xml` (`junit-jupiter.version` e `mockito.version`) e sostituiscono quelle gestite da Spring Boot 3.4.1.

## Principi FIRST

Ogni test segue i principi FIRST:
- **Fast**: i test unitari non avviano il contesto Spring e girano in pochi millisecondi.
- **Independent**: ogni test prepara i propri dati e non dipende dall'ordine di esecuzione.
- **Repeatable**: stessi dati e stessi risultati in locale e in CI (MySQL 8.0 con `greenbottledb`).
- **Self-validating**: ogni test usa assertion JUnit (`assertEquals`, `assertTrue`, `assertThrows`, ...), senza controlli manuali o `println`.
- **Thorough**: coprono percorsi validi, dati di input non validi, casi limite e gestione degli errori.

## Tipi di test

| Tipo | Classi | Descrizione |
|---|---|---|
| Unitari (Mockito) | `unitTest.*` | Logica di utility, form, carrello, builder di ordini e controller con DAO/sessione mockati. Nessun contesto Spring. |
| Web (MockMvc) | `accessoTest.*`, `catalogoTest.*`, `ordineTest.*`, `abbonamentoTest.*`, `areaPersonaleTest.*` | Chiamate HTTP ai controller con `@SpringBootTest`, `@AutoConfigureMockMvc` e `@MockitoBean` per i DAO. |
| Persistenza (JPA) | `dataJPATests.*` | Query e salvataggio su MySQL reale con `@DataJpaTest`; verificano relazioni e filtri del catalogo. |

## Mocking

- Mockito 5 con `@ExtendWith(MockitoExtension.class)`, `@Mock` e `@InjectMocks` per i test unitari.
- `@MockitoBean` di Spring nei test web: i DAO (`ClienteDao`, `OrdineDao`, `ProdottoDao`, `CategoriaDao`, `AbbonamentoDao`, ...) e le sessioni (`SessionCliente`, `SessionAdmin`, `SessionCarrello`) sono sostituiti da mock.
- I test JPA usano il database MySQL indicato in `application.properties`; il workflow CI avvia un servizio MySQL 8.0.

## Aree critiche coperte

- Accesso: validazione di `RegistrazioneForm`, cifratura/decifratura in `EncryptorUtil`.
- Catalogo: validazione di `FiltroForm`, filtro per categoria, prezzo e media voti.
- Ordini: validazione di `OrdineForm`, creazione ordini con `OrdineDirector`/`OrdineBuilder`, carrello `SessionCarrello`, accettazione ordine da parte dell'admin, visualizzazione stato.
- Abbonamenti: validazione di `AbbonamentoForm`, sottoscrizione con carta valida o non valida.
- Area personale: validazione di `DataForm`, storico ordini e filtro per date.
- Utenti: persistenza di `Cliente` e `Admin`.

## Esecuzione

Requisiti: Java 21 e MySQL 8.0 attivo su `localhost:3306` con database `greenbottledb` (utente `root`/`root`).

```bash
./mvnw -B clean test
```

I report sono in `../target/surefire-reports`. In CI il workflow `.github/workflows/ci.yml` esegue gli stessi test su ogni push o pull request verso `master` e carica i report come artefatto (`if: always()`).

## Sicurezza

Nei test non sono presenti segreti o credenziali reali: le credenziali del database locale sono quelle di sviluppo e i dati usati (email, carte, password) sono valori fittizi.
