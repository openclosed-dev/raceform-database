package org.example;

import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JobConfig {

    private static final int CHUNK_SIZE = 100;

    @Bean
    public Job job(JobRepository jobRepository,
        Step jockeyStep,
        Step trainerStep,
        Step racecourseStep,
        Step horseStep,
        Step raceStep
    ) {
        return new JobBuilder("job", jobRepository)
            .start(jockeyStep)
            .next(trainerStep)
            .next(racecourseStep)
            .next(horseStep)
            .next(raceStep)
            .build();
    }

    @Bean
    public Step jockeyStep(
        JobRepository jobRepository,
        DataSource dataSource
    ) {
        return new StepBuilder("jockeyStep", jobRepository)
            .<String, String>chunk(CHUNK_SIZE)
            .reader(jockeyReader(dataSource))
            .writer(jockeyWriter(dataSource))
            .build();
    }

    @Bean
    public ItemReader<String> jockeyReader(DataSource dataSource) {
        return new JdbcCursorItemReader<String>(
            dataSource,
            """
            SELECT DISTINCT(jockey) FROM staging.data
            ORDER BY jockey
            """,
            (rs, _) -> rs.getString(1)
        );
    }

    @Bean
    public ItemWriter<String> jockeyWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<String>()
            .dataSource(dataSource)
            .sql("""
                INSERT INTO raceform.jockey(jockey_name)
                VALUES(?)
                """)
            .itemPreparedStatementSetter(
                (item, ps) -> ps.setString(1, item)
            )
            .build();
    }

    @Bean
    public Step trainerStep(
        JobRepository jobRepository,
        DataSource dataSource
    ) {
        return new StepBuilder("trainerStep", jobRepository)
            .<String, String>chunk(CHUNK_SIZE)
            .reader(trainerReader(dataSource))
            .writer(trainerWriter(dataSource))
            .build();
    }

    @Bean
    public ItemReader<String> trainerReader(DataSource dataSource) {
        return new JdbcCursorItemReader<String>(
            dataSource,
            """
            SELECT DISTINCT(trainer) FROM staging.data
            ORDER BY trainer
            """,
            (rs, _) -> rs.getString(1)
        );
    }

    @Bean
    public ItemWriter<String> trainerWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<String>()
            .dataSource(dataSource)
            .sql("""
                INSERT INTO raceform.trainer(trainer_name)
                VALUES(?)
                """)
            .itemPreparedStatementSetter(
                (item, ps) -> ps.setString(1, item)
            )
            .build();
    }

    @Bean
    public Step racecourseStep(
        JobRepository jobRepository,
        DataSource dataSource
    ) {
        return new StepBuilder("racecourseStep", jobRepository)
            .<String, Racecourse>chunk(CHUNK_SIZE)
            .reader(racecourseReader(dataSource))
            .processor(new RacecourseProcessor())
            .writer(racecourseWriter(dataSource))
            .build();
    }

    @Bean
    public ItemReader<String> racecourseReader(DataSource dataSource) {
        return new JdbcCursorItemReader<String>(
            dataSource,
            """
            SELECT DISTINCT(course) FROM staging.data
            ORDER BY course
            """,
            (rs, _) -> rs.getString(1)
        );
    }

    @Bean
    public ItemWriter<Racecourse> racecourseWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Racecourse>()
            .dataSource(dataSource)
            .sql("""
                INSERT INTO raceform.racecourse(racecourse_name, country_code)
                VALUES(:name, :country)
                """)
            .beanMapped()
            .build();
    }

    @Bean
    public Step horseStep(
        JobRepository jobRepository,
        DataSource dataSource
    ) {
        return new StepBuilder("horseStep", jobRepository)
            .<RawHorse, Horse>chunk(CHUNK_SIZE)
            .reader(horseReader(dataSource))
            .processor(new HorseProcessor())
            .writer(horseWriter(dataSource))
            .build();
    }

    @Bean
    public ItemReader<RawHorse> horseReader(DataSource dataSource) {
        return new JdbcCursorItemReader<RawHorse>(
            dataSource,
            """
            SELECT horse, date, age, sex
            FROM staging.data
            ORDER BY horse, date, age
            """,
            (rs, _) -> new RawHorse(
                rs.getString(1),
                rs.getDate(2),
                rs.getInt(3),
                rs.getString(4))
        );
    }

    @Bean
    public ItemWriter<Horse> horseWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Horse>()
            .dataSource(dataSource)
            .sql("""
                INSERT INTO raceform.horse(
                    horse_name, country_code, birth_year, gender
                )
                VALUES(:name, :country, :birthYear, :gender)
                """)
            .beanMapped()
            .build();
    }

    @Bean
    public Step raceStep(
        JobRepository jobRepository,
        DataSource dataSource
    ) {
        return new StepBuilder("raceStep", jobRepository)
            .<RawResult, Runner>chunk(CHUNK_SIZE)
            .reader(resultReader(dataSource))
            .processor(new ResultProcessor())
            .writer(new RaceRunnerWriter(dataSource))
            .build();
    }

    @Bean
    public ItemReader<RawResult> resultReader(DataSource dataSource) {
        return new JdbcCursorItemReader<RawResult>(
            dataSource,
            """
            SELECT date, course, race_id, off, race_name, type, class, pattern, rating_band, age_band, sex_rest, dist, going, ran,
            num, pos, draw, horse, age, sex,
            jockey, trainer
            FROM staging.data
            ORDER BY date, course, race_id;
            """,
            JobConfig::mapToResult
        );
    }

    private static RawResult mapToResult(ResultSet rs, int rowNum) throws SQLException {
        return new RawResult(
            // race
            rs.getDate(1).toLocalDate(),
            rs.getString(2),
            rs.getInt(3),
            rs.getString(4),
            rs.getString(5),
            rs.getString(6),
            rs.getString(7),
            rs.getString(8),
            rs.getString(9),
            rs.getString(10),
            rs.getString(11),
            rs.getString(12),
            rs.getString(13),
            // runner
            rs.getInt(14),
            rs.getBigDecimal(15),
            rs.getString(16),
            rs.getBigDecimal(17),
            rs.getString(18),
            rs.getInt(19),
            rs.getString(20),
            rs.getString(21), // jockey
            rs.getString(22) // trainer
        );
    }
}
