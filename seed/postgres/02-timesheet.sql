-- Timeføringer: rundt 1 million rader, til indeksoppgavene (fordypning A).
--
-- Dataene er laget med en fast formel, så alle får nøyaktig de samme radene.
-- Tabellen har bevisst bare primærnøkkel-indeksen. Resten skal dere lage selv.

CREATE TABLE timesheet (
  id            bigserial PRIMARY KEY,
  consultant_id integer NOT NULL REFERENCES consultant (id),
  project_id    integer NOT NULL REFERENCES project (id),
  work_date     date NOT NULL,
  hours         numeric(3, 1) NOT NULL
);

INSERT INTO timesheet (consultant_id, project_id, work_date, hours)
SELECT
  a.consultant_id,
  a.project_id,
  date '2022-01-01' + ((g * 7 + a.consultant_id * 13 + a.project_id * 29) % 1461),  -- 2022–2025
  (2 + ((g * 31 + a.consultant_id) % 13)) / 2.0                                       -- 1,0–7,0 timer
FROM assignment a
CROSS JOIN generate_series(1, (SELECT ceil(1000000.0 / count(*))::int FROM assignment)) AS g;

ANALYZE timesheet;
