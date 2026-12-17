# Report sulla containerizzazione – GreenBottle

Questo documento descrive la configurazione Docker, Docker Compose e il workflow di rilascio dell'immagine adottati per **GreenBottle**, applicazione Spring Boot per la vendita e il riciclo di bottiglie in vetro.

---

## 1. Panoramica

L'architettura containerizzata separa l'applicazione web dal database relazionale mediante due servizi orchestrati in `../docker-compose.yml` su una rete privata dedicata:

- **`app` (`greenbottle`)**: applicazione Spring Boot eseguita con Java 21 (Eclipse Temurin JRE) sulla porta `8080`, impacchettata tramite un `../Dockerfile` multi-stage.
- **`mysql` (`mysql:8.0`)**: istanza MySQL 8.0 con persistenza su volume nominato (`mysql_data`) e inizializzazione automatica dello schema.

---

## 2. Configurazione dei file

### 2.1 `../Dockerfile` (Multi-Stage)

Il `../Dockerfile` usa due stage per ridurre la dimensione e la superficie di attacco dell'immagine finale:

1. **Stage di build (`build`):** parte da `maven:3.9.9-eclipse-temurin-21`. Copia prima il `../pom.xml` e scarica le dipendenze (`mvn dependency:go-offline`) per sfruttare la cache dei layer. Poi copia i sorgenti (`src/`) e compila (`mvn clean package -DskipTests`). I test sono esclusi perché già eseguiti dalla CI.
2. **Stage di runtime:** parte da `eclipse-temurin:21-jre-alpine` (solo JRE, ~80MB). Crea l'utente non-root `appuser`, copia solo il JAR dallo stage di build (`COPY --from=build`), espone la porta `8080` ed avvia con `ENTRYPOINT ["java", "-jar", "app.jar"]`.

### 2.2 `../docker-compose.yml`

Il file coordina lo stack multi-container:

1. **Servizio `mysql`:** avvia MySQL 8.0 con `restart: on-failure`. Le credenziali provengono dal file locale `.env` (gitignored). Il volume `mysql_data` è montato su `/var/lib/mysql`. Lo script `../configurationFiles/databaseInit.sql` è montato in `/docker-entrypoint-initdb.d/` per l'inizializzazione automatica al primo avvio.
2. **Healthcheck:** `mysql` definisce un `healthcheck` tramite `mysqladmin ping` (ogni 10s, 5 retry). `app` usa `depends_on` con `condition: service_healthy`, attendendo che MySQL sia operativo prima di avviare Spring Boot.
3. **Servizio `app`:** builda l'immagine dal `../Dockerfile` locale, espone `8080:8080`, imposta `restart: on-failure` e sovrascrive a runtime le proprietà JDBC (`SPRING_DATASOURCE_URL` puntato all'hostname interno `mysql`).
4. **Persistenza:** il volume nominato `mysql_data` preserva i dati anche dopo `docker compose down` / `up`.

### 2.3 `../.dockerignore`

Esclude dalla build context: `target/`, `.git/`, file IDE (`../.idea`, `.vscode/`), file OS (`.DS_Store`, `Thumbs.db`), documentazione e `.env`. Riduce il contesto di build e impedisce che file sensibili entrino nell'immagine.

### 2.4 `.env` e `../.env.example`

- `.env` (gitignored): contiene `MYSQL_ROOT_PASSWORD` per lo sviluppo locale.
- `../.env.example` (committato): template con `MYSQL_ROOT_PASSWORD=change_me`.

---

## 3. Anti-pattern evitati e affidabilità

1. **Versioni esplicite (no `:latest`).** Tutte le immagini (`maven:3.9.9-eclipse-temurin-21`, `eclipse-temurin:21-jre-alpine`, `mysql:8.0`) fissano tag precisi per garantire determinismo e riproducibilità.
2. **Esecuzione senza privilegi di `root`.** Il container applicativo crea l'utente dedicato `appuser` e imposta `USER appuser`, rispettando il principio del minimo privilegio.
3. **Nessun segreto hardcodato.** Password e credenziali sono iniettate a runtime via variabili d'ambiente dal file `.env` escluso tramite `../.gitignore`.
4. **Immagine minimale e forma `exec`.** L'assenza di Maven e JDK nel runtime riduce dimensione e superficie di attacco; `ENTRYPOINT ["java", "-jar", "app.jar"]` mantiene la JVM come `PID 1` per gestire correttamente i segnali di arresto.
5. **Tolleranza ai guasti e persistenza.** `healthcheck` + `depends_on: condition: service_healthy` evitano avvii prematuri; `restart: on-failure` garantisce il ripristino automatico; il volume `mysql_data` conserva i dati.

---

## 4. Pipeline di build e rilascio (`../.github/workflows/docker-build.yml`)

Il workflow automatizza la creazione e pubblicazione dell'immagine Docker su DockerHub su runner `ubuntu-latest`:

1. **Trigger:** si attiva su push al branch `master` e supporta l'avvio manuale (`workflow_dispatch`).
2. **Checkout:** scarica il repository (`actions/checkout@v5`).
3. **Buildx e autenticazione:** configura Docker Buildx (`docker/setup-buildx-action@v3`) ed effettua il login su DockerHub tramite `docker/login-action@v3` leggendo i GitHub Secrets `DOCKER_USERNAME` e `DOCKER_PASSWORD`.
4. **Metadati e tag:** `docker/metadata-action@v5` genera i tag `latest` e SHA per il repository `${{ secrets.DOCKER_USERNAME }}/greenbottle`.
5. **Build multi-stage e push:** `docker/build-push-action@v6` costruisce l'immagine con il Dockerfile multi-stage, la pubblica su DockerHub (`push: true`) e sfrutta la cache di GitHub Actions (`cache-from: type=gha`, `cache-to: type=gha,mode=max`).

