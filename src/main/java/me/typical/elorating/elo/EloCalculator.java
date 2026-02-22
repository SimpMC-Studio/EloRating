package me.typical.elorating.elo;

public final class EloCalculator {

    private EloCalculator() {}

    /**
     * Calculates the expected score for player A against player B.
     * E_A = 1 / (1 + 10^((R_B - R_A) / 400))
     */
    public static double expectedScore(int ratingA, int ratingB) {
        return 1.0 / (1.0 + Math.pow(10.0, (ratingB - ratingA) / 400.0));
    }

    /**
     * Calculates the new rating for a player after a match.
     * R'_A = R_A + K * (S_A - E_A)
     *
     * @param rating   current rating
     * @param opponent opponent's current rating
     * @param won      whether the player won
     * @param kFactor  K-factor (e.g. 32)
     * @return new rating (minimum 0)
     */
    public static int newRating(int rating, int opponent, boolean won, int kFactor) {
        double expected = expectedScore(rating, opponent);
        double actual = won ? 1.0 : 0.0;
        int change = (int) Math.round(kFactor * (actual - expected));
        return Math.max(0, rating + change);
    }

    /**
     * Calculates the raw elo change (positive = gain, negative = loss).
     */
    public static int eloChange(int rating, int opponent, boolean won, int kFactor) {
        double expected = expectedScore(rating, opponent);
        double actual = won ? 1.0 : 0.0;
        return (int) Math.round(kFactor * (actual - expected));
    }
}
