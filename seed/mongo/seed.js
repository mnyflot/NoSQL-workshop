// GENERERT FIL – ikke rediger. Endre data/*.csv og kjør ./gradlew genererSeed.
//
// Kjøres av mongosh første gang containeren starter (docker-entrypoint-initdb.d).
// Modellen er bevisst dokumentorientert: kompetanse og prosjekter er bygd inn i hver konsulent,
// og kundenavnet er kopiert inn i hvert prosjekt. Det gjør noen spørringer enkle og andre vanskelige.

db = db.getSiblingDB("workshop");
["customers", "projects", "consultants", "skills"].forEach((c) => db.getCollection(c).drop());

db.customers.insertMany([
  { _id: 1, name: "Nordlys Bank", industry: "Bank og finans" },
  { _id: 2, name: "Fjellstrøm Energi", industry: "Energi" },
  { _id: 3, name: "Havørn Forsikring", industry: "Forsikring" },
  { _id: 4, name: "Bølgen Logistikk", industry: "Transport og logistikk" },
  { _id: 5, name: "Granli kommune", industry: "Offentlig sektor" },
  { _id: 6, name: "Lyngen Helse", industry: "Helse" }
]);

db.skills.insertMany([
  { _id: 1, name: "Kotlin", category: "Språk" },
  { _id: 2, name: "Java", category: "Språk" },
  { _id: 3, name: "TypeScript", category: "Språk" },
  { _id: 4, name: "Python", category: "Språk" },
  { _id: 5, name: "Go", category: "Språk" },
  { _id: 6, name: "Rust", category: "Språk" },
  { _id: 7, name: "C#", category: "Språk" },
  { _id: 8, name: "Spring Boot", category: "Rammeverk" },
  { _id: 9, name: "React", category: "Rammeverk" },
  { _id: 10, name: "PostgreSQL", category: "Database" },
  { _id: 11, name: "MongoDB", category: "Database" },
  { _id: 12, name: "Neo4j", category: "Database" },
  { _id: 13, name: "Elasticsearch", category: "Database" },
  { _id: 14, name: "Kafka", category: "Plattform" },
  { _id: 15, name: "Kubernetes", category: "Plattform" },
  { _id: 16, name: "Terraform", category: "Plattform" },
  { _id: 17, name: "AWS", category: "Sky" },
  { _id: 18, name: "Azure", category: "Sky" },
  { _id: 19, name: "GCP", category: "Sky" },
  { _id: 20, name: "Figma", category: "Design" }
]);

db.projects.insertMany([
  { _id: 1, name: "Ny nettbank", startYear: 2023, customer: { _id: 1, name: "Nordlys Bank" } },
  { _id: 2, name: "Mobilbank", startYear: 2024, customer: { _id: 1, name: "Nordlys Bank" } },
  { _id: 3, name: "Svindeldeteksjon", startYear: 2025, customer: { _id: 1, name: "Nordlys Bank" } },
  { _id: 4, name: "Kundeplattform", startYear: 2022, customer: { _id: 1, name: "Nordlys Bank" } },
  { _id: 5, name: "Lånesøknad", startYear: 2025, customer: { _id: 1, name: "Nordlys Bank" } },
  { _id: 6, name: "Digital byggesak", startYear: 2023, customer: { _id: 5, name: "Granli kommune" } },
  { _id: 7, name: "Innbyggerportal", startYear: 2024, customer: { _id: 5, name: "Granli kommune" } },
  { _id: 8, name: "Skoleskyss", startYear: 2025, customer: { _id: 5, name: "Granli kommune" } },
  { _id: 9, name: "Datadeling", startYear: 2026, customer: { _id: 5, name: "Granli kommune" } },
  { _id: 10, name: "Skadeoppgjør", startYear: 2023, customer: { _id: 3, name: "Havørn Forsikring" } },
  { _id: 11, name: "Prismotor", startYear: 2024, customer: { _id: 3, name: "Havørn Forsikring" } },
  { _id: 12, name: "Kundeservice-chat", startYear: 2025, customer: { _id: 3, name: "Havørn Forsikring" } },
  { _id: 13, name: "Strømportal", startYear: 2024, customer: { _id: 2, name: "Fjellstrøm Energi" } },
  { _id: 14, name: "Nettanalyse", startYear: 2025, customer: { _id: 2, name: "Fjellstrøm Energi" } },
  { _id: 15, name: "Ruteoptimering", startYear: 2024, customer: { _id: 4, name: "Bølgen Logistikk" } }
]);

db.consultants.insertMany([
  { _id: 1, name: "Kari Nordmann", title: "Senior utvikler", skills: [{ name: "Kotlin", category: "Språk", level: 5 }, { name: "Spring Boot", category: "Rammeverk", level: 4 }, { name: "PostgreSQL", category: "Database", level: 3 }, { name: "Kafka", category: "Plattform", level: 2 }], projects: [{ projectId: 1, name: "Ny nettbank", role: "Utvikler" }, { projectId: 5, name: "Lånesøknad", role: "Tech lead" }] },
  { _id: 2, name: "Ola Hansen", title: "Utvikler", skills: [{ name: "Kotlin", category: "Språk", level: 4 }, { name: "Java", category: "Språk", level: 4 }, { name: "PostgreSQL", category: "Database", level: 3 }, { name: "AWS", category: "Sky", level: 2 }], projects: [{ projectId: 1, name: "Ny nettbank", role: "Utvikler" }, { projectId: 10, name: "Skadeoppgjør", role: "Utvikler" }] },
  { _id: 3, name: "Ingrid Berg", title: "Designer", skills: [{ name: "TypeScript", category: "Språk", level: 5 }, { name: "React", category: "Rammeverk", level: 5 }, { name: "Figma", category: "Design", level: 3 }], projects: [{ projectId: 1, name: "Ny nettbank", role: "Designer" }, { projectId: 7, name: "Innbyggerportal", role: "Designer" }] },
  { _id: 4, name: "Lars Johansen", title: "Tech lead", skills: [{ name: "Java", category: "Språk", level: 5 }, { name: "Spring Boot", category: "Rammeverk", level: 5 }, { name: "Kubernetes", category: "Plattform", level: 3 }], projects: [{ projectId: 1, name: "Ny nettbank", role: "Tech lead" }] },
  { _id: 5, name: "Sofie Larsen", title: "Dataingeniør", skills: [{ name: "Python", category: "Språk", level: 4 }, { name: "PostgreSQL", category: "Database", level: 4 }, { name: "Elasticsearch", category: "Database", level: 3 }], projects: [{ projectId: 5, name: "Lånesøknad", role: "Dataingeniør" }, { projectId: 13, name: "Strømportal", role: "Dataingeniør" }] },
  { _id: 6, name: "Henrik Olsen", title: "Utvikler", skills: [{ name: "Kotlin", category: "Språk", level: 3 }, { name: "TypeScript", category: "Språk", level: 3 }, { name: "React", category: "Rammeverk", level: 3 }, { name: "AWS", category: "Sky", level: 3 }], projects: [{ projectId: 5, name: "Lånesøknad", role: "Utvikler" }, { projectId: 2, name: "Mobilbank", role: "Utvikler" }] },
  { _id: 7, name: "Emma Nilsen", title: "Utvikler", skills: [{ name: "TypeScript", category: "Språk", level: 4 }, { name: "React", category: "Rammeverk", level: 4 }, { name: "Go", category: "Språk", level: 2 }], projects: [{ projectId: 2, name: "Mobilbank", role: "Utvikler" }, { projectId: 3, name: "Svindeldeteksjon", role: "Utvikler" }] },
  { _id: 8, name: "Jonas Pedersen", title: "Senior utvikler", skills: [{ name: "Kotlin", category: "Språk", level: 4 }, { name: "Java", category: "Språk", level: 3 }, { name: "Kafka", category: "Plattform", level: 4 }], projects: [{ projectId: 2, name: "Mobilbank", role: "Tech lead" }, { projectId: 4, name: "Kundeplattform", role: "Utvikler" }] },
  { _id: 9, name: "Nora Kristiansen", title: "Dataingeniør", skills: [{ name: "Python", category: "Språk", level: 5 }, { name: "Neo4j", category: "Database", level: 5 }, { name: "Elasticsearch", category: "Database", level: 3 }], projects: [{ projectId: 3, name: "Svindeldeteksjon", role: "Tech lead" }] },
  { _id: 10, name: "Magnus Andersen", title: "Utvikler", skills: [{ name: "Python", category: "Språk", level: 3 }, { name: "Kotlin", category: "Språk", level: 2 }, { name: "MongoDB", category: "Database", level: 4 }, { name: "GCP", category: "Sky", level: 3 }], projects: [{ projectId: 3, name: "Svindeldeteksjon", role: "Utvikler" }, { projectId: 9, name: "Datadeling", role: "Utvikler" }] },
  { _id: 11, name: "Ida Karlsen", title: "Utvikler", skills: [{ name: "Neo4j", category: "Database", level: 3 }, { name: "Java", category: "Språk", level: 4 }, { name: "Kubernetes", category: "Plattform", level: 2 }], projects: [{ projectId: 3, name: "Svindeldeteksjon", role: "Utvikler" }, { projectId: 11, name: "Prismotor", role: "Utvikler" }] },
  { _id: 12, name: "Erik Haugen", title: "Arkitekt", skills: [{ name: "C#", category: "Språk", level: 5 }, { name: "Azure", category: "Sky", level: 4 }, { name: "PostgreSQL", category: "Database", level: 3 }], projects: [{ projectId: 7, name: "Innbyggerportal", role: "Arkitekt" }, { projectId: 8, name: "Skoleskyss", role: "Arkitekt" }] },
  { _id: 13, name: "Thea Moen", title: "Senior utvikler", skills: [{ name: "Kotlin", category: "Språk", level: 3 }, { name: "Go", category: "Språk", level: 4 }, { name: "Kubernetes", category: "Plattform", level: 4 }], projects: [{ projectId: 10, name: "Skadeoppgjør", role: "Tech lead" }, { projectId: 11, name: "Prismotor", role: "Utvikler" }] },
  { _id: 14, name: "Sander Eriksen", title: "Utvikler", skills: [{ name: "TypeScript", category: "Språk", level: 3 }, { name: "Python", category: "Språk", level: 3 }, { name: "MongoDB", category: "Database", level: 3 }, { name: "Elasticsearch", category: "Database", level: 2 }], projects: [{ projectId: 11, name: "Prismotor", role: "Utvikler" }, { projectId: 12, name: "Kundeservice-chat", role: "Utvikler" }] },
  { _id: 15, name: "Maja Solberg", title: "Designer", skills: [{ name: "Figma", category: "Design", level: 5 }, { name: "React", category: "Rammeverk", level: 3 }, { name: "TypeScript", category: "Språk", level: 2 }], projects: [{ projectId: 6, name: "Digital byggesak", role: "Designer" }, { projectId: 7, name: "Innbyggerportal", role: "Designer" }] },
  { _id: 16, name: "Fredrik Bakken", title: "Tech lead", skills: [{ name: "Kotlin", category: "Språk", level: 5 }, { name: "Spring Boot", category: "Rammeverk", level: 4 }, { name: "Kafka", category: "Plattform", level: 3 }, { name: "MongoDB", category: "Database", level: 2 }], projects: [{ projectId: 4, name: "Kundeplattform", role: "Tech lead" }] },
  { _id: 17, name: "Sara Lund", title: "Designer", skills: [{ name: "Figma", category: "Design", level: 4 }, { name: "TypeScript", category: "Språk", level: 2 }], projects: [{ projectId: 4, name: "Kundeplattform", role: "Designer" }] },
  { _id: 18, name: "Andreas Strand", title: "Utvikler", skills: [{ name: "C#", category: "Språk", level: 4 }, { name: "Azure", category: "Sky", level: 3 }, { name: "Terraform", category: "Plattform", level: 3 }], projects: [{ projectId: 6, name: "Digital byggesak", role: "Utvikler" }] },
  { _id: 19, name: "Julie Dahl", title: "Utvikler", skills: [{ name: "Java", category: "Språk", level: 3 }, { name: "PostgreSQL", category: "Database", level: 4 }, { name: "Azure", category: "Sky", level: 2 }], projects: [{ projectId: 6, name: "Digital byggesak", role: "Utvikler" }] },
  { _id: 20, name: "Martin Lie", title: "Plattformingeniør", skills: [{ name: "Go", category: "Språk", level: 3 }, { name: "Kubernetes", category: "Plattform", level: 5 }, { name: "Terraform", category: "Plattform", level: 5 }, { name: "GCP", category: "Sky", level: 4 }], projects: [{ projectId: 6, name: "Digital byggesak", role: "Plattformingeniør" }, { projectId: 9, name: "Datadeling", role: "Plattformingeniør" }] },
  { _id: 21, name: "Hanna Myhre", title: "Utvikler", skills: [{ name: "TypeScript", category: "Språk", level: 4 }, { name: "React", category: "Rammeverk", level: 4 }], projects: [{ projectId: 8, name: "Skoleskyss", role: "Utvikler" }] },
  { _id: 22, name: "Kristian Holm", title: "Dataingeniør", skills: [{ name: "Python", category: "Språk", level: 4 }, { name: "Go", category: "Språk", level: 3 }, { name: "PostgreSQL", category: "Database", level: 3 }], projects: [{ projectId: 8, name: "Skoleskyss", role: "Dataingeniør" }, { projectId: 15, name: "Ruteoptimering", role: "Dataingeniør" }] },
  { _id: 23, name: "Vilde Aas", title: "Dataingeniør", skills: [{ name: "Python", category: "Språk", level: 5 }, { name: "Kafka", category: "Plattform", level: 3 }, { name: "GCP", category: "Sky", level: 3 }], projects: [{ projectId: 9, name: "Datadeling", role: "Tech lead" }, { projectId: 14, name: "Nettanalyse", role: "Dataingeniør" }] },
  { _id: 24, name: "Tobias Bø", title: "Utvikler", skills: [{ name: "Kotlin", category: "Språk", level: 3 }, { name: "Java", category: "Språk", level: 4 }, { name: "Terraform", category: "Plattform", level: 2 }], projects: [{ projectId: 9, name: "Datadeling", role: "Utvikler" }, { projectId: 15, name: "Ruteoptimering", role: "Utvikler" }] },
  { _id: 25, name: "Even Ruud", title: "Plattformingeniør", skills: [{ name: "Rust", category: "Språk", level: 4 }, { name: "Go", category: "Språk", level: 4 }, { name: "Kubernetes", category: "Plattform", level: 3 }], projects: [{ projectId: 13, name: "Strømportal", role: "Plattformingeniør" }, { projectId: 14, name: "Nettanalyse", role: "Plattformingeniør" }] },
  { _id: 26, name: "Ane Sæther", title: "Designer", skills: [{ name: "Figma", category: "Design", level: 4 }, { name: "React", category: "Rammeverk", level: 2 }], projects: [{ projectId: 12, name: "Kundeservice-chat", role: "Designer" }] },
  { _id: 27, name: "Mia Tangen", title: "Senior utvikler", skills: [{ name: "TypeScript", category: "Språk", level: 5 }, { name: "Python", category: "Språk", level: 2 }, { name: "Elasticsearch", category: "Database", level: 4 }], projects: [{ projectId: 12, name: "Kundeservice-chat", role: "Tech lead" }, { projectId: 14, name: "Nettanalyse", role: "Utvikler" }] },
  { _id: 28, name: "Sindre Vik", title: "Senior utvikler", skills: [{ name: "Rust", category: "Språk", level: 5 }, { name: "C#", category: "Språk", level: 3 }, { name: "AWS", category: "Sky", level: 4 }], projects: [{ projectId: 10, name: "Skadeoppgjør", role: "Utvikler" }, { projectId: 13, name: "Strømportal", role: "Tech lead" }] },
  { _id: 29, name: "Live Brekke", title: "Utvikler", skills: [{ name: "Rust", category: "Språk", level: 3 }, { name: "TypeScript", category: "Språk", level: 4 }, { name: "Neo4j", category: "Database", level: 2 }], projects: [{ projectId: 7, name: "Innbyggerportal", role: "Utvikler" }, { projectId: 15, name: "Ruteoptimering", role: "Utvikler" }] },
  { _id: 30, name: "Oskar Fossum", title: "Utvikler", skills: [{ name: "Rust", category: "Språk", level: 4 }, { name: "Python", category: "Språk", level: 3 }, { name: "Go", category: "Språk", level: 2 }], projects: [{ projectId: 15, name: "Ruteoptimering", role: "Tech lead" }] }
]);

db.consultants.createIndex({ name: 1 });
print(`Seed ferdig: ${db.consultants.countDocuments()} konsulenter, ${db.projects.countDocuments()} prosjekter.`);
