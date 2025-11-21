package simulador;

import javafx.scene.paint.Color;

public class Animal {

    public int x, y;
    public double velX, velY;
    public Color color;
    public boolean quieto;
    public int tiempoQuieto;
    public int tiempoMovimiento;
    public Animal objetivo = null;
    public Pensador brain;
    public boolean vivo = true;
    public int perseguidores = 0;

    public Animal(int x, int y, Color color, double vel) {
        this.x = x;
        this.y = y;
        this.color = color;

        this.velX = Math.random() < 0.5 ? vel : -vel;
        this.velY = Math.random() < 0.5 ? vel : -vel;

        quieto = true;
        tiempoQuieto = (int) (Math.random() * 120 + 60);

        brain = new Pensador();
    }
}
