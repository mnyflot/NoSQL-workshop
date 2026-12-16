# Fasit

Ikke kikk før dere har prøvd selv! Kotlin-versjonene av løsningene ligger i [src/fasit/kotlin/fasit/Fasit.kt](src/fasit/kotlin/fasit/Fasit.kt). Her er de samme løsningene slik de skrives i psql, mongosh og Neo4j Browser, med forklaringer.

## Oppgave 1: Hvilke konsulenter kan Kotlin?

**Svar (8):** Fredrik Bakken, Henrik Olsen, Jonas Pedersen, Kari Nordmann, Magnus Andersen, Ola Hansen, Thea Moen, Tobias Bø.

```sql
SELECT c.name
FROM consultant c
JOIN consultant_skill cs ON cs.consultant_id = c.id
JOIN skill s ON s.id = cs.skill_id
WHERE s.name = 'Kotlin';
```

```cypher
MATCH (c:Consultant)-[:HAS_SKILL]->(:Skill {name: 'Kotlin'})
RETURN c.name
```

```js
db.consultants.find({ "skills.name": "Kotlin" }, { _id: 0, name: 1 })
```

**Poenget:** enkelt overalt. I MongoDB trengs ingen join, fordi kompetansen ligger inne i konsulenten.

## Oppgave 2: Prosjekter per kunde, flest først

**Svar:** Nordlys Bank 5, Granli kommune 4, Havørn Forsikring 3, Fjellstrøm Energi 2, Bølgen Logistikk 1, og som bonus Lyngen Helse 0.

```sql
SELECT cu.name, count(p.id) AS projects
FROM customer cu
LEFT JOIN project p ON p.customer_id = cu.id
GROUP BY cu.name
ORDER BY projects DESC, cu.name;
```

Med `JOIN` i stedet for `LEFT JOIN` forsvinner Lyngen Helse. Legg merke til `count(p.id)` og ikke `count(*)`: med `count(*)` ville Lyngen Helse fått 1.

```cypher
MATCH (cu:Customer)
OPTIONAL MATCH (cu)-[:ORDERED]->(p:Project)
RETURN cu.name AS customer, count(p) AS projects
ORDER BY projects DESC, customer
```

Uten `OPTIONAL MATCH` forsvinner Lyngen Helse, akkurat som med `JOIN` i SQL.

```js
// Enkel variant: grupper prosjektene på det innebygde kundenavnet
db.projects.aggregate([
  { $group: { _id: "$customer.name", projects: { $sum: 1 } } },
  { $sort: { projects: -1 } }
])

// Bonus: start fra kundene, for Lyngen Helse finnes ikke i projects
db.customers.aggregate([
  { $lookup: { from: "projects", localField: "_id", foreignField: "customer._id", as: "projects" } },
  { $project: { _id: 0, customer: "$name", projects: { $size: "$projects" } } },
  { $sort: { projects: -1, customer: 1 } }
])
```

**Poenget:** aggregering er SQL sin hjemmebane. I dokumentmodellen finnes ikke en kunde uten prosjekter i `projects` i det hele tatt. Data som bare finnes i kraft av en relasjon, forsvinner når relasjonen mangler.

## Oppgave 3: Karis kolleger

**Svar (5):** Henrik Olsen, Ingrid Berg, Lars Johansen, Ola Hansen, Sofie Larsen.

```sql
SELECT DISTINCT colleague.name
FROM consultant kari
JOIN assignment a1 ON a1.consultant_id = kari.id
JOIN assignment a2 ON a2.project_id = a1.project_id AND a2.consultant_id <> kari.id
JOIN consultant colleague ON colleague.id = a2.consultant_id
WHERE kari.name = 'Kari Nordmann';
```

Uten `a2.consultant_id <> kari.id` kommer Kari selv med, én gang per prosjekt hun har vært på.

```cypher
MATCH (kari:Consultant {name: 'Kari Nordmann'})-[:WORKED_ON]->(:Project)<-[:WORKED_ON]-(colleague:Consultant)
RETURN DISTINCT colleague.name
```

Hvorfor kommer ikke Kari med selv? I Neo4j kan samme relasjon bare brukes én gang i et mønster. For at Kari skulle bli sin egen kollega, måtte den samme `WORKED_ON`-relasjonen brukes to ganger.

```js
const kari = db.consultants.findOne({ name: "Kari Nordmann" });
db.consultants.find(
  { "projects.projectId": { $in: kari.projects.map((p) => p.projectId) }, _id: { $ne: kari._id } },
  { _id: 0, name: 1 }
)
```

**Poenget:** ett hopp er greit overalt, men MongoDB-løsningen er to spørringer som applikasjonen limer sammen.

## Oppgave 4: Introdusere Kari for Rust-folk

**Svar (4 par):**

| Introdusent | Ekspert | Via |
| --- | --- | --- |
| Ingrid Berg | Live Brekke | Innbyggerportal |
| Ola Hansen | Sindre Vik | Skadeoppgjør |
| Sofie Larsen | Even Ruud | Strømportal |
| Sofie Larsen | Sindre Vik | Strømportal |

Oskar Fossum kan også Rust, men er tre kolleger unna (Kari → Ingrid → Live → Oskar), så han skal ikke være med. Spør man bare «hvem kan Rust», får man med ham, og det er en vanlig feil.

```cypher
MATCH (kari:Consultant {name: 'Kari Nordmann'})-[:WORKED_ON]->(:Project)<-[:WORKED_ON]-(intro:Consultant)
      -[:WORKED_ON]->(:Project)<-[:WORKED_ON]-(expert:Consultant)-[:HAS_SKILL]->(:Skill {name: 'Rust'})
WHERE expert <> kari
RETURN intro.name AS introducer, collect(DISTINCT expert.name) AS experts
```

```sql
SELECT intro.name AS introducer, array_agg(DISTINCT expert.name) AS experts
FROM consultant kari
JOIN assignment a1 ON a1.consultant_id = kari.id
JOIN assignment a2 ON a2.project_id = a1.project_id AND a2.consultant_id <> kari.id
JOIN consultant intro ON intro.id = a2.consultant_id
JOIN assignment a3 ON a3.consultant_id = intro.id
JOIN assignment a4 ON a4.project_id = a3.project_id AND a4.consultant_id NOT IN (kari.id, intro.id)
JOIN consultant expert ON expert.id = a4.consultant_id
JOIN consultant_skill cs ON cs.consultant_id = expert.id
JOIN skill s ON s.id = cs.skill_id AND s.name = 'Rust'
WHERE kari.name = 'Kari Nordmann'
GROUP BY intro.name;
```

```js
db.consultants.aggregate([
  { $match: { name: "Kari Nordmann" } },
  { $unwind: "$projects" },
  { $lookup: { from: "consultants", localField: "projects.projectId", foreignField: "projects.projectId", as: "intro" } },
  { $unwind: "$intro" },
  { $match: { $expr: { $ne: ["$intro._id", "$_id"] } } },
  { $unwind: "$intro.projects" },
  { $lookup: { from: "consultants", localField: "intro.projects.projectId", foreignField: "projects.projectId", as: "expert" } },
  { $unwind: "$expert" },
  { $match: { "expert.skills.name": "Rust", $expr: { $and: [{ $ne: ["$expert._id", "$_id"] }, { $ne: ["$expert._id", "$intro._id"] }] } } },
  { $group: { _id: { introducer: "$intro.name", expert: "$expert.name" } } },
  { $project: { _id: 0, introducer: "$_id.introducer", expert: "$_id.expert" } }
])
```

**Poenget:** Cypher-mønsteret leses nesten som spørsmålet. SQL trenger åtte joins over ni tabeller, og MongoDB trenger elleve steg. Med fem hopp vokser SQL og MongoDB videre, mens Cypher kan skrive `-[:WORKED_ON*..10]-` eller bruke `shortestPath`.

## Fordypning A: PostgreSQL-indekser

Det dere bør se, omtrent (tidene varierer med maskinen):

| Steg | Plan | Tid |
| --- | --- | --- |
| 1. Ingen indeks | Parallel Seq Scan, ~1 million rader lest | titalls ms |
| 2. `(work_date)` | Bitmap Index Scan på dato, men ~60 000 rader filtreres bort etterpå fordi `consultant_id` ikke er i indeksen | noe raskere |
| 3. `(consultant_id, work_date)` | Indeksen treffer begge betingelsene, ingen rader filtreres bort | noen få ms |
| 4. Bare dato | Seq Scan igjen: indeksen er sortert på `consultant_id` først (venstreprefiks-regelen) | titalls ms |
| 5. `extract(year …)` | Indeksen brukes bare for `consultant_id`. Datoen står under *Filter*, fordi en funksjon på kolonnen skjuler den for indeksen. Skriv heller `work_date >= '2024-01-01' AND work_date < '2025-01-01'` | |
| 6. `INCLUDE (hours)` | Index Only Scan: alt som trengs ligger i indeksen, tabellen leses ikke | under 1 ms |

*Heap Fetches* viser hvor mange rader som likevel måtte sjekkes i tabellen. Visibility map-en, som `VACUUM` oppdaterer, avgjør om det trengs.

## Fordypning B: MongoDB-modellering

```js
// 1. Ett prosjekt + tre konsulenter som har navnet kopiert inn
db.projects.updateOne({ _id: 2 }, { $set: { name: "Mobilbank 2.0" } })
db.consultants.updateMany({ "projects.projectId": 2 }, { $set: { "projects.$.name": "Mobilbank 2.0" } })

// 2. Kunden + fem prosjekter
db.customers.updateOne({ _id: 1 }, { $set: { name: "Nordlys Bank ASA" } })
db.projects.updateMany({ "customer._id": 1 }, { $set: { "customer.name": "Nordlys Bank ASA" } })

// 3. COLLSCAN før, IXSCAN (multikey) etter
db.consultants.find({ "skills.name": "Rust" }).explain("executionStats")
db.consultants.createIndex({ "skills.name": 1 })
```

En *multikey*-indeks har én oppføring per element i lista, så et dokument med fire kompetanser får fire oppføringer.

Diskusjon: kopiering lønner seg når dataene leses mye oftere enn de endres. Endres de ofte, bør man heller referere og slå opp (`$lookup`), eller akseptere at kopiene kan være utdaterte en stund.

## Fordypning C: Neo4j

**1. Korteste vei:** seks relasjoner: Kari → Ny nettbank → Ingrid Berg → Innbyggerportal → Live Brekke → Ruteoptimering → Oskar Fossum.

**2. Team for Granli kommune:**

```cypher
MATCH (c:Consultant)-[k:HAS_SKILL]->(s:Skill)
WHERE s.name IN ['Kotlin', 'Kafka']
WITH c, count(s) AS treff, sum(k.level) AS niva
WHERE treff = 2
OPTIONAL MATCH (c)-[:WORKED_ON]->(:Project)<-[:ORDERED]-(kunde:Customer {name: 'Granli kommune'})
RETURN c.name, niva, count(kunde) > 0 AS kjennerKunden
ORDER BY kjennerKunden DESC, niva DESC
```

Svar: Jonas Pedersen (8), Fredrik Bakken (8), Kari Nordmann (7). Ingen av dem har jobbet for Granli kommune.

**3. Flest kolleger:**

```cypher
MATCH (c:Consultant)-[:WORKED_ON]->(:Project)<-[:WORKED_ON]-(other:Consultant)
RETURN c.name, count(DISTINCT other) AS kolleger
ORDER BY kolleger DESC
LIMIT 5
```

Flere står likt med seks kolleger hver. Det er dem som har vært på to prosjekter med fire personer.
