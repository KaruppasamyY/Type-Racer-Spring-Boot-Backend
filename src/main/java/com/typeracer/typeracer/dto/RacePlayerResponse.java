package com.typeracer.typeracer.dto;

public record RacePlayerResponse(
    long participant_id,
    Long user_id,
    String user_name,
    int typed_chars,
    int wpm,
    boolean finished,
    boolean timed_out,
    Short placement,
    Long finish_time_ms
) {}