# Online Voting System

A secure web application for running elections online, built with **Java (Servlets & JSP), JDBC and MySQL**.
It has two roles, **Admin** and **Voter**, uses session-based authentication, enforces the
*one person, one vote* rule at the database level, and shows a real-time vote tally to the admin.

## Features

**Admin**
- Create elections and add candidates (name, party, manifesto)
- Control the election lifecycle: `UPCOMING` -> `ACTIVE` -> `CLOSED`
- Live results dashboard that refreshes every 3 seconds, with vote counts, percentages and turnout
- Manage voters: add voters, activate or deactivate accounts

**Voter**
- Self-registration and login
- See open elections and cast exactly one vote per election
- View final results once an election is closed

**Security**
- Passwords hashed with **PBKDF2-HMAC-SHA256** and a random salt (never stored in plain text)
- **Session-based authentication** with session-fixation protection and a 30-minute timeout
- **Role-based access control** through a servlet filter (`/admin/*` and `/voter/*`)
- **One person, one vote**: a `UNIQUE (election_id, voter_id)` constraint plus a database transaction
- **Secret ballot**: the `votes` table has no voter column, so a vote cannot be traced to a voter
- **SQL-injection safe**: every query uses `PreparedStatement`
- **XSS safe**: all user input is escaped in JSP with `<c:out>`
- **CSRF protection** on every form

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Jakarta Servlets 6, JDBC |
| Frontend | JSP + JSTL, HTML5, CSS3, JavaScript (Fetch API) |
| Database | MySQL 8 |
| Build | Maven |
| Server | Apache Tomcat 10.1+ (or the Jetty Maven plugin) |

## Architecture

```
Browser (JSP pages + JavaScript)
        |
        v
AuthFilter / CsrfFilter      -> login check, role check, CSRF token check
        |
        v
Servlets (controllers)       -> LoginServlet, ElectionServlet, VoteServlet, ResultsApiServlet ...
        |
        v
DAO layer (JDBC)             -> UserDAO, ElectionDAO, CandidateDAO, VoteDAO
        |
        v
MySQL database               -> users, elections, candidates, voter_participation, votes
```

### How a vote is cast (`VoteDAO.castVote`)
All of this happens in **one transaction**:
1. Check the election is `ACTIVE` and the candidate belongs to it.
2. Insert into `voter_participation`. This marks the voter as "voted". If they already voted,
   the unique key rejects the insert, even if two requests arrive at the same moment.
3. Insert into `votes`, the anonymous ballot.
4. Commit. If anything fails, everything is rolled back.

## Database schema

```
users               (id, full_name, email UNIQUE, password_hash, role, active, created_at)
elections           (id, title, description, status, created_by -> users, created_at)
candidates          (id, election_id -> elections, name, party, manifesto)
voter_participation (id, election_id, voter_id, voted_at, UNIQUE(election_id, voter_id))
votes               (id, election_id, candidate_id, cast_at)   -- no voter_id: secret ballot
```

## Project structure

```
online-voting-system/
├── database/schema.sql                 # tables + default admin
├── pom.xml
└── src/main/
    ├── java/com/voting/
    │   ├── dao/                        # JDBC data access
    │   ├── filter/                     # AuthFilter, CsrfFilter
    │   ├── model/                      # User, Election, Candidate
    │   ├── servlet/                    # login, register, logout
    │   │   ├── admin/                  # dashboard, elections, candidates, voters, live results API
    │   │   └── voter/                  # dashboard, vote, results
    │   └── util/                       # DBConnection, PasswordUtil, WebUtil
    ├── resources/db.properties         # database settings
    └── webapp/
        ├── WEB-INF/views/              # JSP pages
        ├── WEB-INF/web.xml
        ├── css/style.css
        └── js/app.js
```

## Getting started

### Prerequisites
- JDK 17 or newer
- Maven 3.9+
- MySQL 8

### 1. Create the database
```bash
mysql -u root -p < database/schema.sql
```

### 2. Configure the connection
Edit `src/main/resources/db.properties`, or set environment variables instead (recommended, so your
password is never committed):
```bash
DB_URL=jdbc:mysql://localhost:3306/online_voting
DB_USER=root
DB_PASSWORD=your_password
```

### 3. Run
**Option A: Jetty (no server install needed)**
```bash
mvn jetty:run
```
Open http://localhost:8080

**Option B: Tomcat**
```bash
mvn clean package
```
Copy `target/online-voting-system.war` into Tomcat's `webapps/` folder, start Tomcat and open
http://localhost:8080/online-voting-system

### 4. Log in
| Role | Email | Password |
|---|---|---|
| Admin | admin@voting.com | admin123 |
| Voter | Register a new account on the login page | |

> Change the default admin password before any real use. Generate a new hash with
> `java src/main/java/com/voting/util/PasswordUtil.java <new-password>` and update the `users` table.

## Typical flow
1. Admin logs in and creates an election.
2. Admin adds two or more candidates and starts the election.
3. Voters log in and cast their vote. A second attempt is blocked.
4. The admin watches the live tally update automatically.
5. Admin closes the election, and voters can see the final results and the winner.

## Possible improvements
- Email or OTP verification for voters
- Scheduled start and end times for elections
- Audit log of admin actions
- REST API + Spring Boot backend with a React/Angular frontend
