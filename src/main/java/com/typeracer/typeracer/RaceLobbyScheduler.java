package com.typeracer.typeracer;

import java.time.Instant;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import com.typeracer.typeracer.model.RaceParticipants;
import com.typeracer.typeracer.model.Races;
import com.typeracer.typeracer.repository.RaceParticipantsRepository;
import com.typeracer.typeracer.repository.RacesRepository;

@Controller
public class RaceLobbyScheduler {
    private final RacesRepository racesRepository;
    private final RaceParticipantsRepository participantsRepository;

    public RaceLobbyScheduler(
            RacesRepository racesRepository,
            RaceParticipantsRepository participantsRepository) {
        this.racesRepository = racesRepository;
        this.participantsRepository = participantsRepository;
    }

    @Scheduled(fixedDelay = 500)
    @Transactional
    public void processExpiredLobbies() {
        List<Races> expiredLobbies = racesRepository.findExpiredLobbies(Instant.now().minusSeconds(20));

        for (Races race : expiredLobbies) {
            long participantCount = participantsRepository.countByRace(race);
            if (participantCount >= 2) {
                race.setStatus("in_progress");
                race.setStarted_at(Instant.now());
            } else {
                race.setStatus("cancelled");
            }
        }
    }

    @Scheduled(fixedDelay = 500)
    @Transactional
    public void processExpiredRaces() {
        List<Races> expiredRaces = racesRepository.findExpiredRacesWithUnfinishedParticipants(
                Instant.now().minusSeconds(60));

        for (Races race : expiredRaces) {
            Instant raceDeadline = race.getStarted_at().plusSeconds(60);
            List<RaceParticipants> participants = participantsRepository.findByRace(race);

            for (RaceParticipants participant : participants) {
                if (!participant.isIs_finished()) {
                    participant.setIs_finished(true);
                    participant.setFinished_at(raceDeadline);
                }
            }

            participantsRepository.saveAllAndFlush(participants);
            race.setStatus("finished");
        }
    }
}