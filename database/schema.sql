-- =============================================================
--  Online Voting System - MySQL schema
--  Run:  mysql -u root -p < database/schema.sql
-- =============================================================

CREATE DATABASE IF NOT EXISTS online_voting
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE online_voting;

-- Users: both admins and voters. Passwords are stored only as PBKDF2 hashes.
CREATE TABLE IF NOT EXISTS users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          ENUM('ADMIN', 'VOTER') NOT NULL DEFAULT 'VOTER',
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Elections move UPCOMING -> ACTIVE -> CLOSED. Votes are accepted only while ACTIVE.
CREATE TABLE IF NOT EXISTS elections (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(150) NOT NULL,
    description VARCHAR(1000),
    status      ENUM('UPCOMING', 'ACTIVE', 'CLOSED') NOT NULL DEFAULT 'UPCOMING',
    created_by  INT NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_election_admin FOREIGN KEY (created_by) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS candidates (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    election_id INT NOT NULL,
    name        VARCHAR(100) NOT NULL,
    party       VARCHAR(100),
    manifesto   VARCHAR(1000),
    CONSTRAINT fk_candidate_election FOREIGN KEY (election_id)
        REFERENCES elections (id) ON DELETE CASCADE
);

-- Records THAT a voter has voted in an election (marks the voter as "voted").
-- The UNIQUE key enforces "one person, one vote" at the database level.
CREATE TABLE IF NOT EXISTS voter_participation (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    election_id INT NOT NULL,
    voter_id    INT NOT NULL,
    voted_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_one_vote_per_election UNIQUE (election_id, voter_id),
    CONSTRAINT fk_participation_election FOREIGN KEY (election_id)
        REFERENCES elections (id) ON DELETE CASCADE,
    CONSTRAINT fk_participation_voter FOREIGN KEY (voter_id) REFERENCES users (id)
);

-- Records WHO RECEIVED the vote. There is deliberately no voter_id column here,
-- so a vote cannot be traced back to a voter (secret ballot).
CREATE TABLE IF NOT EXISTS votes (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    election_id  INT NOT NULL,
    candidate_id INT NOT NULL,
    cast_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_votes_election (election_id),
    CONSTRAINT fk_vote_election FOREIGN KEY (election_id)
        REFERENCES elections (id) ON DELETE CASCADE,
    CONSTRAINT fk_vote_candidate FOREIGN KEY (candidate_id)
        REFERENCES candidates (id) ON DELETE CASCADE
);

-- Default admin account.  Email: admin@voting.com   Password: admin123
-- Change this password after the first login in any real deployment.
INSERT INTO users (full_name, email, password_hash, role)
SELECT 'System Admin', 'admin@voting.com',
       'pbkdf2$120000$J4SGsw4vP1KY02lj/Z2hnQ==$+tEtenH6y/gimrdgtPJTxZV8vdMQIiDDOWTxX1RlBqE=',
       'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@voting.com');
