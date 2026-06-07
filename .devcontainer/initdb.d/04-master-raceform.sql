\encoding utf8

\COPY raceform.country FROM '/docker-entrypoint-initdb.d/country.csv' DELIMITER ',' CSV HEADER;
\COPY raceform.race_type FROM '/docker-entrypoint-initdb.d/race_type.csv' DELIMITER ',' CSV HEADER;
