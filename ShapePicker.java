import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class ShapePicker {

    public static final int TOTAL_SHAPES = 100;   // shapes offered to the user
    public static final int PICK_COUNT = 57;      // shapes the user must choose

    private static final Color OUTLINE = Color.web("#333333");

    // ------------------------------------------------------------------
    // Color palette
    // ------------------------------------------------------------------
    private static final Color TURQUOISE = Color.web("#2EC4B6");
    private static final Color CORAL = Color.web("#FF7F50");
    private static final Color GOLD = Color.web("#FFD700");
    private static final Color PURPLE = Color.web("#7B2CBF");
    private static final Color BRONZE = Color.web("#CD7F32");
    private static final Color DARK_BRONZE = Color.web("#8A5A2B");
    private static final Color MAGENTA = Color.web("#D100D1");
    private static final Color CRIMSON = Color.web("#DC143C");
    private static final Color MUSTARD = Color.web("#C9A227");
    private static final Color HONEY_MUSTARD = Color.web("#E8B923");
    private static final Color SALMON = Color.web("#FA8072");
    private static final Color ROYAL_BLUE = Color.web("#2F5FD0");
    private static final Color EMERALD_LIGHT = Color.web("#4CD98C");
    private static final Color ICE_BLUE = Color.web("#BDE7F7");
    private static final Color AMBER = Color.web("#FF9F1C");
    private static final Color LILAC = Color.web("#C8A2C8");
    private static final Color OLIVE = Color.web("#7A8B2F");
    private static final Color MINT = Color.web("#8FE3B0");
    private static final Color OCHRE = Color.web("#CC7722");
    private static final Color COPPER = Color.web("#B8683A");
    private static final Color AQUA = Color.web("#00D9C0");
    private static final Color INDIGO = Color.web("#4B0082");
    private static final Color SAGE = Color.web("#A3B18A");
    private static final Color BURGUNDY = Color.web("#800020");
    private static final Color DARK_BURGUNDY = Color.web("#4A0F1C");
    private static final Color PISTACHIO = Color.web("#A8D08D");
    private static final Color COBALT = Color.web("#0047AB");
    private static final Color TERRACOTTA = Color.web("#E2725B");
    private static final Color OLD_GOLD = Color.web("#B8962E");
    private static final Color LIGHT_GOLD = Color.web("#F3E08A");
    private static final Color CREAM = Color.web("#FFF3C4");
    private static final Color RUST = Color.web("#B7410E");
    private static final Color PASTEL_BLUE = Color.web("#A9CBEA");
    private static final Color EGGPLANT = Color.web("#5B3A5E");
    private static final Color SEA_GREEN = Color.web("#2E8B57");
    private static final Color LAVENDER = Color.web("#A78BDA");
    private static final Color CYAN = Color.web("#00B4D8");
    private static final Color FOREST = Color.web("#1E6B2E");
    private static final Color SAGE_GREEN = Color.web("#7C9A6D");
    private static final Color OLIVE_GREEN = Color.web("#6B8E23");
    private static final Color STEEL_BLUE = Color.web("#4682B4");
    private static final Color COCOA = Color.web("#6F4E37");
    private static final Color SILVER = Color.web("#B0B3B8");
    private static final Color FUCHSIA = Color.web("#E91E8C");
    private static final Color PEACH = Color.web("#FFB88C");
    private static final Color LIME = Color.web("#7ED321");
    private static final Color DEEP_SKY = Color.web("#3FA9F5");
    private static final Color LIGHT_BLUE = Color.web("#8ED1F7");

    /**
     * Shows the selection window, waits until the user picks 57 different shapes,
     * and returns an array (size 57) with the unique IDs of the chosen shapes.
     * If the window is closed early, the unfilled cells remain 0.
     */
    public static int[] chooseShapes() {
        final int[] result = new int[PICK_COUNT];

        if (Platform.isFxApplicationThread()) {
            showSelectionWindow(result);
        } else {
            try {
                Platform.startup(() -> { });          // starts the JavaFX toolkit
            } catch (IllegalStateException alreadyStarted) {
                // toolkit is already running - fine
            }
            Platform.setImplicitExit(false);

            CountDownLatch latch = new CountDownLatch(1);
            Platform.runLater(() -> {
                try {
                    showSelectionWindow(result);
                } finally {
                    latch.countDown();
                }
            });
            try {
                latch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return result;
    }

    // ------------------------------------------------------------------
    private static void showSelectionWindow(int[] result) {
        Stage stage = new Stage();
        stage.setTitle("Shape Selection");

        Label title = new Label("Choose " + PICK_COUNT + " different shapes from the following "
                + TOTAL_SHAPES + " shapes by clicking on the desired shapes");
        title.setFont(Font.font(16));
        title.setWrapText(true);

        Label counter = new Label("Selected: 0 / " + PICK_COUNT);
        counter.setFont(Font.font(14));

        List<Integer> chosen = new ArrayList<>();

        TilePane grid = new TilePane(8, 8);
        grid.setPrefColumns(10);
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(6));

        for (int id = 1; id <= TOTAL_SHAPES; id++) {
            final int shapeId = id;
            StackPane cell = new StackPane(createShape(id));
            cell.setPrefSize(88, 88);
            cell.setMinSize(88, 88);
            cell.setMaxSize(88, 88);
            setCellStyle(cell, false);

            cell.setOnMouseClicked(e -> {
                if (chosen.contains(shapeId)) {              // click again = un-select
                    chosen.remove(Integer.valueOf(shapeId));
                    setCellStyle(cell, false);
                } else if (chosen.size() < PICK_COUNT) {
                    chosen.add(shapeId);
                    setCellStyle(cell, true);
                }
                counter.setText("Selected: " + chosen.size() + " / " + PICK_COUNT);

                if (chosen.size() == PICK_COUNT) {
                    for (int i = 0; i < PICK_COUNT; i++) {
                        result[i] = chosen.get(i);
                    }
                    stage.close();
                }
            });
            grid.getChildren().add(cell);
        }

        // The grid has 100 shapes, so it is placed inside a scroll pane
        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefViewportWidth(1000);
        scroll.setPrefViewportHeight(560);

        VBox root = new VBox(12, title, scroll, counter);
        root.setPadding(new Insets(15));
        root.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(root));
        stage.showAndWait();                                  // blocks until the window is closed

        // Window closed after all picks -> show the processing message
        if (chosen.size() == PICK_COUNT) {
            Label msg = new Label("We are processing your game cards...");
            msg.setFont(Font.font(18));
            StackPane p = new StackPane(msg);
            p.setPadding(new Insets(30));
            Stage msgStage = new Stage();
            msgStage.setTitle("Please wait");
            msgStage.setScene(new Scene(p));
            msgStage.show();
        }
    }

    private static void setCellStyle(Pane cell, boolean selected) {
        cell.setStyle(selected
                ? "-fx-border-color: #00aa00; -fx-border-width: 4; -fx-background-color: #e6ffe6;"
                : "-fx-border-color: #999999; -fx-border-width: 1; -fx-background-color: white;");
    }

    // ------------------------------------------------------------------
    // Shape factory: every shape is drawn inside an 80x80 box
    // ------------------------------------------------------------------
    public static Node createShape(int id) {
        if (id <= 30) {
            return createShapeA(id);
        } else if (id <= 60) {
            return createShapeB(id);
        } else {
            return createShapeC(id);
        }
    }

    // ---------------------------- shapes 1-30 -------------------------
    private static Node createShapeA(int id) {
        Group g = new Group();
        switch (id) {
            case 1: { // rectangle: half turquoise, half coral
                g.getChildren().addAll(
                        paint(new Rectangle(5, 20, 35, 40), TURQUOISE),
                        paint(new Rectangle(40, 20, 35, 40), CORAL));
                break;
            }
            case 2: // lightning bolt, gold
                g.getChildren().add(paint(new Polygon(45, 0, 15, 45, 35, 45, 25, 80, 62, 30, 42, 30, 58, 0), GOLD));
                break;
            case 3: { // purple star
                double[] pts = new double[20];
                for (int i = 0; i < 10; i++) {
                    double r = (i % 2 == 0) ? 38 : 16;
                    double a = Math.toRadians(-90 + i * 36);
                    pts[2 * i] = 40 + r * Math.cos(a);
                    pts[2 * i + 1] = 42 + r * Math.sin(a);
                }
                g.getChildren().add(paint(new Polygon(pts), PURPLE));
                break;
            }
            case 4: { // bronze circle with magenta dots
                g.getChildren().add(paint(new Circle(40, 40, 35), BRONZE));
                double[][] dots = {{28, 28}, {52, 28}, {40, 42}, {26, 54}, {54, 54}};
                for (double[] d : dots) {
                    g.getChildren().add(new Circle(d[0], d[1], 5, MAGENTA));
                }
                break;
            }
            case 5: // crimson diamond
                g.getChildren().add(paint(new Polygon(40, 2, 75, 40, 40, 78, 5, 40), CRIMSON));
                break;
            case 6: // left arrow, mustard
                g.getChildren().add(paint(new Polygon(2, 40, 32, 10, 32, 28, 76, 28, 76, 52, 32, 52, 32, 70), MUSTARD));
                break;
            case 7: // right arrow, salmon pink
                g.getChildren().add(paint(new Polygon(78, 40, 48, 10, 48, 28, 4, 28, 4, 52, 48, 52, 48, 70), SALMON));
                break;
            case 8: // down arrow, royal blue
                g.getChildren().add(paint(new Polygon(40, 78, 10, 48, 28, 48, 28, 4, 52, 4, 52, 48, 70, 48), ROYAL_BLUE));
                break;
            case 9: // up arrow, light emerald
                g.getChildren().add(paint(new Polygon(40, 2, 10, 32, 28, 32, 28, 76, 52, 76, 52, 32, 70, 32), EMERALD_LIGHT));
                break;
            case 10: { // water drop, ice blue
                Shape drop = Shape.union(new Polygon(40, 2, 20, 48, 60, 48), new Circle(40, 54, 21));
                g.getChildren().add(paint(drop, ICE_BLUE));
                break;
            }
            case 11: { // crescent, amber
                Shape moon = Shape.subtract(new Circle(40, 40, 36), new Circle(54, 34, 30));
                g.getChildren().add(paint(moon, AMBER));
                break;
            }
            case 12: { // cloud, lilac
                Shape cloud = new Rectangle(15, 42, 52, 20);
                cloud = Shape.union(cloud, new Circle(25, 45, 16));
                cloud = Shape.union(cloud, new Circle(42, 33, 20));
                cloud = Shape.union(cloud, new Circle(58, 46, 15));
                g.getChildren().add(paint(cloud, LILAC));
                break;
            }
            case 13: { // leaf, olive
                Path leaf = new Path(
                        new MoveTo(8, 72),
                        new QuadCurveTo(8, 8, 72, 8),
                        new QuadCurveTo(72, 72, 8, 72),
                        new ClosePath());
                paint(leaf, OLIVE);
                Line vein = new Line(10, 70, 55, 25);
                vein.setStroke(OUTLINE);
                g.getChildren().addAll(leaf, vein);
                break;
            }
            case 14: { // cone, mint
                Shape cone = Shape.union(new Polygon(40, 4, 72, 70, 8, 70), new Ellipse(40, 70, 32, 9));
                g.getChildren().add(paint(cone, MINT));
                break;
            }
            case 15: { // simple smiley, ochre
                Arc mouth = new Arc(40, 44, 20, 16, 200, 140);
                mouth.setType(ArcType.OPEN);
                mouth.setFill(null);
                mouth.setStroke(Color.BLACK);
                mouth.setStrokeWidth(3);
                g.getChildren().addAll(
                        paint(new Circle(40, 40, 36), OCHRE),
                        new Circle(28, 30, 4, Color.BLACK),
                        new Circle(52, 30, 4, Color.BLACK),
                        mouth);
                break;
            }
            case 16: { // sun, copper
                for (int i = 0; i < 8; i++) {
                    double a = Math.toRadians(i * 45);
                    Line ray = new Line(40 + 24 * Math.cos(a), 40 + 24 * Math.sin(a),
                            40 + 38 * Math.cos(a), 40 + 38 * Math.sin(a));
                    ray.setStroke(COPPER);
                    ray.setStrokeWidth(4);
                    g.getChildren().add(ray);
                }
                g.getChildren().add(paint(new Circle(40, 40, 18), COPPER));
                break;
            }
            case 17: { // hollow circle, aqua
                Circle c = new Circle(40, 40, 33);
                c.setFill(Color.TRANSPARENT);
                c.setStroke(AQUA);
                c.setStrokeWidth(6);
                g.getChildren().add(c);
                break;
            }
            case 18: // right triangle, indigo
                g.getChildren().add(paint(new Polygon(10, 8, 10, 72, 74, 72), INDIGO));
                break;
            case 19: // stairs, sage
                g.getChildren().add(paint(new Polygon(4, 76, 4, 58, 22, 58, 22, 40, 40, 40, 40, 22, 58, 22, 58, 4, 76, 4, 76, 76), SAGE));
                break;
            case 20: { // arch / rainbow, burgundy
                Arc arc = new Arc(40, 62, 32, 32, 0, 180);
                arc.setType(ArcType.OPEN);
                arc.setFill(null);
                arc.setStroke(BURGUNDY);
                arc.setStrokeWidth(9);
                g.getChildren().add(arc);
                break;
            }
            case 21: // ellipse, pistachio
                g.getChildren().add(paint(new Ellipse(40, 40, 37, 23), PISTACHIO));
                break;
            case 22: { // rounded rectangle with four colored quarters
                Group quarters = new Group(
                        new Rectangle(5, 15, 35, 25) {{ setFill(CYAN); }},
                        new Rectangle(40, 15, 35, 25) {{ setFill(PEACH); }},
                        new Rectangle(5, 40, 35, 25) {{ setFill(FUCHSIA); }},
                        new Rectangle(40, 40, 35, 25) {{ setFill(LIME); }});
                Rectangle clip = new Rectangle(5, 15, 70, 50);
                clip.setArcWidth(24);
                clip.setArcHeight(24);
                quarters.setClip(clip);

                Rectangle border = new Rectangle(5, 15, 70, 50);
                border.setArcWidth(24);
                border.setArcHeight(24);
                border.setFill(Color.TRANSPARENT);
                border.setStroke(OUTLINE);
                g.getChildren().addAll(quarters, border);
                break;
            }
            case 23: // trapezoid, cobalt
                g.getChildren().add(paint(new Polygon(22, 15, 58, 15, 76, 65, 4, 65), COBALT));
                break;
            case 24: { // pizza slice, terracotta
                Circle p1 = new Circle(32, 28, 5, TERRACOTTA.darker());
                Circle p2 = new Circle(48, 28, 5, TERRACOTTA.darker());
                Circle p3 = new Circle(40, 46, 5, TERRACOTTA.darker());
                g.getChildren().addAll(paint(new Polygon(40, 78, 6, 14, 74, 14), TERRACOTTA), p1, p2, p3);
                break;
            }
            case 25: // parallelogram, honey mustard
                g.getChildren().add(paint(new Polygon(22, 15, 76, 15, 58, 65, 4, 65), HONEY_MUSTARD));
                break;
            case 26: { // hourglass, old gold
                g.getChildren().addAll(
                        paint(new Polygon(14, 8, 66, 8, 40, 40), OLD_GOLD),
                        paint(new Polygon(40, 40, 14, 72, 66, 72), OLD_GOLD),
                        paint(new Rectangle(10, 3, 60, 6), OLD_GOLD),
                        paint(new Rectangle(10, 71, 60, 6), OLD_GOLD));
                break;
            }
            case 27: // house, cream with rust roof
                g.getChildren().addAll(
                        paint(new Rectangle(15, 36, 50, 40), CREAM),
                        paint(new Polygon(4, 38, 40, 4, 76, 38), RUST));
                break;
            case 28: { // warning sign, mint with burgundy exclamation mark
                g.getChildren().addAll(
                        paint(new Polygon(40, 4, 77, 72, 3, 72), MINT),
                        new Rectangle(37, 26, 6, 26) {{ setFill(BURGUNDY); }},
                        new Circle(40, 61, 4, BURGUNDY));
                break;
            }
            case 29: { // vase, pastel light blue
                Path vase = new Path(
                        new MoveTo(30, 4), new LineTo(50, 4), new LineTo(50, 18),
                        new CubicCurveTo(78, 34, 72, 68, 56, 76),
                        new LineTo(24, 76),
                        new CubicCurveTo(8, 68, 2, 34, 30, 18),
                        new ClosePath());
                g.getChildren().add(paint(vase, PASTEL_BLUE));
                break;
            }
            case 30: { // medal, dark bronze
                Circle inner = new Circle(40, 56, 13);
                inner.setFill(Color.TRANSPARENT);
                inner.setStroke(Color.WHITE);
                inner.setStrokeWidth(2);
                g.getChildren().addAll(
                        paint(new Polygon(20, 2, 38, 2, 48, 36, 30, 36), DARK_BRONZE),
                        paint(new Polygon(42, 2, 60, 2, 50, 36, 32, 36), DARK_BRONZE),
                        paint(new Circle(40, 56, 20), DARK_BRONZE),
                        inner);
                break;
            }
        }
        return g;
    }

    // ---------------------------- shapes 31-60 ------------------------
    private static Node createShapeB(int id) {
        Group g = new Group();
        switch (id) {
            case 31: // isometric cube, eggplant (three shades)
                g.getChildren().addAll(
                        paint(new Polygon(40, 4, 72, 21, 40, 38, 8, 21), EGGPLANT.brighter().brighter()),
                        paint(new Polygon(8, 21, 40, 38, 40, 76, 8, 59), EGGPLANT),
                        paint(new Polygon(40, 38, 72, 21, 72, 59, 40, 76), EGGPLANT.darker()));
                break;
            case 32: { // gear, sea green
                Shape gear = new Circle(40, 40, 25);
                for (int i = 0; i < 8; i++) {
                    gear = Shape.union(gear, rotPoly(i * 45, 40, 40, 33, 5, 47, 5, 45, 20, 35, 20));
                }
                gear = Shape.subtract(gear, new Circle(40, 40, 9));
                g.getChildren().add(paint(gear, SEA_GREEN));
                break;
            }
            case 33: { // kaleidoscope: slices in turquoise, crimson, amber, mint
                Color[] cols = {TURQUOISE, CRIMSON, AMBER, MINT};
                for (int i = 0; i < 8; i++) {
                    Arc slice = new Arc(40, 40, 36, 36, i * 45, 45);
                    slice.setType(ArcType.ROUND);
                    g.getChildren().add(paint(slice, cols[i % 4]));
                }
                break;
            }
            case 34: { // seashell, coral
                Arc shell = new Arc(40, 70, 36, 58, 0, 180);
                shell.setType(ArcType.ROUND);
                g.getChildren().add(paint(shell, CORAL));
                for (int a = 25; a <= 155; a += 26) {
                    double r = Math.toRadians(a);
                    Line ridge = new Line(40, 70, 40 + 36 * Math.cos(r), 70 - 58 * Math.sin(r));
                    ridge.setStroke(CORAL.darker().darker());
                    g.getChildren().add(ridge);
                }
                g.getChildren().add(paint(new Rectangle(30, 70, 20, 7), CORAL));
                break;
            }
            case 35: { // key, light gold
                Shape key = Shape.subtract(new Circle(20, 40, 15), new Circle(20, 40, 6));
                key = Shape.union(key, new Rectangle(33, 36, 42, 8));
                key = Shape.union(key, new Rectangle(58, 44, 6, 11));
                key = Shape.union(key, new Rectangle(68, 44, 6, 8));
                g.getChildren().add(paint(key, LIGHT_GOLD));
                break;
            }
            case 36: { // boomerang, lavender
                Path b = new Path(
                        new MoveTo(6, 66),
                        new QuadCurveTo(8, 12, 74, 12),
                        new LineTo(70, 30),
                        new QuadCurveTo(34, 32, 26, 68),
                        new ClosePath());
                g.getChildren().add(paint(b, LAVENDER));
                break;
            }
            case 37: { // twisted square ring, dark burgundy (two interlaced square outlines)
                Rectangle r1 = new Rectangle(16, 16, 48, 48);
                Rectangle r2 = new Rectangle(18, 18, 44, 44);
                r2.setRotate(45);
                for (Rectangle r : new Rectangle[]{r1, r2}) {
                    r.setFill(Color.TRANSPARENT);
                    r.setStroke(DARK_BURGUNDY);
                    r.setStrokeWidth(6);
                }
                g.getChildren().addAll(r1, r2);
                break;
            }
            case 38: { // infinity symbol, cyan
                Polyline inf = new Polyline();
                for (int i = 0; i <= 120; i++) {
                    double t = 2 * Math.PI * i / 120;
                    double d = 1 + Math.sin(t) * Math.sin(t);
                    inf.getPoints().addAll(40 + 36 * Math.cos(t) / d,
                            40 + 36 * Math.sin(t) * Math.cos(t) / d * 1.6);
                }
                inf.setFill(null);
                inf.setStroke(CYAN);
                inf.setStrokeWidth(7);
                g.getChildren().add(inf);
                break;
            }
            case 39: // dreidel (spinning top), mustard
                g.getChildren().addAll(
                        paint(new Rectangle(37, 3, 6, 15), MUSTARD),
                        paint(new Rectangle(18, 18, 44, 28), MUSTARD),
                        paint(new Polygon(18, 46, 62, 46, 40, 77), MUSTARD));
                break;
            case 40: // double-headed arrow, forest green
                g.getChildren().add(paint(new Polygon(2, 40, 24, 18, 24, 32, 56, 32, 56, 18, 78, 40, 56, 62, 56, 48, 24, 48, 24, 62), FOREST));
                break;
            case 41: { // trophy, bronze
                Path cup = new Path(
                        new MoveTo(20, 6), new LineTo(60, 6),
                        new CubicCurveTo(60, 34, 54, 44, 40, 48),
                        new CubicCurveTo(26, 44, 20, 34, 20, 6),
                        new ClosePath());
                Arc h1 = new Arc(18, 22, 10, 10, 90, 180);
                Arc h2 = new Arc(62, 22, 10, 10, 270, 180);
                for (Arc h : new Arc[]{h1, h2}) {
                    h.setType(ArcType.OPEN);
                    h.setFill(null);
                    h.setStroke(BRONZE);
                    h.setStrokeWidth(4);
                }
                g.getChildren().addAll(h1, h2, paint(cup, BRONZE),
                        paint(new Rectangle(36, 48, 8, 16), BRONZE),
                        paint(new Rectangle(24, 64, 32, 9), BRONZE));
                break;
            }
            case 42: { // power symbol, crimson
                Arc ring = new Arc(40, 44, 26, 26, 120, 300);
                ring.setType(ArcType.OPEN);
                ring.setFill(null);
                ring.setStroke(CRIMSON);
                ring.setStrokeWidth(7);
                ring.setStrokeLineCap(StrokeLineCap.ROUND);
                Line bar = new Line(40, 6, 40, 42);
                bar.setStroke(CRIMSON);
                bar.setStrokeWidth(7);
                bar.setStrokeLineCap(StrokeLineCap.ROUND);
                g.getChildren().addAll(ring, bar);
                break;
            }
            case 43: // square with cut corners, sage green
                g.getChildren().add(paint(new Polygon(22, 4, 58, 4, 76, 22, 76, 58, 58, 76, 22, 76, 4, 58, 4, 22), SAGE_GREEN));
                break;
            case 44: { // palm tree, turquoise
                Path l1 = leaf(new double[]{40, 28, 20, 0, 2, 26, 22, 14});
                Path l2 = leaf(new double[]{40, 28, 60, 0, 78, 26, 58, 14});
                Path l3 = leaf(new double[]{40, 28, 22, 22, 6, 50, 26, 36});
                Path l4 = leaf(new double[]{40, 28, 58, 22, 74, 50, 54, 36});
                Path l5 = leaf(new double[]{40, 28, 32, 10, 40, 1, 48, 10});
                g.getChildren().addAll(
                        paint(new Polygon(37, 76, 43, 76, 43, 28, 37, 28), TURQUOISE.darker().darker()),
                        paint(l1, TURQUOISE), paint(l2, TURQUOISE),
                        paint(l3, TURQUOISE), paint(l4, TURQUOISE),
                        paint(l5, TURQUOISE));
                break;
            }
            case 45: { // simple cactus, olive green
                Shape c = roundRect(30, 6, 20, 70, 20);
                c = Shape.union(c, roundRect(12, 24, 10, 28, 10));
                c = Shape.union(c, roundRect(12, 42, 24, 10, 8));
                c = Shape.union(c, roundRect(58, 16, 10, 28, 10));
                c = Shape.union(c, roundRect(44, 34, 24, 10, 8));
                g.getChildren().add(paint(c, OLIVE_GREEN));
                break;
            }
            case 46: // sailboat, gold
                g.getChildren().addAll(
                        paint(new Polygon(8, 58, 72, 58, 60, 73, 20, 73), GOLD),
                        paint(new Rectangle(38, 6, 3, 52), GOLD),
                        paint(new Polygon(42, 8, 42, 54, 70, 54), GOLD),
                        paint(new Polygon(36, 18, 36, 54, 12, 54), GOLD));
                break;
            case 47: { // anchor, steel blue
                Circle ring = new Circle(40, 12, 7);
                ring.setFill(Color.TRANSPARENT);
                ring.setStroke(STEEL_BLUE);
                ring.setStrokeWidth(4);
                Arc hook = new Arc(40, 48, 30, 24, 180, 180);
                hook.setType(ArcType.OPEN);
                hook.setFill(null);
                hook.setStroke(STEEL_BLUE);
                hook.setStrokeWidth(6);
                g.getChildren().addAll(ring, hook,
                        paint(new Rectangle(37, 19, 6, 53), STEEL_BLUE),
                        paint(new Rectangle(26, 28, 28, 6), STEEL_BLUE),
                        paint(new Polygon(2, 48, 16, 46, 8, 58), STEEL_BLUE),
                        paint(new Polygon(78, 48, 64, 46, 72, 58), STEEL_BLUE));
                break;
            }
            case 48: { // padlock, burgundy
                Arc shackle = new Arc(40, 34, 16, 20, 0, 180);
                shackle.setType(ArcType.OPEN);
                shackle.setFill(null);
                shackle.setStroke(BURGUNDY);
                shackle.setStrokeWidth(7);
                Rectangle body = new Rectangle(15, 34, 50, 40);
                body.setArcWidth(10);
                body.setArcHeight(10);
                g.getChildren().addAll(shackle, paint(body, BURGUNDY),
                        new Circle(40, 50, 5, Color.BLACK),
                        new Rectangle(38, 52, 4, 12) {{ setFill(Color.BLACK); }});
                break;
            }
            case 49: { // bell, mint
                Path bell = new Path(
                        new MoveTo(40, 6),
                        new CubicCurveTo(16, 6, 22, 40, 12, 56),
                        new LineTo(68, 56),
                        new CubicCurveTo(58, 40, 64, 6, 40, 6),
                        new ClosePath());
                g.getChildren().addAll(paint(bell, MINT),
                        paint(roundRect(8, 56, 64, 7, 6), MINT),
                        paint(new Circle(40, 69, 6), MINT));
                break;
            }
            case 50: { // clock, mustard face with two purple hands
                Line h1 = new Line(40, 40, 40, 14);
                Line h2 = new Line(40, 40, 58, 50);
                for (Line h : new Line[]{h1, h2}) {
                    h.setStroke(PURPLE);
                    h.setStrokeWidth(4);
                    h.setStrokeLineCap(StrokeLineCap.ROUND);
                }
                g.getChildren().addAll(paint(new Circle(40, 40, 36), MUSTARD), h1, h2,
                        new Circle(40, 40, 3, PURPLE));
                break;
            }
            case 51: { // hot air balloon: peach balloon, cocoa basket
                Line r1 = new Line(22, 46, 34, 62);
                Line r2 = new Line(58, 46, 46, 62);
                r1.setStroke(OUTLINE);
                r2.setStroke(OUTLINE);
                g.getChildren().addAll(r1, r2,
                        paint(new Ellipse(40, 27, 26, 28), PEACH),
                        paint(new Rectangle(31, 62, 18, 14), COCOA));
                break;
            }
            case 52: { // wrench, silver gray
                Shape head = Shape.subtract(new Circle(40, 16, 16), new Rectangle(34, 0, 12, 17));
                Shape wrench = Shape.union(head, roundRect(35, 28, 10, 48, 6));
                paint(wrench, SILVER);
                wrench.setRotate(45);
                g.getChildren().add(wrench);
                break;
            }
            case 53: { // horseshoe magnet, magenta
                Arc top = new Arc(40, 34, 22, 22, 0, 180);
                top.setType(ArcType.OPEN);
                top.setFill(null);
                top.setStroke(MAGENTA);
                top.setStrokeWidth(14);
                g.getChildren().addAll(top,
                        paint(new Rectangle(11, 34, 14, 26), MAGENTA),
                        paint(new Rectangle(55, 34, 14, 26), MAGENTA),
                        paint(new Rectangle(11, 60, 14, 12), Color.LIGHTGRAY),
                        paint(new Rectangle(55, 60, 14, 12), Color.LIGHTGRAY));
                break;
            }
            case 54: { // geometric eye, salmon pink
                Shape almond = Shape.intersect(new Circle(40, 70, 50), new Circle(40, 10, 50));
                g.getChildren().addAll(paint(almond, SALMON),
                        paint(new Circle(40, 40, 12), Color.WHITE),
                        new Circle(40, 40, 5, Color.BLACK));
                break;
            }
            case 55: { // pencil: gold body, indigo tip
                Group pencil = new Group(
                        paint(new Rectangle(28, 4, 24, 52), GOLD),
                        paint(new Polygon(28, 56, 52, 56, 40, 78), INDIGO));
                pencil.setRotate(35);
                g.getChildren().add(pencil);
                break;
            }
            case 56: { // interlocked double rhombus, lime
                Polygon d1 = paint(new Polygon(28, 6, 54, 40, 28, 74, 2, 40), LIME);
                Polygon d2 = paint(new Polygon(52, 6, 78, 40, 52, 74, 26, 40), LIME);
                d1.setOpacity(0.75);
                d2.setOpacity(0.75);
                g.getChildren().addAll(d1, d2);
                break;
            }
            case 57: { // curved pipe, turquoise
                Path outer = new Path(new MoveTo(22, 74), new LineTo(22, 50),
                        new QuadCurveTo(22, 20, 52, 20), new LineTo(74, 20));
                Path inner = new Path(new MoveTo(22, 74), new LineTo(22, 50),
                        new QuadCurveTo(22, 20, 52, 20), new LineTo(74, 20));
                for (Path p : new Path[]{outer, inner}) {
                    p.setFill(null);
                }
                outer.setStroke(OUTLINE);
                outer.setStrokeWidth(18);
                inner.setStroke(TURQUOISE);
                inner.setStrokeWidth(14);
                g.getChildren().addAll(outer, inner,
                        paint(new Rectangle(10, 70, 24, 7), TURQUOISE),
                        paint(new Rectangle(70, 8, 7, 24), TURQUOISE));
                break;
            }
            case 58: { // jagged star rosette, burgundy
                int points = 16;
                double[] pts = new double[points * 4];
                for (int i = 0; i < points * 2; i++) {
                    double r = (i % 2 == 0) ? 38 : 27;
                    double a = Math.toRadians(-90 + i * (180.0 / points));
                    pts[2 * i] = 40 + r * Math.cos(a);
                    pts[2 * i + 1] = 40 + r * Math.sin(a);
                }
                g.getChildren().add(paint(new Polygon(pts), BURGUNDY));
                break;
            }
            case 59: // ice cream cone: cream cone, fuchsia scoop
                g.getChildren().addAll(
                        paint(new Polygon(22, 38, 58, 38, 40, 78), CREAM),
                        paint(new Circle(40, 28, 20), FUCHSIA));
                break;
            case 60: // T-shirt, dark light-blue
                g.getChildren().add(paint(new Polygon(24, 6, 33, 6, 40, 14, 47, 6, 56, 6, 76, 22, 67, 34, 58, 28, 58, 74, 22, 74, 22, 28, 13, 34, 4, 22), DEEP_SKY));
                break;
        }
        return g;
    }

    // ---------------------------- shapes 61-100 -----------------------
    private static Node createShapeC(int id) {
        Group g = new Group();
        switch (id) {
            case 61: // equilateral triangle, purple
                g.getChildren().add(paint(new Polygon(40, 6, 74, 66, 6, 66), PURPLE));
                break;
            case 62: // isosceles triangle, turquoise
                g.getChildren().add(paint(new Polygon(40, 2, 62, 76, 18, 76), TURQUOISE));
                break;
            case 63: // regular pentagon, amber
                g.getChildren().add(paint(regularPolygon(5, 40, 42, 37, -90), AMBER));
                break;
            case 64: // regular hexagon, lilac
                g.getChildren().add(paint(regularPolygon(6, 40, 40, 37, 0), LILAC));
                break;
            case 65: // regular octagon, coral
                g.getChildren().add(paint(regularPolygon(8, 40, 40, 37, 22.5), CORAL));
                break;
            case 66: // simple rhombus, mint
                g.getChildren().add(paint(new Polygon(40, 14, 74, 40, 40, 66, 6, 40), MINT));
                break;
            case 67: // kite (geometric), peach
                g.getChildren().add(paint(new Polygon(40, 4, 62, 28, 40, 76, 18, 28), PEACH));
                break;
            case 68: // Greek cross with equal arms, burgundy
                g.getChildren().add(paint(new Polygon(32, 4, 48, 4, 48, 32, 76, 32, 76, 48, 48, 48,
                        48, 76, 32, 76, 32, 48, 4, 48, 4, 32, 32, 32), BURGUNDY));
                break;
            case 69: // diagonal cross (X), light blue
                g.getChildren().addAll(
                        paint(rotPoly(45, 40, 40, 34, 4, 46, 4, 46, 76, 34, 76), LIGHT_BLUE),
                        paint(rotPoly(-45, 40, 40, 34, 4, 46, 4, 46, 76, 34, 76), LIGHT_BLUE));
                break;
            case 70: // thick plus, lavender
                g.getChildren().add(paint(new Polygon(22, 4, 58, 4, 58, 22, 76, 22, 76, 58, 58, 58,
                        58, 76, 22, 76, 22, 58, 4, 58, 4, 22, 22, 22), LAVENDER));
                break;
            case 71: { // double ring (two concentric circles), bronze
                for (double r : new double[]{34, 20}) {
                    Circle c = new Circle(40, 40, r);
                    c.setFill(Color.TRANSPARENT);
                    c.setStroke(BRONZE);
                    c.setStrokeWidth(5);
                    g.getChildren().add(c);
                }
                break;
            }
            case 72: { // filled half circle, gold
                Arc half = new Arc(40, 52, 36, 36, 0, 180);
                half.setType(ArcType.ROUND);
                g.getChildren().add(paint(half, GOLD));
                break;
            }
            case 73: { // quarter circle sector, indigo
                Arc quarter = new Arc(10, 70, 64, 64, 0, 90);
                quarter.setType(ArcType.ROUND);
                g.getChildren().add(paint(quarter, INDIGO));
                break;
            }
            case 74: // rectangular L shape, salmon pink
                g.getChildren().add(paint(new Polygon(14, 4, 38, 4, 38, 52, 70, 52, 70, 76, 14, 76), SALMON));
                break;
            case 75: // rectangular U shape, sage
                g.getChildren().add(paint(new Polygon(8, 6, 30, 6, 30, 54, 50, 54, 50, 6, 72, 6, 72, 76, 8, 76), SAGE));
                break;
            case 76: // rectangular T shape, cobalt
                g.getChildren().add(paint(new Polygon(6, 6, 74, 6, 74, 28, 52, 28, 52, 76, 28, 76, 28, 28, 6, 28), COBALT));
                break;
            case 77: // rectangular H shape, mustard
                g.getChildren().add(paint(new Polygon(8, 4, 28, 4, 28, 30, 52, 30, 52, 4, 72, 4,
                        72, 76, 52, 76, 52, 50, 28, 50, 28, 76, 8, 76), MUSTARD));
                break;
            case 78: { // hollow rectangular frame, magenta
                Shape frame = Shape.subtract(new Rectangle(6, 14, 68, 52), new Rectangle(20, 26, 40, 28));
                g.getChildren().add(paint(frame, MAGENTA));
                break;
            }
            case 79: { // hollow rhombus frame, turquoise
                Shape frame = Shape.subtract(new Polygon(40, 2, 76, 40, 40, 78, 4, 40),
                        new Polygon(40, 20, 60, 40, 40, 60, 20, 40));
                g.getChildren().add(paint(frame, TURQUOISE));
                break;
            }
            case 80: { // simple ladder with horizontal rungs, silver gray
                g.getChildren().addAll(
                        paint(new Rectangle(14, 4, 8, 72), SILVER),
                        paint(new Rectangle(58, 4, 8, 72), SILVER));
                for (int y : new int[]{12, 30, 48, 64}) {
                    g.getChildren().add(paint(new Rectangle(22, y, 36, 6), SILVER));
                }
                break;
            }
            case 81: { // horizontal broken zigzag, purple
                Polyline zig = new Polyline(4, 60, 18, 20, 34, 60, 50, 20, 66, 60, 76, 34);
                zig.setFill(null);
                zig.setStroke(PURPLE);
                zig.setStrokeWidth(8);
                zig.setStrokeLineJoin(StrokeLineJoin.MITER);
                g.getChildren().add(zig);
                break;
            }
            case 82: { // simple sine wave, cyan
                Polyline wave = new Polyline();
                for (int x = 4; x <= 76; x += 2) {
                    double t = (x - 4) / 72.0;
                    wave.getPoints().addAll((double) x, 40 + 20 * Math.sin(t * 4 * Math.PI));
                }
                wave.setFill(null);
                wave.setStroke(CYAN);
                wave.setStrokeWidth(7);
                g.getChildren().add(wave);
                break;
            }
            case 83: { // closed envelope, peach
                Polyline flap = new Polyline(6, 16, 40, 44, 74, 16);
                flap.setFill(null);
                flap.setStroke(OUTLINE);
                flap.setStrokeWidth(2);
                g.getChildren().addAll(paint(new Rectangle(6, 16, 68, 48), PEACH), flap);
                break;
            }
            case 84: // simple pavilion with a triangular roof, burgundy
                g.getChildren().addAll(
                        paint(new Rectangle(12, 36, 6, 40), BURGUNDY),
                        paint(new Rectangle(31, 36, 6, 40), BURGUNDY),
                        paint(new Rectangle(43, 36, 6, 40), BURGUNDY),
                        paint(new Rectangle(62, 36, 6, 40), BURGUNDY),
                        paint(new Polygon(4, 36, 40, 6, 76, 36), BURGUNDY));
                break;
            case 85: // thick straight arrow pointing right, gold
                g.getChildren().add(paint(new Polygon(4, 28, 46, 28, 46, 10, 76, 40, 46, 70, 46, 52, 4, 52), GOLD));
                break;
            case 86: { // open triangular fan, lilac
                Arc fan = new Arc(40, 74, 52, 52, 25, 130);
                fan.setType(ArcType.ROUND);
                g.getChildren().add(paint(fan, LILAC));
                for (int a : new int[]{58, 90, 122}) {
                    double r = Math.toRadians(a);
                    Line rib = new Line(40, 74, 40 + 52 * Math.cos(r), 74 - 52 * Math.sin(r));
                    rib.setStroke(OUTLINE);
                    g.getChildren().add(rib);
                }
                break;
            }
            case 87: // simple trapezoid cup, mint
                g.getChildren().addAll(
                        paint(new Polygon(10, 10, 70, 10, 58, 74, 22, 74), MINT),
                        paint(new Rectangle(6, 6, 68, 8), MINT));
                break;
            case 88: { // simple 2D cube with inner depth lines, light blue
                Rectangle back = paint(new Rectangle(24, 8, 46, 46), LIGHT_BLUE);
                Rectangle front = paint(new Rectangle(8, 24, 46, 46), LIGHT_BLUE);
                g.getChildren().add(back);
                for (double[] l : new double[][]{{8, 24, 24, 8}, {54, 24, 70, 8}, {54, 70, 70, 54}}) {
                    Line depth = new Line(l[0], l[1], l[2], l[3]);
                    depth.setStroke(OUTLINE);
                    depth.setStrokeWidth(1.5);
                    g.getChildren().add(depth);
                }
                g.getChildren().add(front);
                break;
            }
            case 89: // 2D triangular pyramid, amber
                g.getChildren().addAll(
                        paint(new Polygon(40, 4, 76, 70, 4, 70), AMBER),
                        paint(new Polygon(40, 4, 54, 70, 76, 70), AMBER.darker()));
                break;
            case 90: // horizontal cylinder, fuchsia
                g.getChildren().addAll(
                        paint(new Ellipse(14, 40, 9, 18), FUCHSIA),
                        paint(new Rectangle(14, 22, 52, 36), FUCHSIA),
                        paint(new Ellipse(66, 40, 9, 18), FUCHSIA.brighter()));
                break;
            case 91: // diagonal rectangular ribbon, indigo
                g.getChildren().add(paint(rotPoly(-35, 40, 40, 8, 30, 72, 30, 72, 50, 8, 50), INDIGO));
                break;
            case 92: { // rectangle divided into four equal squares, turquoise
                g.getChildren().addAll(
                        paint(new Rectangle(6, 6, 34, 34), TURQUOISE),
                        paint(new Rectangle(40, 6, 34, 34), TURQUOISE),
                        paint(new Rectangle(6, 40, 34, 34), TURQUOISE),
                        paint(new Rectangle(40, 40, 34, 34), TURQUOISE));
                break;
            }
            case 93: { // circle divided into two vertical halves, bronze
                Line divider = new Line(40, 4, 40, 76);
                divider.setStroke(OUTLINE);
                divider.setStrokeWidth(2);
                g.getChildren().addAll(paint(new Circle(40, 40, 36), BRONZE), divider);
                break;
            }
            case 94: { // circle divided into quarters, lavender
                Line v = new Line(40, 4, 40, 76);
                Line h = new Line(4, 40, 76, 40);
                for (Line l : new Line[]{v, h}) {
                    l.setStroke(OUTLINE);
                    l.setStrokeWidth(2);
                }
                g.getChildren().addAll(paint(new Circle(40, 40, 36), LAVENDER), v, h);
                break;
            }
            case 95: // four-pointed star, gold
                g.getChildren().add(paint(star(4, 40, 40, 38, 12, -90), GOLD));
                break;
            case 96: // six-pointed star, cobalt
                g.getChildren().add(paint(star(6, 40, 40, 38, 20, -90), COBALT));
                break;
            case 97: // double parallel bar, mint
                g.getChildren().addAll(
                        paint(new Rectangle(6, 18, 68, 15), MINT),
                        paint(new Rectangle(6, 47, 68, 15), MINT));
                break;
            case 98: { // nested double triangle, peach
                Polygon inner = new Polygon(40, 30, 58, 62, 22, 62);
                inner.setFill(null);
                inner.setStroke(OUTLINE);
                inner.setStrokeWidth(2.5);
                g.getChildren().addAll(paint(new Polygon(40, 4, 76, 70, 4, 70), PEACH), inner);
                break;
            }
            case 99: { // square rotated by 45 degrees (diamond frame), burgundy
                Shape frame = Shape.subtract(new Polygon(40, 2, 78, 40, 40, 78, 2, 40),
                        new Polygon(40, 16, 64, 40, 40, 64, 16, 40));
                g.getChildren().add(paint(frame, BURGUNDY));
                break;
            }
            case 100: // large check mark, purple
                g.getChildren().add(paint(new Polygon(6, 42, 18, 30, 32, 44, 62, 10, 74, 22, 32, 70), PURPLE));
                break;
        }
        return g;
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Sets the fill color and a thin dark outline. */
    private static <T extends Shape> T paint(T shape, Color fill) {
        shape.setFill(fill);
        shape.setStroke(OUTLINE);
        shape.setStrokeWidth(1.2);
        return shape;
    }

    /** Rounded rectangle. */
    private static Rectangle roundRect(double x, double y, double w, double h, double arc) {
        Rectangle r = new Rectangle(x, y, w, h);
        r.setArcWidth(arc);
        r.setArcHeight(arc);
        return r;
    }

    /** Polygon rotated by 'deg' degrees around (cx, cy). Points are x1,y1,x2,y2,... */
    private static Polygon rotPoly(double deg, double cx, double cy, double... p) {
        double a = Math.toRadians(deg);
        double c = Math.cos(a), s = Math.sin(a);
        double[] q = new double[p.length];
        for (int i = 0; i < p.length; i += 2) {
            double dx = p[i] - cx, dy = p[i + 1] - cy;
            q[i] = cx + dx * c - dy * s;
            q[i + 1] = cy + dx * s + dy * c;
        }
        return new Polygon(q);
    }

    /** Regular polygon with 'n' sides, centered at (cx, cy), first vertex at 'startDeg'. */
    private static Polygon regularPolygon(int n, double cx, double cy, double radius, double startDeg) {
        double[] pts = new double[2 * n];
        for (int i = 0; i < n; i++) {
            double a = Math.toRadians(startDeg + i * 360.0 / n);
            pts[2 * i] = cx + radius * Math.cos(a);
            pts[2 * i + 1] = cy + radius * Math.sin(a);
        }
        return new Polygon(pts);
    }

    /** Star with 'tips' points, alternating between the outer and inner radius. */
    private static Polygon star(int tips, double cx, double cy, double outer, double inner, double startDeg) {
        double[] pts = new double[4 * tips];
        for (int i = 0; i < 2 * tips; i++) {
            double r = (i % 2 == 0) ? outer : inner;
            double a = Math.toRadians(startDeg + i * 180.0 / tips);
            pts[2 * i] = cx + r * Math.cos(a);
            pts[2 * i + 1] = cy + r * Math.sin(a);
        }
        return new Polygon(pts);
    }

    /** A leaf made of two quadratic curves: {startX, startY, ctrl1X, ctrl1Y, endX, endY, ctrl2X, ctrl2Y}. */
    private static Path leaf(double[] v) {
        return new Path(
                new MoveTo(v[0], v[1]),
                new QuadCurveTo(v[2], v[3], v[4], v[5]),
                new QuadCurveTo(v[6], v[7], v[0], v[1]),
                new ClosePath());
    }
}