package org.example;

public record Runner(
    Race race,
    Horse horse,
    Integer saddleNumber,
    Integer drawNumber,
    Integer orderOfFinish,
    String reason,
    String jockey,
    String trainer,
    int age,
    String gender
) {
}
