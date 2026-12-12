package com.typeracer.typeracer.model;

import java.time.Instant;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity 
public class RaceParticipants {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private long participant_id;

    @ManyToOne 
    @JoinColumn (name = "race_id", nullable = false)
    private Races race;

    @ManyToOne 
    @JoinColumn (name = "user_id")
    private Users user;

    private String guest_session_id;
    private int wpm;
    private Short placement;
    private boolean is_finished;

    @Column (insertable = false, updatable = false)
    private LocalDateTime joined_at;

    private int typed_chars;
    private Instant finished_at;

    public int getTyped_chars() {
        return typed_chars;
    }
    public void setTyped_chars(int typed_chars) {
        this.typed_chars = typed_chars;
    }

    public Instant getFinished_at() {
        return finished_at;
    }
    public void setFinished_at(Instant finished_at) {
        this.finished_at = finished_at;
    }

    public long getParticipant_id() {
        return participant_id;
    }
    public void setParticipant_id(long participant_id) {
        this.participant_id = participant_id;
    }

    public String getGuest_session_id() {
        return guest_session_id;
    }
    public void setGuest_session_id(String guest_session_id) {
        this.guest_session_id = guest_session_id;
    }

    public Races getRace() {
        return race;
    }
    public void setRace(Races race) {
        this.race = race;
    }
    
    public Users getUser() {
        return user;
    }
    public void setUser(Users user) {
        this.user = user;
    }

    public int getWpm() {
        return wpm;
    }
    public void setWpm(int wpm) {
        this.wpm = wpm;
    }

    public Short getPlacement() {
        return placement;
    }
    public void setPlacement(Short placement) {
        this.placement = placement;
    }

    public boolean isIs_finished() {
        return is_finished;
    }
    public void setIs_finished(boolean is_finished) {
        this.is_finished = is_finished;
    }

    public LocalDateTime getJoined_at() {
        return joined_at;
    }
    public void setJoined_at(LocalDateTime joined_at) {
        this.joined_at = joined_at;
    }
}
