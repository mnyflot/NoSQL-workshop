# Oppgaver

Jobb i par. Løs hvert spørsmål i alle tre databasene før dere går videre til neste, så dere merker forskjellen. Stopp der tiden tar slutt; det er ingen skam å ikke rekke oppgave 4 i MongoDB.

| Tid | Hva |
| --- | --- |
| 5 min | Kom i gang: utforsk dataene |
| 20 min | Oppgave 1–4, i alle tre databasene |
| 10 min | Én fordypning, A, B eller C |
| 5 min | Gi poeng: hvilken database var enklest for hvert spørsmål? |

Oppsett og tilkoblinger står i [README.md](README.md). Skriver dere svarene i `src/main/kotlin/oppgaver/OppgaveN.kt`, kan dere sjekke dem med `./gradlew -q sjekk -Poppgave=N`.

## Kom i gang (5 min)

Se på de samme dataene i tre former:

- **Neo4j:** åpne [http://localhost:7474](http://localhost:7474), logg inn med `neo4j` / `workshop123`, og kjør
  ```cypher
  MATCH (n) RETURN n LIMIT 100
  ```
  Dra i nodene. Klikk på Kari Nordmann og se hvem hun henger sammen med.
- **MongoDB:** `docker compose exec mongo mongosh workshop`, og så
  ```js
  db.consultants.findOne({ name: "Kari Nordmann" })
  db.projects.findOne()
  ```
- **PostgreSQL:** `docker compose exec postgres psql -U workshop`, og så
  ```sql
  \dt
  SELECT * FROM consultant_skill LIMIT 5;
  ```
- **Kotlin:** les [Oppgave0.kt](src/main/kotlin/oppgaver/Oppgave0.kt), som er ferdig løst, og kjør `./gradlew -q sjekk -Poppgave=0`.

## Oppgave 1: Hvilke konsulenter kan Kotlin?

Svar med navnet på hver konsulent.

<details><summary>Hint</summary>

- **SQL:** to joins, via koblingstabellen `consultant_skill`.
- **Cypher:** et mønster fra konsulent til kompetanse: `(c:Consultant)-[:HAS_SKILL]->(s:Skill)`.
- **MongoDB:** `skills` er en liste inne i hvert dokument, men du kan filtrere på `"skills.name"` som om det var ett felt.

</details>

## Oppgave 2: Hvor mange prosjekter har hver kunde bestilt, flest først?

Svar med kundenavn og antall prosjekter, sortert med flest først.

**Bonus:** én kunde har ingen prosjekter ennå. Får dere den med, med 0?

<details><summary>Hint</summary>

- **SQL:** `GROUP BY` og `ORDER BY`. Bonusen krever en annen type join.
- **Cypher:** `count()` grupperer automatisk på alt annet i `RETURN`. Bonusen: `OPTIONAL MATCH`.
- **MongoDB:** kundenavnet er kopiert inn i hvert prosjekt, så `$group` på `projects` holder. Til bonusen: hvorfor finnes ikke Lyngen Helse i `projects` i det hele tatt? Start fra `customers` og bruk `$lookup`.

</details>

## Oppgave 3: Hvem har jobbet på samme prosjekt som Kari Nordmann?

Svar med navnet på hver kollega, hver person bare én gang. Kari selv skal ikke være med.

<details><summary>Hint</summary>

- **SQL:** `assignment` må brukes to ganger: én gang for Kari og én gang for kollegene.
- **Cypher:** mønsteret går fra Kari, inn til et prosjekt og ut igjen: `(kari)-[:WORKED_ON]->(:Project)<-[:WORKED_ON]-(kollega)`. Tenk etter: hvorfor kommer ikke Kari selv med?
- **MongoDB:** det er lov å gjøre to spørringer etter hverandre. Finn Karis prosjekt-ID-er først, og så alle andre som har en av dem (`$in`).

</details>

## Oppgave 4: Hvem kan introdusere Kari for noen som kan Rust?

En *introdusent* har jobbet med Kari. En *ekspert* har jobbet med introdusenten og kan Rust. Svar med (introdusent, ekspert).

Det finnes fire Rust-folk i datasettet, men bare noen av dem er innen rekkevidde.

<details><summary>Hint</summary>

- **SQL:** forleng løsningen fra oppgave 3 med ett hopp til, og så kompetansen. Tell joinene når dere er ferdige.
- **Cypher:** forleng mønsteret fra oppgave 3. Det får plass på to linjer.
- **MongoDB:** to `$lookup` mot `consultants` etter hverandre, med `$unwind` mellom. Eller flere vanlige spørringer i Kotlin.

</details>

**Tenk etter:** hva om spørsmålet var fem hopp unna i stedet for tre? Hva skjer med hver av de tre løsningene?

## Fordypning (10 min): velg én

### A. PostgreSQL: indekser

`timesheet` har rundt én million rader og bare primærnøkkel-indeksen. Bruk denne spørringen:

```sql
EXPLAIN ANALYZE
SELECT sum(hours)
FROM timesheet
WHERE consultant_id = 1
  AND work_date BETWEEN '2024-01-01' AND '2024-03-31';
```

1. Kjør den. Hvilken scan blir brukt, og hvor mange rader blir filtrert bort (*Rows Removed by Filter*)?
2. Lag en indeks på bare datoen: `CREATE INDEX ts_date ON timesheet (work_date);`. Kjør igjen. Hva endret seg, og hvorfor står det fortsatt *Rows Removed by Filter*?
3. Slett den (`DROP INDEX ts_date;`) og lag en sammensatt indeks: `(consultant_id, work_date)`. Kjør igjen.
4. Prøv en spørring med bare datofilteret, uten `consultant_id`. Blir den nye indeksen brukt? Hvorfor ikke?
5. Bytt filteret til `extract(year FROM work_date) = 2024`. Hva skjer med indeksbruken?
6. Gjør indeksen dekkende. Slett den forrige, og lag `CREATE INDEX ts_cover ON timesheet (consultant_id, work_date) INCLUDE (hours);`. Se etter *Index Only Scan* og *Heap Fetches*. Er *Heap Fetches* høyt, kjør `VACUUM timesheet;` og prøv igjen.

Noter kjøretiden for hvert steg.

### B. MongoDB: modellering

Dokumentmodellen kopierer data inn der den leses. Det gjør lesing enkelt, men hva med skriving?

1. Prosjektet «Mobilbank» skal hete «Mobilbank 2.0». Hvor mange dokumenter må oppdateres? Skriv oppdateringene. Tips: `updateMany` og `"projects.$.name"`.
2. Nordlys Bank skifter navn til Nordlys Bank ASA. Hvor mange steder står navnet?
3. Finn alle som kan Rust med `.explain("executionStats")`. Står det `COLLSCAN`? Lag en indeks på `"skills.name"` og se hva som endrer seg. Hva betyr *multikey*?
4. Diskuter: hva ville dere bygd inn, og hva ville dere referert til, hvis prosjektnavn endret seg hver uke?

### C. Neo4j: anbefalinger og stier

1. Hvor langt er det fra Kari Nordmann til Oskar Fossum? Bruk `shortestPath`, og se på stien i Neo4j Browser:
   ```cypher
   MATCH p = shortestPath(
     (:Consultant {name: 'Kari Nordmann'})-[:WORKED_ON*]-(:Consultant {name: 'Oskar Fossum'})
   )
   RETURN p
   ```
2. Granli kommune trenger et team som kan både Kotlin og Kafka. Finn kandidatene, og ranger dem etter summen av nivåene (`level` på `HAS_SKILL`). Bonus: vis om de har jobbet for Granli kommune før.
3. Hvem har jobbet med flest andre konsulenter? Hva sier det om hvem som bør inviteres til en kompetansedag?

## Gi poeng (5 min)

Marker på tavla hvilken database som føltes enklest for hvert spørsmål:

| | PostgreSQL | MongoDB | Neo4j |
| --- | --- | --- | --- |
| 1. Hvem kan Kotlin? | | | |
| 2. Prosjekter per kunde | | | |
| 3. Karis kolleger | | | |
| 4. Introdusere for Rust-folk | | | |

## Tips til Kotlin

- I `"""..."""` betyr `$navn` stringinterpolasjon i Kotlin. Skriver du MongoDB-spørringer med `$match` og lignende som tekst, bruk `$$"""..."""`. Da er en enkelt `$` bare et tegn. Se `src/fasit` for et eksempel.
- `Document.parse("""{ "name": "Kari Nordmann" }""")` gjør JSON om til et filter. Alternativt kan dere bruke builderne `Filters`, `Aggregates` og `Projections`.
- `db.getCollection<Document>("consultants").find(filter).toList()` gir en liste med `Document`. Bruk `getString`, `getInteger` og `getList(felt, Document::class.java)` for å lese felt.
