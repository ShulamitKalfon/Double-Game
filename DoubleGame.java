/*
 * Project: Double-Game
 * Description: Desktop card-game generator that lets the user choose 57 distinct shapes,
 * constructs a 55-card deck where every pair of cards shares exactly one symbol,
 * renders the cards into a printable PDF, and saves the resulting file.
 *
 * Copyright (c) [Shukamit Kalfon / 03/12/2026] - All rights reserved.
 */

import javafx.application.Platform;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/**
- Main class of the Double-Game project.
- Flow: ShapePicker -> CreateDeck -> PrintDeck -> save the PDF for the user.
 */
public class DoubleGame {

    /** Upper bound of valid shape IDs accepted during validation. */
    private static final int TOTAL_SHAPES = 60;

    /** Required number of distinct shapes selected by the user. */
    private static final int NUM_SYMBOLS = 57;

    /** Total number of cards generated in the deck. */
    private static final int NUM_CARDS = 55;

    /** Number of symbols placed on each card. */
    private static final int SYMBOLS_PER_CARD = 8;

    /** Number of cards laid out per PDF page. */
    private static final int CARDS_PER_PAGE = 6;

    /** Default output file name when no save destination is chosen. */
    private static final String DEFAULT_FILE_NAME = "DoubleGame_deck.pdf";

    /**
     * Entry point of the Double-Game application.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        try {
            run();
        } finally {
            // Closes any open JavaFX window (such as the "processing" message) and ends the program
            try {
                Platform.exit();
            } catch (Exception ignored) {
                // JavaFX was never started - nothing to close
            }
        }
    }

    /**
     * Executes the four-stage workflow: shape selection, deck generation and
     * verification, PDF rendering and validation, and saving the output file.
     */
    private static void run() {
        System.out.println("Welcome to Double-Game!");

        // ---------- Step 1: shape selection ----------
        System.out.println("Step 1 of 4: Please select your shapes in the window that opens.");
        int[] symbols = ShapePicker.chooseShapes();

        String error = validateSymbols(symbols);
        if (error != null) {
            fail("The shape selection is not valid: " + error);
            return;
        }
        System.out.println("Step 1 completed: " + NUM_SYMBOLS + " shapes were selected successfully.");

        // ---------- Step 2: deck creation ----------
        System.out.println("Step 2 of 4: Creating the deck of cards...");
        int[][] deck;
        try {
            deck = CreateDeck.deckAlgorithm(symbols);
        } catch (RuntimeException e) {
            fail("The deck could not be created: " + e);
            return;
        }

        error = validateDeck(deck, symbols);
        if (error != null) {
            fail("The deck is not valid: " + error);
            return;
        }
        System.out.println("Step 2 completed: " + NUM_CARDS + " cards were created and verified. "
                + "Every two cards share exactly one symbol.");

        // ---------- Step 3: PDF creation ----------
        System.out.println("Step 3 of 4: Creating the PDF file...");
        Path pdf;
        try {
            pdf = Files.createTempFile("double_game_deck", ".pdf");
        } catch (IOException e) {
            fail("A temporary file could not be created: " + e.getMessage());
            return;
        }

        PrintDeck.printDeck(deck, pdf.toString());

        error = validatePdf(pdf);
        if (error != null) {
            fail("The PDF file is not valid: " + error);
            return;
        }
        System.out.println("Step 3 completed: the PDF file was created and verified.");

        // ---------- Step 4: let the user save the file ----------
        System.out.println("Step 4 of 4: Please choose where to save your PDF file.");
        File target = askUserForTargetFile();
        if (target == null) {
            // The user cancelled the dialog - save in the working directory instead
            target = new File(DEFAULT_FILE_NAME);
            System.out.println("No location was chosen. The file will be saved in the program folder.");
        }

        // Copy the validated temporary PDF to the target location and clean up
        try {
            Files.copy(pdf, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            Files.deleteIfExists(pdf);
        } catch (IOException e) {
            fail("The PDF file could not be saved: " + e.getMessage());
            return;
        }

        System.out.println("Your deck was saved successfully: " + target.getAbsolutePath());
        System.out.println("Thank you for using Double-Game. Goodbye!");
    }

    // ------------------------------------------------------------------
    // Validation
    // ------------------------------------------------------------------

    /** Returns null if the selected symbols are valid, otherwise a description of the problem. */
    private static String validateSymbols(int[] symbols) {
        if (symbols == null) {
            return "no data was returned.";
        }
        if (symbols.length != NUM_SYMBOLS) {
            return "expected " + NUM_SYMBOLS + " shapes but received " + symbols.length + ".";
        }
        Set<Integer> seen = new HashSet<>();
        for (int id : symbols) {
            if (id < 1 || id > TOTAL_SHAPES) {
                return "the selection was cancelled or incomplete (invalid shape number " + id + ").";
            }
            if (!seen.add(id)) {
                return "shape number " + id + " was selected more than once.";
            }
        }
        return null;
    }

    /** Returns null if the deck is valid, otherwise a description of the problem. */
    private static String validateDeck(int[][] deck, int[] symbols) {
        if (deck == null) {
            return "no data was returned.";
        }
        if (deck.length != NUM_CARDS) {
            return "expected " + NUM_CARDS + " cards but received " + deck.length + ".";
        }

        Set<Integer> allowed = new HashSet<>();
        for (int id : symbols) {
            allowed.add(id);
        }

        // Each card: correct size, allowed symbols only, no repeated symbol
        for (int c = 0; c < deck.length; c++) {
            if (deck[c] == null || deck[c].length != SYMBOLS_PER_CARD) {
                return "card " + (c + 1) + " does not contain " + SYMBOLS_PER_CARD + " symbols.";
            }
            Set<Integer> onCard = new HashSet<>();
            for (int id : deck[c]) {
                if (!allowed.contains(id)) {
                    return "card " + (c + 1) + " contains a symbol that was not selected (" + id + ").";
                }
                if (!onCard.add(id)) {
                    return "card " + (c + 1) + " contains the symbol " + id + " more than once.";
                }
            }
        }

        // Every pair of cards: exactly one common symbol
        for (int a = 0; a < deck.length; a++) {
            for (int b = a + 1; b < deck.length; b++) {
                int common = 0;
                for (int x : deck[a]) {
                    for (int y : deck[b]) {
                        if (x == y) {
                            common++;
                        }
                    }
                }
                if (common != 1) {
                    return "cards " + (a + 1) + " and " + (b + 1) + " share " + common
                            + " symbols instead of exactly one.";
                }
            }
        }
        return null;
    }

    /** Returns null if the PDF file looks valid, otherwise a description of the problem. */
    private static String validatePdf(Path pdf) {
        try {
            if (!Files.exists(pdf) || Files.size(pdf) == 0) {
                return "the file was not created or is empty.";
            }
            byte[] bytes = Files.readAllBytes(pdf);
            String text = new String(bytes, StandardCharsets.ISO_8859_1);

            // Verify PDF header, EOF trailer marker, and page count metadata
            if (!text.startsWith("%PDF-")) {
                return "the file does not start with a PDF header.";
            }
            int tailStart = Math.max(0, text.length() - 1024);
            if (!text.substring(tailStart).contains("%%EOF")) {
                return "the file is incomplete (missing end-of-file marker).";
            }
            int expectedPages = (NUM_CARDS + CARDS_PER_PAGE - 1) / CARDS_PER_PAGE;
            if (!text.contains("/Count " + expectedPages + " ")) {
                return "the file does not contain the expected " + expectedPages + " pages.";
            }
            return null;
        } catch (IOException e) {
            return "the file could not be read: " + e.getMessage();
        }
    }

    // ------------------------------------------------------------------
    // User interaction
    // ------------------------------------------------------------------

    /** Opens a "Save As" dialog on the JavaFX thread. Returns null if the user cancels. */
    private static File askUserForTargetFile() {
        AtomicReference<File> chosen = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        // Configure and show the PDF save dialog on the JavaFX thread
        Runnable dialog = () -> {
            try {
                FileChooser chooser = new FileChooser();
                chooser.setTitle("Save your Double-Game deck");
                chooser.setInitialFileName(DEFAULT_FILE_NAME);
                chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF files (*.pdf)", "*.pdf"));
                File file = chooser.showSaveDialog(null);
                if (file != null && !file.getName().toLowerCase().endsWith(".pdf")) {
                    file = new File(file.getParentFile(), file.getName() + ".pdf");
                }
                chosen.set(file);
            } finally {
                latch.countDown();
            }
        };

        if (Platform.isFxApplicationThread()) {
            dialog.run();
        } else {
            Platform.runLater(dialog);
            try {
                latch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return chosen.get();
    }

    /**
     * Prints an error message to standard output when the game flow cannot complete.
     *
     * @param message specific failure description
     */
    private static void fail(String message) {
        System.out.println("ERROR: " + message);
        System.out.println("The game could not be completed. Please run the program again.");
    }
}