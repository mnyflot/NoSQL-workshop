# NoSQL-workshop: samme data, tre databaser

Workshop til faggruppemøtet om databaser. Dere får de samme dataene om konsulenter, kompetanse, prosjekter og kunder i tre databaser:

| Database | Type | Spørrespråk |
| --- | --- | --- |
| PostgreSQL 17 | Relasjonell | SQL |
| MongoDB 8 | Dokument | MQL / aggregation pipeline |
| Neo4j 5 | Graf | Cypher |

Så svarer dere på de samme fire spørsmålene i alle tre. Spørsmålene blir gradvis vanskeligere på en måte som flytter fordelen fra SQL over til grafen. Oppgavene står i [OPPGAVER.md](OPPGAVER.md).

## Før workshopen

Gjør dette før møtet, så slipper vi å laste ned flere gigabyte over samme wifi.

1. **Installer Docker.** Docker Desktop, OrbStack, Colima eller Rancher Desktop fungerer alle.
2. **Klon repoet og last ned images:**
   ```sh
   docker compose pull
   ```
3. **Start databasene og sjekk at de kom opp:**
   ```sh
   docker compose up -d
   docker compose ps -a
   ```
   `postgres`, `mongo` og `neo4j` skal stå som *healthy*, og `neo4j-seed` som *Exited (0)*. Første oppstart tar et par minutter, fordi PostgreSQL lager én million timeføringer.
4. **Valgfritt, men anbefalt: Kotlin-sjekken.** Med JDK 17–25 kan dere skrive svarene i Kotlin-filer og få dem sjekket automatisk:
   ```sh
   ./gradlew -q sjekkOppsett
   ```
   Den skal ende med *Oppsettet virker*. Første kjøring laster ned Gradle og avhengigheter.

Er du ferdig før møtet? Kjør `docker compose down -v` for å rydde opp, og `docker compose up -d` på selve dagen.

## Koble til databasene

| | PostgreSQL | MongoDB | Neo4j |
| --- | --- | --- | --- |
| I terminalen | `docker compose exec postgres psql -U workshop` | `docker compose exec mongo mongosh workshop` | `docker compose exec neo4j cypher-shell -u neo4j -p workshop123` |
| I nettleseren | – | – | [http://localhost:7474](http://localhost:7474) (Neo4j Browser) |
| Adresse | `localhost:5433`, database `workshop` | `mongodb://localhost:27018/workshop` | `bolt://localhost:7687` |
| Bruker / passord | `workshop` / `workshop` | ingen | `neo4j` / `workshop123` |

Neo4j Browser er det beste stedet å skrive Cypher, fordi den tegner resultatet som en graf. For SQL og MongoDB fungerer terminalen fint, eller databaseverktøyet i IntelliJ Ultimate, DBeaver eller MongoDB Compass.

Portene er bevisst ikke standardportene (5432 og 27017), så de ikke kolliderer med databaser du allerede kjører lokalt.

## Datamodellen

Det er de samme dataene i alle tre, men formen er forskjellig. 30 konsulenter, 20 kompetanser, 15 prosjekter og 6 kunder.

**PostgreSQL** har seks tabeller, normalisert:

```
customer (id, name, industry)
project (id, name, customer_id → customer, start_year)
consultant (id, name, title)
skill (id, name, category)
consultant_skill (consultant_id → consultant, skill_id → skill, level 1–5)
assignment (consultant_id → consultant, project_id → project, role)
timesheet (id, consultant_id, project_id, work_date, hours)  -- ~1 million rader, til indeksoppgaven
```

**MongoDB** har fire samlinger, der kompetanse og prosjekter er bygd inn i hver konsulent:

```js
// db.consultants
{
  _id: 1,
  name: "Kari Nordmann",
  title: "Senior utvikler",
  skills:   [{ name: "Kotlin", category: "Språk", level: 5 }, ...],
  projects: [{ projectId: 1, name: "Ny nettbank", role: "Utvikler" }, ...]
}
// db.projects
{ _id: 1, name: "Ny nettbank", startYear: 2023, customer: { _id: 1, name: "Nordlys Bank" } }
// db.customers  { _id, name, industry }
// db.skills     { _id, name, category }
```

**Neo4j** har fire typer noder og tre typer relasjoner:

```
(:Consultant {id, name, title})-[:HAS_SKILL {level}]->(:Skill {id, name, category})
(:Consultant)-[:WORKED_ON {role}]->(:Project {id, name, startYear})
(:Customer {id, name, industry})-[:ORDERED]->(:Project)
```

Kjør `CALL db.schema.visualization()` i Neo4j Browser for å se modellen tegnet opp.

## Kotlin-sjekken

Hver oppgave har en fil i `src/main/kotlin/oppgaver/` med tre svar som skal fylles inn: en SQL-streng, en Cypher-streng og en Kotlin-funksjon mot MongoDB. [Oppgave0.kt](src/main/kotlin/oppgaver/Oppgave0.kt) er ferdig løst og viser hvordan det ser ut.

```sh
./gradlew -q sjekk               # sjekk alle oppgavene
./gradlew -q sjekk -Poppgave=3   # sjekk bare oppgave 3
```

Sjekkeren kjører svarene mot databasene og forteller hva som mangler eller er for mye, for eksempel `mangler Sofie Larsen → Even Ruud` eller `riktige svar, men noen kommer flere ganger. Mangler det en DISTINCT?`.

Det er helt greit å droppe Kotlin og bare skrive spørringene rett i terminalen eller i Neo4j Browser.

## Innhold

```
docker-compose.yml        de tre databasene + en tjeneste som seeder Neo4j
data/*.csv                datasettet, den ene sannhetskilden
seed/                     seed-filer, generert fra data/ (unntatt 02-timesheet.sql)
src/main/kotlin/oppgaver  her skriver dere svarene
src/main/kotlin/workshop  sjekkeren, tilkoblinger og seed-generatoren
src/fasit/kotlin          fasit (ikke kikk!)
OPPGAVER.md               oppgavene
FASIT.md                  løsninger og forklaringer
```

## For fasilitator

- **Sjekk at alt virker:** `docker compose up -d` og så `./gradlew -q sjekkOppsett`. Den kjører fasiten mot alle tre databasene og skal gi 15 av 15.
- **Endre dataene:** rediger CSV-filene i `data/` og kjør `./gradlew genererSeed`. Det skriver nye seed-filer for alle tre databasene, og sjekkeren regner ut de riktige svarene fra de samme filene. Verdier kan ikke inneholde komma. Etterpå: `docker compose down -v && docker compose up -d`.
- **Fasiten** ligger i `FASIT.md` og `src/fasit/`. Vil du ikke at deltakerne skal ha den, kan du flytte den til en egen branch før du deler repoet.

## Feilsøking

- **«port is already allocated»:** noe annet bruker porten. Velg en annen, for eksempel `PG_PORT=5434 docker compose up -d`. Kotlin-sjekken leser de samme miljøvariablene (`PG_PORT`, `MONGO_PORT`, `NEO4J_BOLT_PORT`). `NEO4J_HTTP_PORT` styrer Neo4j Browser.
- **`neo4j-seed` står ikke som Exited (0):** se `docker compose logs neo4j-seed`. Kjør `docker compose up -d neo4j-seed` for å prøve igjen.
- **Tomme databaser, eller rare data etter at du har eksperimentert:** `docker compose down -v && docker compose up -d` gir helt friske data.
- **Neo4j er treg eller går tom for minne:** den er satt til 1 GB heap i `docker-compose.yml`. Gi Docker minst 4 GB minne totalt.
