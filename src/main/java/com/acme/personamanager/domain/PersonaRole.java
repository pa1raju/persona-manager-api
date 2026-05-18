package com.acme.personamanager.domain;

public enum PersonaRole {
    READER(1),
    MAKER(2),
    CHECKER(3);

    private final int rank;
    PersonaRole(int rank) { this.rank = rank; }

    public int rank() { return rank; }
    public boolean isAtLeast(PersonaRole other) { return this.rank >= other.rank; }
    public boolean isHigherThan(PersonaRole other) { return this.rank > other.rank; }
}
