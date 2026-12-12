// RaceLobbyResponse.java
package com.typeracer.typeracer.dto;

import java.time.Instant;
import java.util.List;

public record RaceLobbyResponse(
    Long participant_id,
    long race_id,
    int text_id,
    int participant_count,
    Instant deadline,
    Instant started_at,
    Long remaining_ms,
    String status,
    List<RacePlayerResponse> participants
) {}