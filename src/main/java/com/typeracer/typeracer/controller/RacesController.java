package com.typeracer.typeracer.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.typeracer.typeracer.dto.RaceLobbyResponse;
import com.typeracer.typeracer.dto.RaceMatchRequest;
import com.typeracer.typeracer.dto.RacePlayerResponse;
import com.typeracer.typeracer.model.RaceParticipants;
import com.typeracer.typeracer.model.Races;
import com.typeracer.typeracer.model.Users;
import com.typeracer.typeracer.repository.RaceParticipantsRepository;
import com.typeracer.typeracer.repository.RacesRepository;
import com.typeracer.typeracer.repository.UsersRepository;

import jakarta.transaction.Transactional;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/api/races")
@CrossOrigin (origins = "*")
public class RacesController {

    private final RacesRepository racesRepository;
    private final RaceParticipantsRepository participantsRepository;
    private final UsersRepository usersRepository;

    private RaceLobbyResponse toLobbyResponse(
            Races race,
            Long participantId,
            Instant deadline) {
        Long remainingMs = race.getStarted_at() == null
                ? null
                : Math.max(
                        0L,
                        java.time.Duration.between(
                                Instant.now(),
                                race.getStarted_at().plusSeconds(60)).toMillis());

        List<RacePlayerResponse> players = participantsRepository.findByRace(race)
                .stream()
                .map(participant -> {
                    Long finishTimeMs = null;

                    if (race.getStarted_at() != null && participant.getFinished_at() != null) {
                        finishTimeMs = Math.max(
                                0,
                                java.time.Duration.between(
                                        race.getStarted_at(),
                                        participant.getFinished_at()).toMillis());
                    }

                    return new RacePlayerResponse(
                            participant.getParticipant_id(),
                            participant.getUser() == null ? null : participant.getUser().getUser_id(),
                            participant.getUser() == null ? "Guest" : participant.getUser().getUser_name(),
                            participant.getTyped_chars(),
                            participant.getWpm(),
                            participant.isIs_finished(),
                            participant.isIs_finished() && participant.getPlacement() == null,
                            participant.getPlacement(),
                            finishTimeMs);
                })
                .toList();

        return new RaceLobbyResponse(
                participantId,
                race.getRace_id(),
                race.getText_id(),
                players.size(),
                deadline,
                race.getStarted_at(),
                remainingMs,
                race.getStatus(),
                players);
    }

    public RacesController(
        RacesRepository racesRepository, 
        RaceParticipantsRepository participantsRepository, 
        UsersRepository usersRepository
    ) {
        this.racesRepository = racesRepository;
        this.participantsRepository = participantsRepository;
        this.usersRepository = usersRepository;
    }

    @Transactional 
    @PostMapping("/match")
    public RaceLobbyResponse match(@RequestBody RaceMatchRequest request) {
        Instant now = Instant.now();
        Users user = usersRepository.findById(request.user_id())
            .orElseThrow(() -> new RuntimeException("User not found"));

        List<Races> openLobbies = racesRepository.findOpenLobbies(now.minusSeconds(20));
        Races race;

        if (openLobbies.isEmpty()) {
            race = new Races();
            race.setText_id(request.text_id());
            race.setStatus("waiting");
            race = racesRepository.save(race);
        } else {
            race = openLobbies.get(0);
        }

        final Races matchedRace = race;
        RaceParticipants participant = participantsRepository
            .findByRaceAndUser(race, user)
            .orElseGet(() -> {
                RaceParticipants newParticipant = new RaceParticipants();
                newParticipant.setRace(matchedRace);
                newParticipant.setUser(user);
                return participantsRepository.save(newParticipant);
            });

        int participantCount = (int) participantsRepository.countByRace(race);

        if (participantCount >= 5) {
            race.setStatus("in_progress");
            race.setStarted_at(Instant.now());
            racesRepository.save(race);
        }

        Instant deadline = race.getCreated_at() == null
            ? now.plusSeconds(20)
            : race.getCreated_at().plusSeconds(20);

        return toLobbyResponse(
            race,
            participant.getParticipant_id(),
            deadline
        );
    }

    @GetMapping("/{raceId}/lobby")
    public RaceLobbyResponse getLobby(@PathVariable Long raceId) {
        Races race = racesRepository.findById(raceId)
            .orElseThrow(() -> new RuntimeException("Race not found"));

        //int participantCount = (int) participantsRepository.countByRace(race);
        Instant deadline = race.getCreated_at().plusSeconds(20);

        return toLobbyResponse(
            race,
            null,
            deadline
        );
    }

    @PostMapping
    public Races saveRace(@RequestBody Races race) {
        return racesRepository.save(race);
    }

    @GetMapping
    public List<Races> getAllRaces() {
        return racesRepository.findAll();
    }
}
