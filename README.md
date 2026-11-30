# Student Mark Management System

Spring Boot 3 REST API (Controller → Service → Spring Data JPA → H2) with a
Bootstrap 5 + vanilla JavaScript frontend served from `src/main/resources/static/`.

## Requirements
- JDK 17+
- Maven 3.8+ (or open the folder in IntelliJ / Eclipse / VS Code and run `StudentMarkApplication`)
- No database installation: it uses the embedded H2 database.

## Run
```
mvn spring-boot:run
```
Open http://localhost:8080 for the UI. The `StudentMarks` table is created automatically and
data is saved in the `data/` folder, so it survives restarts. Delete that folder to start fresh.

Database viewer: http://localhost:8080/h2-console
(JDBC URL `jdbc:h2:file:./data/studentmarksdb;AUTO_SERVER=TRUE`, user `sa`, empty password).
`docs/schema.sql` has optional sample rows to paste there.

API documentation (Swagger UI): http://localhost:8080/swagger-ui.html

Run tests: `mvn test` (service unit tests + MockMvc controller tests)

## API (base path `/api/v1/marks`)
| Operation | Method & path | Input | Success |
|---|---|---|---|
| Add | POST `/api/v1/marks` | JSON body | 201 + DTO |
| List | GET `/api/v1/marks` | – | 200 + list |
| Get by id | GET `/api/v1/marks/{studentId}` | path id | 200 + DTO |
| Update | PUT `/api/v1/marks/{studentId}` | path id + JSON body | 200 + DTO |
| Delete | DELETE `/api/v1/marks/{studentId}` | path id | 204 |
| Threshold report | GET `/api/v1/marks/reports/threshold?minMarks=75` | query | 200 + list |
| Subject report | GET `/api/v1/marks/reports/subject?subject=Physics` | query | 200 + list |
| Top scorers | GET `/api/v1/marks/reports/top?limit=5` | query | 200 + list |
| Subject averages | GET `/api/v1/marks/reports/average` | – | 200 + list (subject, averageMarks, studentCount) |
| Class summary | GET `/api/v1/marks/reports/summary` | – | 200 + totals, average, highest, lowest, pass % |

Errors return JSON: 400 (validation / bad parameter), 404 (record not found).

Sample body:
```json
{ "studentName": "Ananya Rao", "subject": "Mathematics", "marks": 92, "examDate": "2026-10-12" }
```

## Validation
- Marks 0–100, subject and student name not blank, exam date required (DTO annotations + service checks)
- `minMarks` 0–100, `limit` 1–100

## UI features
- Summary cards (students, class average, highest, lowest, pass rate)
- Bar chart of average marks per subject
- Live search by name or subject, click-to-sort column headers
- Add/edit modal, delete confirmation, three report filters

## Notes
- Column names match the spec exactly (`PhysicalNamingStrategyStandardImpl` in application.properties).
- Result badges in the UI: Distinction ≥ 75, Pass ≥ 40, otherwise Fail (display only).
- Bootstrap loads from a CDN, so the browser needs internet access for styling.
