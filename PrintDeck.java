import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.Deflater;

/**
 * Renders a 2D array of card symbol IDs into circular JavaFX cards and exports
 * them as a multi-page A4 PDF document.
 */
public class PrintDeck {

    private static final double CARD_SIZE = 360;      // card size in scene units
    private static final double RENDER_SCALE = 2;     // snapshot resolution multiplier
    private static final double SHAPE_BOX = 80;       // every shape is drawn in an 80x80 box

    // PDF layout (points): A4, 2 columns x 3 rows
    /** A4 page width in PDF points. */
    private static final int PAGE_W = 595;
    /** A4 page height in PDF points. */
    private static final int PAGE_H = 842;
    /** Number of card columns per PDF page. */
    private static final int COLS = 2;
    /** Number of card rows per PDF page. */
    private static final int ROWS = 3;
    /** Maximum number of cards placed on a single PDF page. */
    private static final int PER_PAGE = COLS * ROWS;
    /** Rendered card diameter on the PDF page in points. */
    private static final double CARD_PT = 250;

    /** Creates "deck.pdf" in the working directory. */
    public static void printDeck(int[][] deck) {
        printDeck(deck, "deck.pdf");
    }

    /** Creates a PDF with one circular card per row of the array. */
    public static void printDeck(int[][] deck, String fileName) {
        final List<byte[]> images = new ArrayList<>();
        final AtomicReference<Throwable> error = new AtomicReference<>();

        // Render all deck rows into compressed RGB image streams
        Runnable renderAll = () -> {
            try {
                for (int c = 0; c < deck.length; c++) {
                    images.add(renderCard(deck[c], c));
                }
            } catch (Throwable t) {
                error.set(t);
            }
        };

        // Execute rendering on the JavaFX Application Thread
        if (Platform.isFxApplicationThread()) {
            renderAll.run();
        } else {
            try {
                Platform.startup(() -> { });
            } catch (IllegalStateException alreadyStarted) {
                // toolkit already running
            }
            Platform.setImplicitExit(false);

            CountDownLatch latch = new CountDownLatch(1);
            Platform.runLater(() -> {
                try {
                    renderAll.run();
                } finally {
                    latch.countDown();
                }
            });
            try {
                latch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        // Report rendering errors before attempting PDF serialization
        if (error.get() != null) {
            System.out.println("Failed to create PDF: " + error.get());
            return;
        }

        // Assemble and write the final PDF file
        try {
            int px = (int) (CARD_SIZE * RENDER_SCALE);
            writePdf(images, px, new File(fileName));
            System.out.println("The PDF file was created successfully: " + fileName);
        } catch (IOException e) {
            System.out.println("Failed to create PDF: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Card rendering (must run on the JavaFX thread)
    // ------------------------------------------------------------------
    /**
     * Renders a single circular card with its symbols and returns Flate-compressed RGB bytes.
     *
     * @param symbols   array of shape IDs appearing on the card
     * @param cardIndex zero-based index of the card used for deterministic placement/rotation
     * @return Deflate-compressed RGB pixel buffer for the rendered card
     */
    private static byte[] renderCard(int[] symbols, int cardIndex) {
        Group root = new Group();

        Rectangle bg = new Rectangle(0, 0, CARD_SIZE, CARD_SIZE);
        bg.setFill(Color.WHITE);

        double mid = CARD_SIZE / 2;
        Circle border = new Circle(mid, mid, mid - 2);
        border.setFill(Color.WHITE);
        border.setStroke(Color.web("#333333"));
        border.setStrokeWidth(3);
        root.getChildren().addAll(bg, border);

        int n = symbols.length;
        double ringRadius = 115;
        double startAngle = (cardIndex * 23) % 360;

        // Place each symbol shape either at the card center or around a circular ring
        for (int i = 0; i < n; i++) {
            int id = symbols[i];
            if (id < 1 || id > 60) {
                throw new IllegalArgumentException("Invalid symbol id " + id + " in card " + cardIndex);
            }
            Node shape = ShapePicker.createShape(id);

            double cx, cy, scale;
            if (i == 0) {                       // first symbol in the center
                cx = mid;
                cy = mid;
                scale = 1.0;
            } else {                            // the others on a ring
                double a = Math.toRadians(startAngle + (i - 1) * 360.0 / (n - 1));
                cx = mid + ringRadius * Math.cos(a);
                cy = mid + ringRadius * Math.sin(a);
                scale = 0.95;
            }
            double rotation = (i * 47 + cardIndex * 13) % 360;

            shape.getTransforms().addAll(
                    new Translate(cx - SHAPE_BOX / 2, cy - SHAPE_BOX / 2),
                    new Rotate(rotation, SHAPE_BOX / 2, SHAPE_BOX / 2),
                    new Scale(scale, scale, SHAPE_BOX / 2, SHAPE_BOX / 2));
            root.getChildren().add(shape);
        }

        // Capture a scaled snapshot of the card scene graph
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.WHITE);
        params.setTransform(new Scale(RENDER_SCALE, RENDER_SCALE));
        WritableImage img = root.snapshot(params, null);

        // Extract ARGB pixels and convert to composite RGB bytes
        int w = (int) img.getWidth();
        int h = (int) img.getHeight();
        int[] argb = new int[w * h];
        img.getPixelReader().getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), argb, 0, w);

        byte[] rgb = new byte[w * h * 3];
        for (int i = 0; i < argb.length; i++) {
            int p = argb[i];
            int a = (p >>> 24) & 0xFF;
            int r = (p >> 16) & 0xFF, g = (p >> 8) & 0xFF, b = p & 0xFF;
            // composite over white, in case of transparent pixels
            r = (r * a + 255 * (255 - a)) / 255;
            g = (g * a + 255 * (255 - a)) / 255;
            b = (b * a + 255 * (255 - a)) / 255;
            rgb[3 * i] = (byte) r;
            rgb[3 * i + 1] = (byte) g;
            rgb[3 * i + 2] = (byte) b;
        }
        return deflate(rgb);
    }

    /**
     * Compresses a byte array using zlib/Deflate with maximum compression.
     *
     * @param data raw uncompressed byte array
     * @return compressed byte array suitable for PDF FlateDecode streams
     */
    private static byte[] deflate(byte[] data) {
        Deflater d = new Deflater(Deflater.BEST_COMPRESSION);
        d.setInput(data);
        d.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[65536];
        while (!d.finished()) {
            out.write(buf, 0, d.deflate(buf));
        }
        d.end();
        return out.toByteArray();
    }

    // ------------------------------------------------------------------
    // Minimal PDF writer
    // ------------------------------------------------------------------
    /**
     * Writes a valid PDF 1.4 file laying out rendered card images on A4 pages.
     *
     * @param imgs list of Flate-compressed RGB card images
     * @param px   pixel width and height of each square card image
     * @param file destination PDF file
     * @throws IOException if writing to disk fails
     */
    private static void writePdf(List<byte[]> imgs, int px, File file) throws IOException {
        int n = imgs.size();
        int pages = (n + PER_PAGE - 1) / PER_PAGE;
        int lastObj = 2 + n + 2 * pages;
        int[] offsets = new int[lastObj + 1];
        ByteArrayOutputStream bos = new ByteArrayOutputStream();

        write(bos, "%PDF-1.4\n");

        // 1: catalog
        offsets[1] = bos.size();
        write(bos, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        // 2: pages tree
        StringBuilder kids = new StringBuilder();
        for (int p = 0; p < pages; p++) {
            kids.append(4 + n + 2 * p).append(" 0 R ");
        }
        offsets[2] = bos.size();
        write(bos, "2 0 obj\n<< /Type /Pages /Kids [" + kids + "] /Count " + pages + " >>\nendobj\n");

        // 3..: one image per card
        for (int k = 0; k < n; k++) {
            int id = 3 + k;
            byte[] data = imgs.get(k);
            offsets[id] = bos.size();
            write(bos, id + " 0 obj\n<< /Type /XObject /Subtype /Image /Width " + px + " /Height " + px
                    + " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /FlateDecode /Length "
                    + data.length + " >>\nstream\n");
            bos.write(data);
            write(bos, "\nendstream\nendobj\n");
        }

        // pages: content stream + page object
        double gapX = (PAGE_W - COLS * CARD_PT) / (COLS + 1);
        double gapY = (PAGE_H - ROWS * CARD_PT) / (ROWS + 1);

        for (int p = 0; p < pages; p++) {
            int contentId = 3 + n + 2 * p;
            int pageId = contentId + 1;

            // Draw up to PER_PAGE cards on the current page in bottom-up PDF coordinates
            StringBuilder content = new StringBuilder();
            StringBuilder xobjects = new StringBuilder();
            for (int j = 0; j < PER_PAGE; j++) {
                int card = p * PER_PAGE + j;
                if (card >= n) break;
                int col = j % COLS, row = j / COLS;
                double x = gapX + col * (CARD_PT + gapX);
                double yTop = gapY + row * (CARD_PT + gapY);
                double y = PAGE_H - yTop - CARD_PT;
                content.append(String.format(java.util.Locale.US,
                        "q %.2f 0 0 %.2f %.2f %.2f cm /Im%d Do Q\n", CARD_PT, CARD_PT, x, y, card));
                xobjects.append("/Im").append(card).append(' ').append(3 + card).append(" 0 R ");
            }
            byte[] cbytes = content.toString().getBytes(StandardCharsets.US_ASCII);

            offsets[contentId] = bos.size();
            write(bos, contentId + " 0 obj\n<< /Length " + cbytes.length + " >>\nstream\n");
            bos.write(cbytes);
            write(bos, "endstream\nendobj\n");

            offsets[pageId] = bos.size();
            write(bos, pageId + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + PAGE_W + " " + PAGE_H
                    + "] /Resources << /XObject << " + xobjects + ">> >> /Contents " + contentId
                    + " 0 R >>\nendobj\n");
        }

        // xref + trailer
        int xrefPos = bos.size();
        StringBuilder xref = new StringBuilder();
        xref.append("xref\n0 ").append(lastObj + 1).append("\n0000000000 65535 f \n");
        for (int i = 1; i <= lastObj; i++) {
            xref.append(String.format("%010d 00000 n \n", offsets[i]));
        }
        xref.append("trailer\n<< /Size ").append(lastObj + 1).append(" /Root 1 0 R >>\nstartxref\n")
                .append(xrefPos).append("\n%%EOF\n");
        write(bos, xref.toString());

        Files.write(file.toPath(), bos.toByteArray());
    }

    /**
     * Writes an ASCII/ISO-8859-1 string into the output byte stream.
     *
     * @param bos target byte stream
     * @param s   string to encode and append
     * @throws IOException if writing to the stream fails
     */
    private static void write(ByteArrayOutputStream bos, String s) throws IOException {
        bos.write(s.getBytes(StandardCharsets.ISO_8859_1));
    }
}