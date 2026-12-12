# Claims Platform – Backend

A Spring Boot backend for an insurance claims platform, built for the Chubb AI Take Home Assessment.
Claimants can report and track claims;
claims officers pick up, review and decide them; 
managers can see the money currently at risk (liability exposure).


> \*\*Scope of this submission:\*\* the REST backend is complete and manually verified end to end.
> Kafka, automated tests and the Angular frontend are \*\*not\*\* part of this submission as the time is limited.
For more info on this (see(#what-is-not-done) section below). 
An AI journal is in (docs/ai-journal.md).

## Tech stack

|Area|Choice|
|-|-|
|Language / build|Java 17, Maven (wrapper included)|
|Framework|Spring Boot 4.0.10 (Web, Data JPA, Validation, Actuator)|
|Database|H2, in-memory|
|Frontend|not included|
|Messaging|not included|

## How to run

Prerequisite: JDK 17.

\---------------------
To Run in Visual studio terminal, Navigate to project path :-
cd backend/claims-service
./mvnw spring-boot:run        


The API starts on http://localhost:8080. 
Data lives in memory and is lost when the app stops.
The H2 console is enabled at http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:claims`).

### Try it

`docs/api-examples.http` contains a full walkthrough (submit → pick up → request info → provide info →
approve → history → workload → exposure). 
Open it with the VS Code **REST Client** extension, or send the
same requests with PowerShell:-


for example:

\--powershell
$body = @{ claimantName="Deepika Varma"; claimantEmail="deepu@example.com"; market="SG"; claimType="MOTOR";
           description="Rear-ended at a traffic light"; incidentDate="2026-12-01"; claimedAmount=4500.00 } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/claims" -ContentType "application/json" -Body $body


## Claim lifecycle

\-----------------------------------
SUBMITTED -> UNDER\_REVIEW -> APPROVED -> SETTLED
                 |   ^
                 v   |
            INFO\_REQUESTED
                 
UNDER\_REVIEW -> REJECTED


The allowed transitions are defined above. 
Every change is written to a `claim\_history` table, which gives the claimant a timeline and gives us an audit trail.

## API

|Who|Method and path|Purpose|
|-|-|-|
|Claimant|`POST /api/claims`|Submit a claim (MOTOR)|
|Claimant|`GET /api/claims?claimantEmail=...`|Track my claims|
|Claimant|`POST /api/claims/{id}/info`|Answer an information request|
|Both|`GET /api/claims/{id}`|Claim details|
|Both|`GET /api/claims/{id}/history`|Status timeline|
|Officer|`GET /api/claims?status=SUBMITTED`|Queue of new claims|
|Officer|`POST /api/claims/{id}/assign`|Pick up a claim|
|Officer|`POST /api/claims/{id}/transition`|Request info, approve, reject, settle (optionally revise the reserve)|
|Officer|`GET /api/claims?officer=...`|My claims|
|Officer|`GET /api/reports/workload?officer=...`|My claims per status|
|Manager|`GET /api/reports/exposure`|Reserved money on open claims, total and per market|
|claimant|'GET /api/claims?claimantEmail=...'|Claimant tracks their claims|
|Officer|'POST /api/claims/{id}/transition'|Invalid Transition move from approved claim to rejected(should return 409)|
|Officer |'GET /api/claims?officer=...'|Filter claims by officer and status|
|Claimant|'POST /api/claims'|Invalid claim submission - negative amount (should return 400)|



Error responses: `400` validation error, 
`403` not your claim, 
`404` unknown claim,

`400` bad request,
`409` invalid status change or the claim was changed by someone else at the same time.

## Design decisions

* **Single Spring Boot service, layered** (`web` → `service` → `repo`, plus `model` and `dto`). 
One service is enough for this scope and keeps the code easy to follow.
* **Workflow rules in the domain.** `ClaimStatus.canMoveTo(...)` is the only place that knows which moves are
legal, so the service and controllers cannot drift apart.
* **Exposure** is the sum of `reserveAmount` over *open* claims (submitted, under review, info requested,
approved). 
Rejected and settled claims no longer carry liability. 
The reserve starts equal to the claimed amount and the officer can revise it when moving a claim.
* **Optimistic locking** (`@Version`) so two officers cannot silently overwrite each other; the second one gets a `409`.
* **Ownership checks:** only the assigned officer can progress a claim, and only the claimant (matched by email)
can answer an information request.
* **H2 in memory** was chosen so the project runs with one command and no database setup, which suits a take-home
assessment. 
For production, PostgreSQL (or the company's standard database) would replace it.
* **Spring Boot 4.0.10.** Spring Initializr no longer offered a 3.x line, so I used the latest stable
(non-snapshot) patch of the 4.0 line instead of the newest 4.2.0 release.
* **Where Kafka would fit (not built).** REST stays for commands and queries that need an immediate answer.
Kafka would carry events such as `claim.submitted` and `claim.status-changed`, published after the database
commit, keyed by claim id so one claim's events stay in order. 
Consumers (customer notifications, analytics,
audit) could then work independently of the claims service.

## What is not done

* **Kafka eventing** (described above): The Kafka starter was added when the project was generated but no Kafka
code is part of this submission as tool installation took time and laptop availability is not there.
* **Automated tests:** The flow was verified manually through the API (like the flow, history, workload and exposure results).
* **Angular frontend: Need more time to proceed**
* **Authentication and authorization.** Officers and claimants are identified only by the name or email in the
request. A real system needs Spring Security (like JWT) with roles.
* **Smaller gaps:** `market` is free text and not validated against the six supported markets;
The service layer throws web exceptions directly
(a domain exception layer would be cleaner).

## Project layout

\--------------------------------
backend/claims-service/src/main/java/com/claims/claims
  model/    Claim, ClaimHistory, ClaimStatus, ClaimType
  repo/     Spring Data repositories and report queries
  dto/      request and response records
  service/  ClaimService (workflow rules, reports)
  web/      ClaimController, ReportController, error handling
docs/
  api-examples.http   walkthrough requests
  ai-journal.md       how AI was used 

