package qmGuesserPack;

import java.util.ArrayList;
import java.util.Random;

public class RandomState {

    public double x;
    public double y;
    public double z;
    public ArrayList<Double> bloch = new ArrayList<>();
    private static final Random random = new Random();

    // Generate a uniformly random state on the Bloch sphere
    public RandomState() {

        double u = 2.0 * random.nextDouble() - 1.0;
        double phi = 2.0 * Math.PI * random.nextDouble();

        x = Math.sqrt(1.0 - u * u) * Math.cos(phi);
        y = Math.sqrt(1.0 - u * u) * Math.sin(phi);
        z = u;
        bloch.add(x);
        bloch.add(y);
        bloch.add(z);
    }
    public RandomState(double i, double j, double k) {

        double u = 2.0 * random.nextDouble() - 1.0;
        double phi = 2.0 * Math.PI * random.nextDouble();

        x = k;
        y = j;
        z = k;
        bloch.add(x);
        bloch.add(y);
        bloch.add(z);
    }
    // Measure the state along the x, y, or z axis
    public int measure(char axis) {

        double component;

        switch (Character.toLowerCase(axis)) {
            case 'x':
                component = x;
                break;

            case 'y':
                component = y;
                break;

            case 'z':
                component = z;
                break;

            default:
                throw new IllegalArgumentException(
                    "Axis must be x, y, or z"
                );
        }

        double probabilityPositive = (1.0 + component) / 2.0;

        return random.nextDouble() < probabilityPositive ? 1 : -1;
    }

    // Getters for the Bloch vector
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }
    
    public String toString() {
    	return "Bloch Vector: "+x+","+y+","+z;
    }
}

