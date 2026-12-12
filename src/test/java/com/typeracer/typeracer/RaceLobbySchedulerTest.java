package com.typeracer.typeracer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.typeracer.typeracer.model.RaceParticipants;
import com.typeracer.typeracer.model.Races;
import com.typeracer.typeracer.repository.RaceParticipantsRepository;
import com.typeracer.typeracer.repository.RacesRepository;

class RaceLobbySchedulerTest {
    @Test
    void processExpiredRacesFinalizesAllUnfinishedParticipants() {
        RacesRepository racesRepository = mock(RacesRepository.class);
        RaceParticipantsRepository participantsRepository = mock(RaceParticipantsRepository.class);
        RaceLobbyScheduler scheduler = new RaceLobbyScheduler(
                racesRepository,
                participantsRepository);

        Races race = new Races();
        race.setRace_id(8L);
        race.setStatus("finished");
        race.setStarted_at(Instant.now().minusSeconds(61));

        RaceParticipants alreadyFinished = new RaceParticipants();
        alreadyFinished.setIs_finished(true);
        alreadyFinished.setPlacement((short) 1);
        alreadyFinished.setRace(race);

        RaceParticipants unfinished = new RaceParticipants();
        unfinished.setRace(race);
        unfinished.setTyped_chars(27);
        unfinished.setWpm(18);
        List<RaceParticipants> participants = List.of(alreadyFinished, unfinished);

        when(racesRepository.findExpiredRacesWithUnfinishedParticipants(
                org.mockito.ArgumentMatchers.any(Instant.class)))
                .thenReturn(List.of(race));
        when(participantsRepository.findByRace(race)).thenReturn(participants);

        scheduler.processExpiredRaces();

        assertTrue(unfinished.isIs_finished());
        assertEquals(27, unfinished.getTyped_chars());
        assertEquals(18, unfinished.getWpm());
        assertEquals(race.getStarted_at().plusSeconds(60), unfinished.getFinished_at());
        assertEquals((short) 1, alreadyFinished.getPlacement());
        assertEquals("finished", race.getStatus());
        verify(participantsRepository).saveAllAndFlush(participants);
    }
}
