# Radar Clássicos — Classic Car Scam Radar

A web app that gives a **scam risk score** to online listings for two classic Brazilian cars, the
**Chevrolet Opala and Chevette**, priced up to R$ 30,000.
You paste the listing link (Facebook Marketplace, OLX...), fill in year, price, city and the warning signs you noticed,
and the app tells you whether the car is worth a visit or whether you should skip to the next listing.

**Back end:** Java 21 + Spring Boot 4 (REST API, JPA, H2)
**Front end:** Angular 22 (signals, reactive forms, routing, HttpClient)

![Radar Clássicos dashboard](docs/painel.png)

## Why this project

Buying a classic car on a marketplace comes with a lot of scams: a price that is too good to be true,
a seller who asks for a deposit over Pix (Brazil's instant payment system), a seller who won't let you see the car.
The app turns those signs into a score from 0 to 100:

| Score | Colour | What to do |
|---|---|---|
| 0 to 29 | green | Go for it |
| 30 to 59 | yellow | Be careful |
| 60 to 100 | red | Skip to the next one |

The reference price for each model is the **median** of the listings you saved (one scam with an absurd price
does not pull the median the way it would pull the average). The full rules are on the app's "Como funciona"
(How it works) page and in [`AnalisadorDeRisco.java`](backend/src/main/java/com/radarclassicos/risco/AnalisadorDeRisco.java).

The user interface and the code identifiers are in Brazilian Portuguese, because the app is built for the Brazilian market.

## Architecture

```
Angular (localhost:4200)  --/api-->  Spring Boot (localhost:8080)  -->  H2 (file in backend/data)
   components + signals                Controller -> Service -> Repository
```

```
backend/
  src/main/java/com/radarclassicos/
    anuncio/        Entity, repository, service, controller and DTOs ("anuncio" = listing)
    risco/          Risk score rules ("risco" = risk), plain Java with no Spring
    config/         Beans, global error handling and sample data
  src/test/         Unit tests (JUnit) and integration tests (MockMvc)
frontend/
  src/app/
    anuncios/       HTTP service, dashboard, form, listing card and risk meter
    como-funciona/  Page that explains the rules
```

## API

| Method | Route | What it does |
|---|---|---|
| GET | `/api/anuncios` | Lists all listings with their risk score |
| GET | `/api/anuncios/{id}` | Gets one listing |
| POST | `/api/anuncios` | Saves a listing (validates every field, returns 400 with one message per field) |
| PUT | `/api/anuncios/{id}` | Updates a listing |
| DELETE | `/api/anuncios/{id}` | Deletes a listing |
| POST | `/api/anuncios/simular` | Calculates the score without saving (used by the live preview in the form) |

## How to run

Requirements: **JDK 21**, **Node.js 26 LTS** and an IDE (IntelliJ IDEA for Java, VS Code for Angular).

**1. Back end**

Open the `backend` folder in IntelliJ, wait for Maven to download the dependencies and run the
`RadarClassicosApplication` class. Or, with Maven installed:

```bash
cd backend
mvn spring-boot:run
```

Check http://localhost:8080/api/anuncios. On the first run, 8 sample listings are created (the links are fictional).

**2. Front end** (in another terminal)

```bash
cd frontend
npm install
npm start
```

Open http://localhost:4200. The `proxy.conf.json` file forwards `/api` calls to port 8080, so no CORS setup is needed.

## Tests

```bash
cd backend && mvn test          # JUnit + MockMvc
cd frontend && npx ng test      # Vitest
```

GitHub Actions runs both on every push (`.github/workflows/ci.yml`).

## What this project shows

**Java / Spring Boot**
- Controller → Service → Repository layers and constructor dependency injection
- JPA entity and Spring Data (`findByModelo` becomes SQL from the method name)
- DTOs as Java `record`s with Bean Validation (`@NotBlank`, `@Pattern`, `@Min`...)
- Global error handling with `@RestControllerAdvice`
- Business rules kept in plain Java and tested without starting Spring

**Angular**
- Standalone components, `input()` / `output()` between parent and child
- **Signals and `computed()`**: change a filter and the list and the summary update on their own
- All four kinds of data binding: `{{ }}`, `[property]`, `(event)` and `[(ngModel)]`
- Reactive form with validation; errors from the back end show under the right field
- RxJS in the live risk preview: `debounceTime` + `switchMap`
- Lazy-loaded routes and a proxy to the API

## Limitations

The app does not read the listing itself: Facebook requires a login and the marketplaces' terms do not allow scraping.
That is why the data is typed in by hand and the link is kept as a reference. The score is a warning, not a guarantee.
