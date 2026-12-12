package com.typeracer.typeracer.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import com.typeracer.typeracer.model.RaceParticipants;
import com.typeracer.typeracer.model.Races;
import com.typeracer.typeracer.repository.RaceParticipantsRepository;
import com.typeracer.typeracer.repository.RacesRepository;
import com.typeracer.typeracer.repository.UsersRepository;

class RaceParticipantsControllerTest {
    private RaceParticipantsRepository participantsRepository;
    private RacesRepository racesRepository;
    private UsersRepository usersRepository;
    private RaceParticipantsController controller;

    @BeforeEach
    void setUp() {
        participantsRepository = mock(RaceParticipantsRepository.class);
        racesRepository = mock(RacesRepository.class);
        usersRepository = mock(UsersRepository.class);
        controller = new RaceParticipantsController(
                participantsRepository,
                racesRepository,
                usersRepository);
    }

    @Test
    void joinRaceCreatesGuestParticipant() {
        Races race = new Races();

        when(racesRepository.findById(1L)).thenReturn(Optional.of(race));
        when(participantsRepository.findByRaceAndGuestSessionId(race, "guest-1"))
                .thenReturn(Optional.empty());
        when(participantsRepository.saveAndFlush(any(RaceParticipants.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RaceParticipants participant = controller.joinRace(1L, null, "guest-1");

        assertSame(race, participant.getRace());
        assertEquals("guest-1", participant.getGuest_session_id());
        verify(participantsRepository).saveAndFlush(any(RaceParticipants.class));
    }

    @Test
    void updateProgressPersistsParticipantProgress() {
        RaceParticipants participant = new RaceParticipants();
        Races race = new Races();
        race.setRace_id(1L);
        race.setStatus("in_progress");
        race.setStarted_at(Instant.now());
        participant.setRace(race);

        when(participantsRepository.findById(2L)).thenReturn(Optional.of(participant));
        when(participantsRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.of(participant));
        when(racesRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(race));
        when(participantsRepository.saveAndFlush(participant)).thenReturn(participant);

        controller.updateProgress(2L, 42, 75);

        assertEquals(42, participant.getTyped_chars());
        assertEquals(75, participant.getWpm());
        verify(participantsRepository).saveAndFlush(participant);
    }

    @Test
    void finishRaceRejectsResultsAfterRaceDeadline() {
        RaceParticipants participant = new RaceParticipants();
        Races race = new Races();
        race.setRace_id(1L);
        race.setStatus("in_progress");
        race.setStarted_at(Instant.now().minusSeconds(61));
        participant.setRace(race);

        when(participantsRepository.findById(3L)).thenReturn(Optional.of(participant));
        when(participantsRepository.findByIdForUpdate(3L))
                .thenReturn(Optional.of(participant));
        when(racesRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(race));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.finishRace(3L, 50, 100));

        assertEquals(409, exception.getStatusCode().value());
    }

    @Test
    void timeoutRaceFinalizesEveryUnfinishedParticipant() {
        Races race = new Races();
        race.setRace_id(4L);
        race.setStatus("in_progress");
        race.setStarted_at(Instant.now().minusSeconds(61));

        RaceParticipants finishedParticipant = new RaceParticipants();
        finishedParticipant.setIs_finished(true);
        finishedParticipant.setPlacement((short) 1);
        finishedParticipant.setRace(race);

        RaceParticipants timedOutParticipant = new RaceParticipants();
        timedOutParticipant.setRace(race);
        timedOutParticipant.setTyped_chars(37);
        timedOutParticipant.setWpm(24);
        List<RaceParticipants> participants = List.of(finishedParticipant, timedOutParticipant);

        when(racesRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(race));
        when(participantsRepository.findByRace(race)).thenReturn(participants);
        when(racesRepository.save(race)).thenReturn(race);

        controller.timeoutRace(4L);

        assertEquals(true, timedOutParticipant.isIs_finished());
        assertEquals(37, timedOutParticipant.getTyped_chars());
        assertEquals(24, timedOutParticipant.getWpm());
        assertEquals(race.getStarted_at().plusSeconds(60), timedOutParticipant.getFinished_at());
        assertEquals((short) 1, finishedParticipant.getPlacement());
        verify(participantsRepository).saveAllAndFlush(participants);
        assertEquals("finished", race.getStatus());
    }

    @Test
    void timeoutRaceRepairsUnfinishedParticipantsWhenRaceAlreadyFinished() {
        Races race = new Races();
        race.setRace_id(5L);
        race.setStatus("finished");
        race.setStarted_at(Instant.now().minusSeconds(61));

        RaceParticipants participant = new RaceParticipants();
        participant.setRace(race);
        participant.setTyped_chars(19);
        participant.setWpm(11);
        List<RaceParticipants> participants = List.of(participant);

        when(racesRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(race));
        when(participantsRepository.findByRace(race)).thenReturn(participants);

        controller.timeoutRace(5L);

        assertEquals(true, participant.isIs_finished());
        assertEquals(19, participant.getTyped_chars());
        assertEquals(11, participant.getWpm());
        assertEquals(race.getStarted_at().plusSeconds(60), participant.getFinished_at());
        verify(participantsRepository).saveAllAndFlush(participants);
    }
}
