package com.typeracer.typeracer.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.typeracer.typeracer.model.RaceParticipants;
import com.typeracer.typeracer.model.Races;
import com.typeracer.typeracer.model.Users;

import jakarta.persistence.LockModeType;

public interface RaceParticipantsRepository extends JpaRepository<RaceParticipants, Long> {
    long countByRace(Races race);

    boolean existsByRaceAndUser(Races race, Users user);

    Optional<RaceParticipants> findByRaceAndUser(Races race, Users user);

    @Query("""
            SELECT p FROM RaceParticipants p
            WHERE p.race = :race AND p.guest_session_id = :guestSessionId
            """)
    Optional<RaceParticipants> findByRaceAndGuestSessionId(
            @Param("race") Races race,
            @Param("guestSessionId") String guestSessionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM RaceParticipants p WHERE p.participant_id = :id")
    Optional<RaceParticipants> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            SELECT COUNT(p) FROM RaceParticipants p
            WHERE p.race = :race AND p.is_finished = true
            """)
    long countFinishedByRace(@Param("race") Races race);

    List<RaceParticipants> findByRace(Races race);
}