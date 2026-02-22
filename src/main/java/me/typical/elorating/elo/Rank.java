package me.typical.elorating.elo;

public enum Rank {
    LT5(0),
    HT5(800),
    LT4(1600),
    HT4(2400),
    LT3(3200),
    HT3(4000),
    LT2(4800),
    HT2(5600),
    LT1(6400),
    HT1(7200);

    private final int minElo;

    Rank(int minElo) {
        this.minElo = minElo;
    }

    public int getMinElo() {
        return minElo;
    }
}
