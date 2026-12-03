import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class ShapePicker {

    private static final int TOTAL_SHAPES = 60;
    private static final int PICK_COUNT = 55;
    private static final Color OUTLINE = Color.web("#333333");

    /**
     * Shows the selection window, waits until the user picks 55 shapes,
     * and returns an array (size 55) with the unique IDs of the chosen shapes.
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

        Label title = new Label("Choose 55 shapes from the following 60 shapes by clicking on the desired shapes");
        title.setFont(Font.font(16));
        title.setWrapText(true);

        Label counter = new Label("Selected: 0 / " + PICK_COUNT);

        List<Integer> chosen = new ArrayList<>();

        TilePane grid = new TilePane(8, 8);
        grid.setPrefColumns(10);
        grid.setAlignment(Pos.CENTER);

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

        VBox root = new VBox(12, title, grid, counter);
        root.setPadding(new Insets(15));
        root.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(root));
        stage.showAndWait();                                  // blocks until the window is closed

        // Window closed after 55 picks -> show the processing message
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
    private static Node createShape(int id) {
        return (id <= 30) ? createShapeA(id) : createShapeB(id);
    }

    // ---------------------------- shapes 1-30 -------------------------
    private static Node createShapeA(int id) {
        Group g = new Group();
        switch (id) {
            case 1: { // rectangle: half yellow, half red
                g.getChildren().addAll(
                        paint(new Rectangle(5, 20, 35, 40), Color.YELLOW),
                        paint(new Rectangle(40, 20, 35, 40), Color.RED));
                break;
            }
            case 2: // lightning bolt, yellow
                g.getChildren().add(paint(new Polygon(45, 0, 15, 45, 35, 45, 25, 80, 62, 30, 42, 30, 58, 0), Color.YELLOW));
                break;
            case 3: { // blue star
                double[] pts = new double[20];
                for (int i = 0; i < 10; i++) {
                    double r = (i % 2 == 0) ? 38 : 16;
                    double a = Math.toRadians(-90 + i * 36);
                    pts[2 * i] = 40 + r * Math.cos(a);
                    pts[2 * i + 1] = 42 + r * Math.sin(a);
                }
                g.getChildren().add(paint(new Polygon(pts), Color.BLUE));
                break;
            }
            case 4: { // green circle with blue dots
                g.getChildren().add(paint(new Circle(40, 40, 35), Color.GREEN));
                double[][] dots = {{28, 28}, {52, 28}, {40, 42}, {26, 54}, {54, 54}};
                for (double[] d : dots) {
                    g.getChildren().add(new Circle(d[0], d[1], 5, Color.BLUE));
                }
                break;
            }
            case 5: // red diamond
                g.getChildren().add(paint(new Polygon(40, 2, 75, 40, 40, 78, 5, 40), Color.RED));
                break;
            case 6: // left arrow, yellow
                g.getChildren().add(paint(new Polygon(2, 40, 32, 10, 32, 28, 76, 28, 76, 52, 32, 52, 32, 70), Color.YELLOW));
                break;
            case 7: // right arrow, red
                g.getChildren().add(paint(new Polygon(78, 40, 48, 10, 48, 28, 4, 28, 4, 52, 48, 52, 48, 70), Color.RED));
                break;
            case 8: // down arrow, blue
                g.getChildren().add(paint(new Polygon(40, 78, 10, 48, 28, 48, 28, 4, 52, 4, 52, 48, 70, 48), Color.BLUE));
                break;
            case 9: // up arrow, green
                g.getChildren().add(paint(new Polygon(40, 2, 10, 32, 28, 32, 28, 76, 52, 76, 52, 32, 70, 32), Color.GREEN));
                break;
            case 10: { // water drop, blue
                Shape drop = Shape.union(new Polygon(40, 2, 20, 48, 60, 48), new Circle(40, 54, 21));
                g.getChildren().add(paint(drop, Color.BLUE));
                break;
            }
            case 11: { // crescent, yellow
                Shape moon = Shape.subtract(new Circle(40, 40, 36), new Circle(54, 34, 30));
                g.getChildren().add(paint(moon, Color.YELLOW));
                break;
            }
            case 12: { // cloud, blue
                Shape cloud = new Rectangle(15, 42, 52, 20);
                cloud = Shape.union(cloud, new Circle(25, 45, 16));
                cloud = Shape.union(cloud, new Circle(42, 33, 20));
                cloud = Shape.union(cloud, new Circle(58, 46, 15));
                g.getChildren().add(paint(cloud, Color.BLUE));
                break;
            }
            case 13: { // leaf, green
                Path leaf = new Path(
                        new MoveTo(8, 72),
                        new QuadCurveTo(8, 8, 72, 8),
                        new QuadCurveTo(72, 72, 8, 72),
                        new ClosePath());
                paint(leaf, Color.GREEN);
                Line vein = new Line(10, 70, 55, 25);
                vein.setStroke(OUTLINE);
                g.getChildren().addAll(leaf, vein);
                break;
            }
            case 14: { // cone, green
                Shape cone = Shape.union(new Polygon(40, 4, 72, 70, 8, 70), new Ellipse(40, 70, 32, 9));
                g.getChildren().add(paint(cone, Color.GREEN));
                break;
            }
            case 15: { // simple smiley, yellow
                Arc mouth = new Arc(40, 44, 20, 16, 200, 140);
                mouth.setType(ArcType.OPEN);
                mouth.setFill(null);
                mouth.setStroke(Color.BLACK);
                mouth.setStrokeWidth(3);
                g.getChildren().addAll(
                        paint(new Circle(40, 40, 36), Color.YELLOW),
                        new Circle(28, 30, 4, Color.BLACK),
                        new Circle(52, 30, 4, Color.BLACK),
                        mouth);
                break;
            }
            case 16: { // sun, red
                for (int i = 0; i < 8; i++) {
                    double a = Math.toRadians(i * 45);
                    Line ray = new Line(40 + 24 * Math.cos(a), 40 + 24 * Math.sin(a),
                            40 + 38 * Math.cos(a), 40 + 38 * Math.sin(a));
                    ray.setStroke(Color.RED);
                    ray.setStrokeWidth(4);
                    g.getChildren().add(ray);
                }
                g.getChildren().add(paint(new Circle(40, 40, 18), Color.RED));
                break;
            }
            case 17: { // hollow circle, green
                Circle c = new Circle(40, 40, 33);
                c.setFill(Color.TRANSPARENT);
                c.setStroke(Color.GREEN);
                c.setStrokeWidth(6);
                g.getChildren().add(c);
                break;
            }
            case 18: // right triangle, blue
                g.getChildren().add(paint(new Polygon(10, 8, 10, 72, 74, 72), Color.BLUE));
                break;
            case 19: // stairs, green
                g.getChildren().add(paint(new Polygon(4, 76, 4, 58, 22, 58, 22, 40, 40, 40, 40, 22, 58, 22, 58, 4, 76, 4, 76, 76), Color.GREEN));
                break;
            case 20: { // arch / rainbow, red
                Arc arc = new Arc(40, 62, 32, 32, 0, 180);
                arc.setType(ArcType.OPEN);
                arc.setFill(null);
                arc.setStroke(Color.RED);
                arc.setStrokeWidth(9);
                g.getChildren().add(arc);
                break;
            }
            case 21: // ellipse, green
                g.getChildren().add(paint(new Ellipse(40, 40, 37, 23), Color.GREEN));
                break;
            case 22: { // rounded rectangle with four colored quarters
                Group quarters = new Group(
                        new Rectangle(5, 15, 35, 25) {{ setFill(Color.BLUE); }},
                        new Rectangle(40, 15, 35, 25) {{ setFill(Color.YELLOW); }},
                        new Rectangle(5, 40, 35, 25) {{ setFill(Color.RED); }},
                        new Rectangle(40, 40, 35, 25) {{ setFill(Color.GREEN); }});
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
            case 23: // trapezoid, blue
                g.getChildren().add(paint(new Polygon(22, 15, 58, 15, 76, 65, 4, 65), Color.BLUE));
                break;
            case 24: { // pizza slice, red
                Circle p1 = new Circle(32, 28, 5, Color.DARKRED);
                Circle p2 = new Circle(48, 28, 5, Color.DARKRED);
                Circle p3 = new Circle(40, 46, 5, Color.DARKRED);
                g.getChildren().addAll(paint(new Polygon(40, 78, 6, 14, 74, 14), Color.RED), p1, p2, p3);
                break;
            }
            case 25: // parallelogram, yellow
                g.getChildren().add(paint(new Polygon(22, 15, 76, 15, 58, 65, 4, 65), Color.YELLOW));
                break;
            case 26: { // hourglass, yellow
                g.getChildren().addAll(
                        paint(new Polygon(14, 8, 66, 8, 40, 40), Color.YELLOW),
                        paint(new Polygon(40, 40, 14, 72, 66, 72), Color.YELLOW),
                        paint(new Rectangle(10, 3, 60, 6), Color.YELLOW),
                        paint(new Rectangle(10, 71, 60, 6), Color.YELLOW));
                break;
            }
            case 27: // house, yellow with red roof
                g.getChildren().addAll(
                        paint(new Rectangle(15, 36, 50, 40), Color.YELLOW),
                        paint(new Polygon(4, 38, 40, 4, 76, 38), Color.RED));
                break;
            case 28: { // warning sign, green with red exclamation mark
                g.getChildren().addAll(
                        paint(new Polygon(40, 4, 77, 72, 3, 72), Color.GREEN),
                        new Rectangle(37, 26, 6, 26) {{ setFill(Color.RED); }},
                        new Circle(40, 61, 4, Color.RED));
                break;
            }
            case 29: { // vase, blue
                Path vase = new Path(
                        new MoveTo(30, 4), new LineTo(50, 4), new LineTo(50, 18),
                        new CubicCurveTo(78, 34, 72, 68, 56, 76),
                        new LineTo(24, 76),
                        new CubicCurveTo(8, 68, 2, 34, 30, 18),
                        new ClosePath());
                g.getChildren().add(paint(vase, Color.BLUE));
                break;
            }
            case 30: { // medal, red
                Circle inner = new Circle(40, 56, 13);
                inner.setFill(Color.TRANSPARENT);
                inner.setStroke(Color.WHITE);
                inner.setStrokeWidth(2);
                g.getChildren().addAll(
                        paint(new Polygon(20, 2, 38, 2, 48, 36, 30, 36), Color.RED),
                        paint(new Polygon(42, 2, 60, 2, 50, 36, 32, 36), Color.RED),
                        paint(new Circle(40, 56, 20), Color.RED),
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
            case 31: // isometric cube, blue (three shades)
                g.getChildren().addAll(
                        paint(new Polygon(40, 4, 72, 21, 40, 38, 8, 21), Color.DODGERBLUE),
                        paint(new Polygon(8, 21, 40, 38, 40, 76, 8, 59), Color.BLUE),
                        paint(new Polygon(40, 38, 72, 21, 72, 59, 40, 76), Color.DARKBLUE));
                break;
            case 32: { // gear, green
                Shape gear = new Circle(40, 40, 25);
                for (int i = 0; i < 8; i++) {
                    gear = Shape.union(gear, rotPoly(i * 45, 40, 40, 33, 5, 47, 5, 45, 20, 35, 20));
                }
                gear = Shape.subtract(gear, new Circle(40, 40, 9));
                g.getChildren().add(paint(gear, Color.GREEN));
                break;
            }
            case 33: { // kaleidoscope: slices in blue, red, yellow, green
                Color[] cols = {Color.BLUE, Color.RED, Color.YELLOW, Color.GREEN};
                for (int i = 0; i < 8; i++) {
                    Arc slice = new Arc(40, 40, 36, 36, i * 45, 45);
                    slice.setType(ArcType.ROUND);
                    g.getChildren().add(paint(slice, cols[i % 4]));
                }
                break;
            }
            case 34: { // seashell, red
                Arc shell = new Arc(40, 70, 36, 58, 0, 180);
                shell.setType(ArcType.ROUND);
                g.getChildren().add(paint(shell, Color.RED));
                for (int a = 25; a <= 155; a += 26) {
                    double r = Math.toRadians(a);
                    Line ridge = new Line(40, 70, 40 + 36 * Math.cos(r), 70 - 58 * Math.sin(r));
                    ridge.setStroke(Color.DARKRED);
                    g.getChildren().add(ridge);
                }
                g.getChildren().add(paint(new Rectangle(30, 70, 20, 7), Color.RED));
                break;
            }
            case 35: { // key, yellow
                Shape key = Shape.subtract(new Circle(20, 40, 15), new Circle(20, 40, 6));
                key = Shape.union(key, new Rectangle(33, 36, 42, 8));
                key = Shape.union(key, new Rectangle(58, 44, 6, 11));
                key = Shape.union(key, new Rectangle(68, 44, 6, 8));
                g.getChildren().add(paint(key, Color.YELLOW));
                break;
            }
            case 36: { // boomerang, blue
                Path b = new Path(
                        new MoveTo(6, 66),
                        new QuadCurveTo(8, 12, 74, 12),
                        new LineTo(70, 30),
                        new QuadCurveTo(34, 32, 26, 68),
                        new ClosePath());
                g.getChildren().add(paint(b, Color.BLUE));
                break;
            }
            case 37: { // twisted square ring, red (two interlaced square outlines)
                Rectangle r1 = new Rectangle(16, 16, 48, 48);
                Rectangle r2 = new Rectangle(18, 18, 44, 44);
                r2.setRotate(45);
                for (Rectangle r : new Rectangle[]{r1, r2}) {
                    r.setFill(Color.TRANSPARENT);
                    r.setStroke(Color.RED);
                    r.setStrokeWidth(6);
                }
                g.getChildren().addAll(r1, r2);
                break;
            }
            case 38: { // infinity symbol, blue
                Polyline inf = new Polyline();
                for (int i = 0; i <= 120; i++) {
                    double t = 2 * Math.PI * i / 120;
                    double d = 1 + Math.sin(t) * Math.sin(t);
                    inf.getPoints().addAll(40 + 36 * Math.cos(t) / d,
                            40 + 36 * Math.sin(t) * Math.cos(t) / d * 1.6);
                }
                inf.setFill(null);
                inf.setStroke(Color.BLUE);
                inf.setStrokeWidth(7);
                g.getChildren().add(inf);
                break;
            }
            case 39: // dreidel (spinning top), yellow
                g.getChildren().addAll(
                        paint(new Rectangle(37, 3, 6, 15), Color.YELLOW),
                        paint(new Rectangle(18, 18, 44, 28), Color.YELLOW),
                        paint(new Polygon(18, 46, 62, 46, 40, 77), Color.YELLOW));
                break;
            case 40: // double-headed arrow, green
                g.getChildren().add(paint(new Polygon(2, 40, 24, 18, 24, 32, 56, 32, 56, 18, 78, 40, 56, 62, 56, 48, 24, 48, 24, 62), Color.GREEN));
                break;
            case 41: { // trophy, red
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
                    h.setStroke(Color.RED);
                    h.setStrokeWidth(4);
                }
                g.getChildren().addAll(h1, h2, paint(cup, Color.RED),
                        paint(new Rectangle(36, 48, 8, 16), Color.RED),
                        paint(new Rectangle(24, 64, 32, 9), Color.RED));
                break;
            }
            case 42: { // power symbol, red
                Arc ring = new Arc(40, 44, 26, 26, 120, 300);
                ring.setType(ArcType.OPEN);
                ring.setFill(null);
                ring.setStroke(Color.RED);
                ring.setStrokeWidth(7);
                ring.setStrokeLineCap(StrokeLineCap.ROUND);
                Line bar = new Line(40, 6, 40, 42);
                bar.setStroke(Color.RED);
                bar.setStrokeWidth(7);
                bar.setStrokeLineCap(StrokeLineCap.ROUND);
                g.getChildren().addAll(ring, bar);
                break;
            }
            case 43: // square with cut corners, green
                g.getChildren().add(paint(new Polygon(22, 4, 58, 4, 76, 22, 76, 58, 58, 76, 22, 76, 4, 58, 4, 22), Color.GREEN));
                break;
            case 44: { // palm tree, green
                Path l1 = leaf(new double[]{40, 28, 20, 0, 2, 26, 22, 14});
                Path l2 = leaf(new double[]{40, 28, 60, 0, 78, 26, 58, 14});
                Path l3 = leaf(new double[]{40, 28, 22, 22, 6, 50, 26, 36});
                Path l4 = leaf(new double[]{40, 28, 58, 22, 74, 50, 54, 36});
                Path l5 = leaf(new double[]{40, 28, 32, 10, 40, 1, 48, 10});
                g.getChildren().addAll(
                        paint(new Polygon(37, 76, 43, 76, 43, 28, 37, 28), Color.DARKGREEN),
                        paint(l1, Color.GREEN), paint(l2, Color.GREEN),
                        paint(l3, Color.GREEN), paint(l4, Color.GREEN),
                        paint(l5, Color.GREEN));
                break;
            }
            case 45: { // simple cactus, green
                Shape c = roundRect(30, 6, 20, 70, 20);
                c = Shape.union(c, roundRect(12, 24, 10, 28, 10));
                c = Shape.union(c, roundRect(12, 42, 24, 10, 8));
                c = Shape.union(c, roundRect(58, 16, 10, 28, 10));
                c = Shape.union(c, roundRect(44, 34, 24, 10, 8));
                g.getChildren().add(paint(c, Color.GREEN));
                break;
            }
            case 46: // sailboat, yellow
                g.getChildren().addAll(
                        paint(new Polygon(8, 58, 72, 58, 60, 73, 20, 73), Color.YELLOW),
                        paint(new Rectangle(38, 6, 3, 52), Color.YELLOW),
                        paint(new Polygon(42, 8, 42, 54, 70, 54), Color.YELLOW),
                        paint(new Polygon(36, 18, 36, 54, 12, 54), Color.YELLOW));
                break;
            case 47: { // anchor, blue
                Circle ring = new Circle(40, 12, 7);
                ring.setFill(Color.TRANSPARENT);
                ring.setStroke(Color.BLUE);
                ring.setStrokeWidth(4);
                Arc hook = new Arc(40, 48, 30, 24, 180, 180);
                hook.setType(ArcType.OPEN);
                hook.setFill(null);
                hook.setStroke(Color.BLUE);
                hook.setStrokeWidth(6);
                g.getChildren().addAll(ring, hook,
                        paint(new Rectangle(37, 19, 6, 53), Color.BLUE),
                        paint(new Rectangle(26, 28, 28, 6), Color.BLUE),
                        paint(new Polygon(2, 48, 16, 46, 8, 58), Color.BLUE),
                        paint(new Polygon(78, 48, 64, 46, 72, 58), Color.BLUE));
                break;
            }
            case 48: { // padlock, red
                Arc shackle = new Arc(40, 34, 16, 20, 0, 180);
                shackle.setType(ArcType.OPEN);
                shackle.setFill(null);
                shackle.setStroke(Color.RED);
                shackle.setStrokeWidth(7);
                Rectangle body = new Rectangle(15, 34, 50, 40);
                body.setArcWidth(10);
                body.setArcHeight(10);
                g.getChildren().addAll(shackle, paint(body, Color.RED),
                        new Circle(40, 50, 5, Color.BLACK),
                        new Rectangle(38, 52, 4, 12) {{ setFill(Color.BLACK); }});
                break;
            }
            case 49: { // bell, green
                Path bell = new Path(
                        new MoveTo(40, 6),
                        new CubicCurveTo(16, 6, 22, 40, 12, 56),
                        new LineTo(68, 56),
                        new CubicCurveTo(58, 40, 64, 6, 40, 6),
                        new ClosePath());
                g.getChildren().addAll(paint(bell, Color.GREEN),
                        paint(roundRect(8, 56, 64, 7, 6), Color.GREEN),
                        paint(new Circle(40, 69, 6), Color.GREEN));
                break;
            }
            case 50: { // clock, yellow face with two green hands
                Line h1 = new Line(40, 40, 40, 14);
                Line h2 = new Line(40, 40, 58, 50);
                for (Line h : new Line[]{h1, h2}) {
                    h.setStroke(Color.GREEN);
                    h.setStrokeWidth(4);
                    h.setStrokeLineCap(StrokeLineCap.ROUND);
                }
                g.getChildren().addAll(paint(new Circle(40, 40, 36), Color.YELLOW), h1, h2,
                        new Circle(40, 40, 3, Color.GREEN));
                break;
            }
            case 51: { // hot air balloon: yellow balloon, blue basket
                Line r1 = new Line(22, 46, 34, 62);
                Line r2 = new Line(58, 46, 46, 62);
                r1.setStroke(OUTLINE);
                r2.setStroke(OUTLINE);
                g.getChildren().addAll(r1, r2,
                        paint(new Ellipse(40, 27, 26, 28), Color.YELLOW),
                        paint(new Rectangle(31, 62, 18, 14), Color.BLUE));
                break;
            }
            case 52: { // wrench, blue
                Shape head = Shape.subtract(new Circle(40, 16, 16), new Rectangle(34, 0, 12, 17));
                Shape wrench = Shape.union(head, roundRect(35, 28, 10, 48, 6));
                paint(wrench, Color.BLUE);
                wrench.setRotate(45);
                g.getChildren().add(wrench);
                break;
            }
            case 53: { // horseshoe magnet, red
                Arc top = new Arc(40, 34, 22, 22, 0, 180);
                top.setType(ArcType.OPEN);
                top.setFill(null);
                top.setStroke(Color.RED);
                top.setStrokeWidth(14);
                g.getChildren().addAll(top,
                        paint(new Rectangle(11, 34, 14, 26), Color.RED),
                        paint(new Rectangle(55, 34, 14, 26), Color.RED),
                        paint(new Rectangle(11, 60, 14, 12), Color.LIGHTGRAY),
                        paint(new Rectangle(55, 60, 14, 12), Color.LIGHTGRAY));
                break;
            }
            case 54: { // geometric eye, red
                Shape almond = Shape.intersect(new Circle(40, 70, 50), new Circle(40, 10, 50));
                g.getChildren().addAll(paint(almond, Color.RED),
                        paint(new Circle(40, 40, 12), Color.WHITE),
                        new Circle(40, 40, 5, Color.BLACK));
                break;
            }
            case 55: { // pencil: yellow body, blue tip
                Group pencil = new Group(
                        paint(new Rectangle(28, 4, 24, 52), Color.YELLOW),
                        paint(new Polygon(28, 56, 52, 56, 40, 78), Color.BLUE));
                pencil.setRotate(35);
                g.getChildren().add(pencil);
                break;
            }
            case 56: { // interlocked double rhombus, green
                Polygon d1 = paint(new Polygon(28, 6, 54, 40, 28, 74, 2, 40), Color.GREEN);
                Polygon d2 = paint(new Polygon(52, 6, 78, 40, 52, 74, 26, 40), Color.GREEN);
                d1.setOpacity(0.75);
                d2.setOpacity(0.75);
                g.getChildren().addAll(d1, d2);
                break;
            }
            case 57: { // curved pipe, blue
                Path outer = new Path(new MoveTo(22, 74), new LineTo(22, 50),
                        new QuadCurveTo(22, 20, 52, 20), new LineTo(74, 20));
                Path inner = new Path(new MoveTo(22, 74), new LineTo(22, 50),
                        new QuadCurveTo(22, 20, 52, 20), new LineTo(74, 20));
                for (Path p : new Path[]{outer, inner}) {
                    p.setFill(null);
                }
                outer.setStroke(OUTLINE);
                outer.setStrokeWidth(18);
                inner.setStroke(Color.BLUE);
                inner.setStrokeWidth(14);
                g.getChildren().addAll(outer, inner,
                        paint(new Rectangle(10, 70, 24, 7), Color.BLUE),
                        paint(new Rectangle(70, 8, 7, 24), Color.BLUE));
                break;
            }
            case 58: { // jagged star rosette, red
                int points = 16;
                double[] pts = new double[points * 4];
                for (int i = 0; i < points * 2; i++) {
                    double r = (i % 2 == 0) ? 38 : 27;
                    double a = Math.toRadians(-90 + i * (180.0 / points));
                    pts[2 * i] = 40 + r * Math.cos(a);
                    pts[2 * i + 1] = 40 + r * Math.sin(a);
                }
                g.getChildren().add(paint(new Polygon(pts), Color.RED));
                break;
            }
            case 59: // ice cream cone: yellow cone, red scoop
                g.getChildren().addAll(
                        paint(new Polygon(22, 38, 58, 38, 40, 78), Color.YELLOW),
                        paint(new Circle(40, 28, 20), Color.RED));
                break;
            case 60: // T-shirt, blue
                g.getChildren().add(paint(new Polygon(24, 6, 33, 6, 40, 14, 47, 6, 56, 6, 76, 22, 67, 34, 58, 28, 58, 74, 22, 74, 22, 28, 13, 34, 4, 22), Color.BLUE));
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

    /** A leaf made of two quadratic curves: {startX, startY, ctrl1X, ctrl1Y, endX, endY, ctrl2X, ctrl2Y}. */
    private static Path leaf(double[] v) {
        return new Path(
                new MoveTo(v[0], v[1]),
                new QuadCurveTo(v[2], v[3], v[4], v[5]),
                new QuadCurveTo(v[6], v[7], v[0], v[1]),
                new ClosePath());
    }

    // ------------------------------------------------------------------
    // Example usage
    // ------------------------------------------------------------------
    public static void main(String[] args) {
        int[] picked = chooseShapes();
        // use 'picked' here
    }
}