package com.typeracer.typeracer.model;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "races")
public class Races {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long race_id;
    private int text_id;
    private String status;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant created_at;
    private Instant started_at;

    @JsonIgnore
    @OneToMany(mappedBy = "race", cascade = CascadeType.ALL)
    private List<RaceParticipants> participants;


    @PrePersist
    protected void onCreate() {
        if(created_at == null){
            created_at = Instant.now();
        }
    }

    public Instant getStarted_at() {
        return started_at;
    }
    public void setStarted_at(Instant started_at) {
        this.started_at = started_at;
    }
    
    public List<RaceParticipants> getParticipants() {
        return participants;
    }
    public void setParticipants(List<RaceParticipants> participants) {
        this.participants = participants;
    }

    public long getRace_id() {
        return race_id;
    }
    public void setRace_id(long race_id) {
        this.race_id = race_id;
    }

    public int getText_id() {
        return text_id;
    }
    public void setText_id(int text_id) {
        this.text_id = text_id;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreated_at() {
        return created_at;
    }
}