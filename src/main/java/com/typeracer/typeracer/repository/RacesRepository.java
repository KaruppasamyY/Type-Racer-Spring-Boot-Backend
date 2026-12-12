package com.typeracer.typeracer.repository;

import com.typeracer.typeracer.model.Races;

import jakarta.persistence.LockModeType;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RacesRepository extends JpaRepository<Races, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("""
      SELECT r FROM Races r
      WHERE r.status = 'waiting'
        AND r.created_at > :cutoff
        AND (SELECT COUNT(p) FROM RaceParticipants p WHERE p.race = r) < 5
      ORDER BY r.race_id
      """)
  List<Races> findOpenLobbies(@Param("cutoff") Instant cutoff);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("""
      SELECT r FROM Races r
      WHERE r.status = 'waiting'
        AND r.created_at <= :cutoff
      """)
  List<Races> findExpiredLobbies(@Param("cutoff") Instant cutoff);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("""
      SELECT r FROM Races r
      WHERE r.started_at <= :cutoff
        AND r.status IN ('in_progress', 'finished')
        AND EXISTS (
          SELECT p FROM RaceParticipants p
          WHERE p.race = r AND p.is_finished = false
        )
      """)
  List<Races> findExpiredRacesWithUnfinishedParticipants(@Param("cutoff") Instant cutoff);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT r FROM Races r WHERE r.race_id = :id")
  Optional<Races> findByIdForUpdate(@Param("id") Long id);
}