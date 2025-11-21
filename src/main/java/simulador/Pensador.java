package simulador;

import javafx.scene.paint.Color;

public class Pensador {

    private static final double VEL_MAX = 3.5;

    public void decidir(Animal animal) {

        if (!animal.vivo)
            return;

        boolean protegido = false;
        int aliadosMorados = 0;

        if (animal.color == Color.PURPLE) {

            for (Animal otro : Simulador.animales) {
                if (!otro.vivo || otro == animal)
                    continue;
                if (otro.color != Color.PURPLE)
                    continue;

                double dist = dist(animal, otro);
                if (dist < 40)
                    aliadosMorados++;
            }

            if (aliadosMorados >= 2)
                protegido = true;
        }

        if (animal.color == Color.BLACK) {

            for (Animal otro : Simulador.animales) {
                if (!otro.vivo || otro == animal)
                    continue;

                double d = dist(animal, otro);

                if (d < 10) {

                    if (otro.color == Color.ORANGE) {
                        animal.vivo = false;
                        otro.vivo = false;
                        return;
                    }

                    if (otro.color == Color.PURPLE) {
                        boolean p = estaProtegido(otro);
                        if (!p)
                            otro.vivo = false;
                        continue;
                    }

                    if (otro.color != Color.BLACK)
                        otro.vivo = false;
                }
            }
        }

        if (animal.color == Color.PURPLE) {
            juntarMorados(animal);
        }

        if (animal.color == Color.YELLOW) {
            huirDeNegros(animal, 0.35);
        }

        if (animal.color == Color.ORANGE) {
            huirDeNegros(animal, 0.2);
        }

        if (animal.color == Color.BLUE) {
            agruparse(animal);
            huirDeNegros(animal, 0.15);
        }

        if (animal.color == Color.BLACK && animal.vivo) {

            if (animal.objetivo != null && !animal.objetivo.vivo) {
                animal.objetivo = null;
            }

            if (animal.objetivo == null) {

                Animal mejor = null;
                double mejorValor = Double.MAX_VALUE;

                for (Animal otro : Simulador.animales) {

                    if (!otro.vivo || otro == animal)
                        continue;
                    if (otro.color == Color.BLACK)
                        continue;

                    if (otro.color == Color.PURPLE && estaProtegido(otro))
                        continue;

                    double d = dist(animal, otro);
                    double ruido = 0.8 + Math.random() * 0.4;

                    double valor = d * ruido + otro.perseguidores * 60;

                    if (valor < mejorValor) {
                        mejorValor = valor;
                        mejor = otro;
                    }
                }

                if (mejor != null) {
                    mejor.perseguidores++;
                    animal.objetivo = mejor;
                }
            }
        }

        if (animal.color == Color.BLACK && animal.objetivo != null) {

            Animal t = animal.objetivo;

            if (!t.vivo) {
                animal.objetivo = null;
            } else {

                double dx = t.x - animal.x;
                double dy = t.y - animal.y;
                double d = Math.sqrt(dx * dx + dy * dy);

                if (d > 1) {
                    animal.velX += (dx / d) * 0.18;
                    animal.velY += (dy / d) * 0.18;
                }

                if (d < 10) {
                    t.vivo = false;
                    animal.objetivo = null;
                }

                if (d > 400) {
                    animal.objetivo = null;
                }
            }
        }

        limitarVel(animal);

        animal.x += animal.velX;
        animal.y += animal.velY;
    }

    private double dist(Animal a, Animal b) {
        double dx = a.x - b.x;
        double dy = a.y - b.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    private void limitarVel(Animal a) {
        double sp = Math.sqrt(a.velX * a.velX + a.velY * a.velY);
        if (sp > VEL_MAX) {
            a.velX = (a.velX / sp) * VEL_MAX;
            a.velY = (a.velY / sp) * VEL_MAX;
        }
    }

    private boolean estaProtegido(Animal a) {
        int count = 0;
        for (Animal o : Simulador.animales) {
            if (!o.vivo || o == a)
                continue;
            if (o.color != Color.PURPLE)
                continue;
            if (dist(a, o) < 40)
                count++;
        }
        return count >= 2;
    }

    private void huirDeNegros(Animal a, double fuerza) {
        for (Animal otro : Simulador.animales) {
            if (!otro.vivo)
                continue;
            if (otro.color != Color.BLACK)
                continue;

            double dx = a.x - otro.x;
            double dy = a.y - otro.y;
            double d = Math.sqrt(dx * dx + dy * dy);

            if (d < 90) {
                dx /= d;
                dy /= d;
                a.velX += dx * fuerza;
                a.velY += dy * fuerza;
            }
        }
    }

    private void juntarMorados(Animal me) {
        Animal aliadoCercano = null;
        double mejor = Double.MAX_VALUE;

        for (Animal o : Simulador.animales) {
            if (o == me || !o.vivo)
                continue;
            if (o.color != Color.PURPLE)
                continue;

            double d = dist(me, o);
            if (d < mejor) {
                mejor = d;
                aliadoCercano = o;
            }
        }

        if (aliadoCercano != null && mejor > 20) {
            double dx = aliadoCercano.x - me.x;
            double dy = aliadoCercano.y - me.y;
            double m = Math.sqrt(dx * dx + dy * dy);
            me.velX += (dx / m) * 0.12;
            me.velY += (dy / m) * 0.12;
        }
    }

    private void agruparse(Animal me) {
        Animal cercano = null;
        double mejor = Double.MAX_VALUE;

        for (Animal o : Simulador.animales) {
            if (o == me || !o.vivo)
                continue;
            if (o.color != Color.BLUE)
                continue;

            double d = dist(me, o);
            if (d < mejor) {
                mejor = d;
                cercano = o;
            }
        }

        if (cercano != null && mejor > 20) {
            double dx = cercano.x - me.x;
            double dy = cercano.y - me.y;
            double m = Math.sqrt(dx * dx + dy * dy);
            me.velX += (dx / m) * 0.07;
            me.velY += (dy / m) * 0.07;
        }
    }
}
