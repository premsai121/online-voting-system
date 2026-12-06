package com.voting.model;

import java.sql.Timestamp;

public class Election {

    public static final String UPCOMING = "UPCOMING";
    public static final String ACTIVE = "ACTIVE";
    public static final String CLOSED = "CLOSED";

    private int id;
    private String title;
    private String description;
    private String status;
    private Timestamp createdAt;

    // Derived values filled in by some queries
    private int candidateCount;
    private int totalVotes;
    private boolean voted; // has the current voter already voted?

    public boolean isUpcoming() { return UPCOMING.equals(status); }
    public boolean isActive() { return ACTIVE.equals(status); }
    public boolean isClosed() { return CLOSED.equals(status); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public int getCandidateCount() { return candidateCount; }
    public void setCandidateCount(int candidateCount) { this.candidateCount = candidateCount; }

    public int getTotalVotes() { return totalVotes; }
    public void setTotalVotes(int totalVotes) { this.totalVotes = totalVotes; }

    public boolean isVoted() { return voted; }
    public void setVoted(boolean voted) { this.voted = voted; }
}
