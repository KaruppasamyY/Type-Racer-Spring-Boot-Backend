package com.typeracer.typeracer.model;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long user_id;
    private String user_name;
    private String pwd;
    @Column(insertable = false, updatable = false)
    private Instant user_created_at;

    @JsonIgnore
    @OneToMany(mappedBy = "user")
    private List<RaceParticipants> participations;

    public List<RaceParticipants> getParticipations() {
        return participations;
    }
    public void setParticipations(List<RaceParticipants> participations) {
        this.participations = participations;
    }
    public long getUser_id() {
        return user_id;
    }
    public void setUser_id(long user_id) {
        this.user_id = user_id;
    }
    public String getUser_name() {
        return user_name;
    }
    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }
    public String getPwd() {
        return pwd;
    }
    public void setPwd(String pwd) {
        this.pwd = pwd;
    }
    public Instant getUser_created_at() {
        return user_created_at;
    }
}
