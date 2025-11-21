package simulador;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;

import java.util.ArrayList;

public class Simulador extends Application {

    public static Canvas canvas;
    public static Scene escena;
    public static Pane root;

    public static int negros = 0;
    public static int azules = 0;
    public static int purpuras = 0;
    public static int amarillo = 0;
    public static int naranja = 0;

    public static ArrayList<Animal> animales = new ArrayList<>();

    @Override
    public void start(Stage stage) {

        canvas = new Canvas(800, 400);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        root = new Pane(canvas);
        escena = new Scene(root);

        gc.setFill(Color.GREEN);
        gc.fillRect(0, 0, 800, 400);

        int cant = (int) (Math.random() * 16 + 15);
        crearAnimales(cant);

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.millis(16), e -> {
                    gc.setFill(Color.GREEN);
                    gc.fillRect(0, 0, 800, 400);
                    pintarAnimales(gc);
                }));

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        stage.setScene(escena);
        stage.show();
    }

    public void crearAnimales(int cantidad) {
        for (int i = 0; i < cantidad; i++) {

            int x = (int) (Math.random() * 790);
            int y = (int) (Math.random() * 390);
            Color color = elegirColorAnimal();

            double vel;
            if (color == Color.BLACK)
                vel = 3;
            else if (color == Color.ORANGE)
                vel = 2.5;
            else if (color == Color.YELLOW)
                vel = 2;
            else
                vel = 1.3;

            Animal a = new Animal(x, y, color, vel);
            animales.add(a);
        }

        System.out.println("Negros= " + negros);
        System.out.println("Azules=" + azules);
        System.out.println("Naranjas=" + naranja);
        System.out.println("Amarillos=" + amarillo);
        System.out.println("Morados=" + purpuras);
    }

    public static Color elegirColorAnimal() {
        int a = (int) (Math.random() * 5);
        switch (a) {
            case 1:
                naranja++;
                return Color.ORANGE;
            case 2:
                purpuras++;
                return Color.PURPLE;
            case 3:
                amarillo++;
                return Color.YELLOW;
            case 4:
                negros++;
                return Color.BLACK;
            default:
                azules++;
                return Color.BLUE;
        }
    }

    public static void pintarAnimales(GraphicsContext gc) {
        for (Animal a : animales) {
            if (!a.vivo)
                continue; // no se pinta ni mueve

            gc.setFill(a.color);
            gc.fillOval(a.x, a.y, 10, 10);

            a.brain.decidir(a);

            if (a.x >= 800)
                a.x = 0;
            if (a.x < 0)
                a.x = 799;

            if (a.y >= 400)
                a.y = 0;
            if (a.y < 0)
                a.y = 399;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
