# Raceform Database

The original dataset is [Horse Racing results - UK/Ireland 1988-2026](https://www.kaggle.com/datasets/deltaromeo/horse-racing-results-ukireland-2015-2025) in Kaggle.

## How to build the importing program

```
gradle clean build
```

## How to import the dataset

1. Place the original dataset here, named `raceform.csv`.
2. Import the file to the staging table.

    ```shell
    psql -f import-to-staging.sql
    ```

3. Run the importing program.

    ```shell
    java -jar build/libs/raceform-database.jar
    ```

## Copyright notice

This program is licensed under the Apache License Version 2.0.

