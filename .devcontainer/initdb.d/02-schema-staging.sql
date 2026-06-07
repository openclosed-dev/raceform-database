\encoding utf8

CREATE SCHEMA staging;

CREATE TABLE staging.data (
  date        DATE,
  course      TEXT,
  race_id     INTEGER,
  off         TEXT,

  race_name   TEXT,
  type        TEXT,
  class       TEXT,
  pattern     TEXT,

  rating_band TEXT,
  age_band    TEXT,
  sex_rest    TEXT,
  dist        TEXT,

  going       TEXT,
  ran         INTEGER,
  num         NUMERIC,
  pos         TEXT,

  draw        NUMERIC,
  ovr_btn     TEXT,
  btn         TEXT,
  horse       TEXT,

  age         INTEGER,
  sex         TEXT,
  wgt         TEXT,
  hg          TEXT,

  time        TEXT,
  sp          TEXT,
  jockey      TEXT,
  trainer     TEXT,

  prize       TEXT,
  "or"        TEXT,
  rpr         TEXT,
  ts          TEXT,

  sire        TEXT,
  dam         TEXT,
  damsire     TEXT,
  owner       TEXT,

  comment     TEXT
);
