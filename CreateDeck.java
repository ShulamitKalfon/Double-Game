/**
 * Provides deck generation logic and constants for constructing a card table
 * with a fixed number of cards and symbols per card.
 */
public class CreateDeck
{
    /** Total number of cards generated in the deck. */
    public static final int NUM_CARDS = 55;

    /** Total number of available symbols in a full symbol pool. */
    public static final int NUM_SYMBOLS = 57;

    /** Number of symbols placed on each individual card. */
    public static final int SYMBOLS_PER_CARD = 8;

    /** Number of cards generated per series in the seven-card series groups. */
    public static final int SERIE_SEVEN = 7;

    /** Number of cards generated per series in the six-card series groups. */
    public static final int SERIE_SIX = 6;

    /**
     * Builds a two-dimensional array representing cards and their assigned symbols.
     *
     * @param deck array of source symbol identifiers used to populate the cards
     * @return a {@code NUM_CARDS} by {@code SYMBOLS_PER_CARD} array of symbol mappings
     */
    public static int[][] deckAlgorithm(int[] deck)
{
    int[][] cards = new int[NUM_CARDS][SYMBOLS_PER_CARD];
    int line = 0;

    // Stage 1: Generate 8 cards sharing deck[0], each with 7 distinct symbols
    for (int c = 0; c < SYMBOLS_PER_CARD; c++)
    {
        cards[line][0] = deck[0];
        for (int i = 1; i < SYMBOLS_PER_CARD; i++)
        {
            // Assign the next unique symbol from the slice following deck[0]
            cards[line][i] = deck[1 + c * 7 + (i - 1)];
        }
        line++;
    }

    // Stage 2: Generate 5 series of 7 cards, followed by 2 series of 6 cards
    for (int s = 1; s <= 7; s++)
    {
        // Determine card count for the current series
        int count = (s <= 5) ? SERIE_SEVEN : SERIE_SIX;
        for (int m = 0; m < count; m++)
        {
            // Set the series shared symbol in the first column
            cards[line][0] = deck[s];
            for (int k = 1; k < SYMBOLS_PER_CARD; k++)
            {
                // Compute column offset modularly based on card index, series, and position
                int col = (m + s * k) % 7;
                cards[line][k] = deck[1 + k * 7 + col];
            }
            line++;
        }
    }
    return cards;
}
}