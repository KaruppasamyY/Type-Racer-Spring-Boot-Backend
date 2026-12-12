package com.typeracer.typeracer.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.typeracer.typeracer.model.RaceParticipants;
import com.typeracer.typeracer.model.Races;
import com.typeracer.typeracer.model.Users;
import com.typeracer.typeracer.repository.RaceParticipantsRepository;
import com.typeracer.typeracer.repository.RacesRepository;
import com.typeracer.typeracer.repository.UsersRepository;

@CrossOrigin (origins = "*")
@RestController
@RequestMapping("/api/participants")
public class RaceParticipantsController {

    private final RaceParticipantsRepository raceParticipantsRepository;
    private final RacesRepository racesRepository;
    private final UsersRepository usersRepository;

    public RaceParticipantsController(RaceParticipantsRepository raceParticipantsRepository, 
                                        RacesRepository racesRepository, 
                                        UsersRepository usersRepository) {
        this.raceParticipantsRepository = raceParticipantsRepository;
        this.racesRepository = racesRepository;
        this.usersRepository = usersRepository;
    }

    @PostMapping("/join/{race_id}")
    @Transactional
    public RaceParticipants joinRace(@PathVariable Long race_id, @RequestParam(required = false) Long user_id, @RequestParam(required = false) String guestSessionId){
        
        Races race = racesRepository.findById(race_id)
            .orElseThrow(() -> new RuntimeException("Race Not Found"));

        if(user_id != null){
            Users user = usersRepository.findById(user_id)
                .orElseThrow(() -> new RuntimeException("User Not Found"));

            return raceParticipantsRepository.findByRaceAndUser(race, user)
                .orElseGet(() -> {
                    RaceParticipants participant = new RaceParticipants();
                    participant.setRace(race);
                    participant.setUser(user);
                    return raceParticipantsRepository.saveAndFlush(participant);
                });
        }

        if (guestSessionId == null || guestSessionId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A user_id or guestSessionId is required");
        }

        return raceParticipantsRepository.findByRaceAndGuestSessionId(race, guestSessionId)
            .orElseGet(() -> {
                RaceParticipants participant = new RaceParticipants();
                participant.setRace(race);
                participant.setGuest_session_id(guestSessionId);
                return raceParticipantsRepository.saveAndFlush(participant);
            });
    }

    @PutMapping("/{participantId}/finish")
    @Transactional
    public RaceParticipants finishRace(
            @PathVariable Long participantId,
            @RequestParam int wpm,
            @RequestParam int typedChars) {
        RaceParticipants participantReference = raceParticipantsRepository.findById(participantId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));
        Races race = racesRepository.findByIdForUpdate(
                        participantReference.getRace().getRace_id())
                .orElseThrow(() -> new RuntimeException("Race not found"));
        RaceParticipants participant = raceParticipantsRepository.findByIdForUpdate(participantId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));

        if (participant.isIs_finished()) {
            return participant;
        }

        if (!"in_progress".equals(race.getStatus()) || race.getStarted_at() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Race is not in progress");
        }

        if (!Instant.now().isBefore(race.getStarted_at().plusSeconds(60))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Race time has expired");
        }

        short placement = (short) (raceParticipantsRepository.countFinishedByRace(race) + 1);

        participant.setTyped_chars(Math.max(0, typedChars));
        participant.setWpm(Math.max(0, wpm));
        participant.setPlacement(placement);
        participant.setFinished_at(Instant.now());
        participant.setIs_finished(true);

        RaceParticipants savedParticipant = raceParticipantsRepository.saveAndFlush(participant);

        long totalParticipants = raceParticipantsRepository.countByRace(race);
        long finishedParticipants = raceParticipantsRepository.countFinishedByRace(race);

        if ("in_progress".equals(race.getStatus())
                && finishedParticipants >= totalParticipants) {
            race.setStatus("finished");
            racesRepository.save(race);
        }

        return savedParticipant;
    }

    @PutMapping("/{participantId}/progress")
    @Transactional
    public RaceParticipants updateProgress(
            @PathVariable Long participantId,
            @RequestParam int typedChars,
            @RequestParam int wpm) {
        RaceParticipants participantReference = raceParticipantsRepository.findById(participantId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));
        Races race = racesRepository.findByIdForUpdate(
                        participantReference.getRace().getRace_id())
                .orElseThrow(() -> new RuntimeException("Race not found"));
        RaceParticipants participant = raceParticipantsRepository.findByIdForUpdate(participantId)
                .orElseThrow(() -> new RuntimeException("Participant not found"));

        if (!participant.isIs_finished()
                && "in_progress".equals(race.getStatus())
                && race.getStarted_at() != null
                && Instant.now().isBefore(race.getStarted_at().plusSeconds(60))) {
            participant.setTyped_chars(Math.max(0, typedChars));
            participant.setWpm(Math.max(0, wpm));
            return raceParticipantsRepository.saveAndFlush(participant);
        }

        return participant;
    }

    @PutMapping("/race/{raceId}/timeout")
    @Transactional
    public Races timeoutRace(@PathVariable Long raceId) {
        Races race = racesRepository.findByIdForUpdate(raceId)
                .orElseThrow(() -> new RuntimeException("Race not found"));

        boolean deadlinePassed = race.getStarted_at() != null
                && !Instant.now().isBefore(race.getStarted_at().plusSeconds(60));
        if (deadlinePassed
                && ("in_progress".equals(race.getStatus())
                        || "finished".equals(race.getStatus()))) {
            List<RaceParticipants> participants = raceParticipantsRepository.findByRace(race);
            Instant raceDeadline = race.getStarted_at().plusSeconds(60);

            for (RaceParticipants participant : participants) {
                if (!participant.isIs_finished()) {
                    participant.setIs_finished(true);
                    participant.setFinished_at(raceDeadline);
                }
            }

            raceParticipantsRepository.saveAllAndFlush(participants);
            race.setStatus("finished");
            return racesRepository.save(race);
        }

        return race;
    }

    @GetMapping
    public List<RaceParticipants> getAllRaceParticipants() {
        return raceParticipantsRepository.findAll();
    }
}
