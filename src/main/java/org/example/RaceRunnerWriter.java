package org.example;

import java.sql.Date;
import java.sql.Time;
import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * A writer for races and runners.
 */
public class RaceRunnerWriter implements ItemWriter<Runner> {

    private static final Logger LOG = LoggerFactory.getLogger(RaceRunnerWriter.class);

    private final JdbcTemplate jdbcTemplate;
    private Race lastRace;

    private final Map<Racecourse, UUID> racecourseCache = new HashMap<>();

    public RaceRunnerWriter(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public void write(Chunk<? extends Runner> chunk) {
        var runners = chunk.getItems();
        var races = runners.stream()
            .map(Runner::race)
            .distinct()
            .dropWhile(race -> race == this.lastRace)
            .toList();

        writeRaces(races);
        this.lastRace = races.getLast();

        writeRunners(runners);
    }

    private void writeRaces(List<Race> races) {
        jdbcTemplate.batchUpdate("""
            INSERT INTO raceform.race(
            race_id, racecourse_id, race_date, post_time,
            race_name, race_type, race_class, race_level,
            distance, going, runners)
            VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            races,
            races.size(),
            (ps, race) -> {
                ps.setObject(1, race.id());
                ps.setObject(2, findRacecourse(race.racecourse()));
                ps.setDate(3, Date.valueOf(race.date()));
                ps.setTime(4, Time.valueOf(race.postTime()));
                ps.setString(5, race.name());
                ps.setString(6, race.type());
                ps.setObject(7, race.raceClass(), Types.INTEGER);
                ps.setString(8, race.level());
                ps.setString(9, race.distance());
                ps.setString(10, race.going());
                ps.setInt(11, race.runners());
            }
        );
    }

    private UUID findRacecourse(Racecourse racecourse) {
        UUID id = racecourseCache.get(racecourse);
        if (id == null) {
            id = fetchRacecourse(racecourse);
            racecourseCache.put(racecourse, id);
        }
        return id;
    }

    private UUID fetchRacecourse(Racecourse racecourse) {
        if (racecourse.country() != null) {
            return jdbcTemplate.queryForObject("""
                SELECT racecourse_id FROM raceform.racecourse
                WHERE racecourse_name = ? AND country_code = ?
                """,
                UUID.class,
                racecourse.name(),
                racecourse.country()
            );
        } else {
            var found = jdbcTemplate.queryForList("""
                SELECT racecourse_id FROM raceform.racecourse
                WHERE racecourse_name = ?
                """,
                UUID.class,
                racecourse.name()
            );
            if (found.isEmpty()) {
                LOG.error("Racecourse was not found: {}", racecourse);
                throw new IllegalArgumentException("Invalid racecourse: " + racecourse);
            } else if (found.size() > 1) {
                LOG.warn("Multiple racecourses were found: {}", racecourse);
            }
            return found.getFirst();
        }
    }

    private void writeRunners(List<? extends Runner> runners) {
        jdbcTemplate.batchUpdate("""
            INSERT INTO raceform.runner(
                race_id, horse_id, saddle_number, draw_number,
                order_of_finish, reason,
                jockey_id, trainer_id,
                age, gender
            )
            VALUES(?, (
                SELECT horse_id FROM raceform.horse
                WHERE horse_name = ?
                AND country_code = ?
                AND birth_year = ?
            ),
            ?, ?, ?, ?, (
                SELECT jockey_id FROM raceform.jockey
                WHERE jockey_name = ?
            ), (
                SELECT trainer_id FROM raceform.trainer
                WHERE trainer_name = ?
            ),
            ?, ?
            )
            """,
            runners,
            runners.size(),
            (ps, runner) -> {
                ps.setObject(1, runner.race().id());
                ps.setString(2, runner.horse().name());
                ps.setString(3, runner.horse().country());
                ps.setInt(4, runner.horse().birthYear());
                ps.setObject(5, runner.saddleNumber(), Types.INTEGER);
                ps.setObject(6, runner.drawNumber(), Types.INTEGER);
                ps.setObject(7, runner.orderOfFinish(), Types.INTEGER);
                ps.setString(8, runner.reason());
                ps.setString(9, runner.jockey());
                ps.setString(10, runner.trainer());
                ps.setInt(11, runner.age());
                ps.setString(12, runner.gender());
            }
        );
    }
}
