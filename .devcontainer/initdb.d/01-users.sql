\encoding utf8

\getenv analyst_password ANALYST_PASSWORD

-- Read-only user for analysis purposes
CREATE USER analyst WITH PASSWORD :'analyst_password';
