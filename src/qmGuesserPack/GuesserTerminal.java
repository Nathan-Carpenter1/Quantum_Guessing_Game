
package qmGuesserPack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class GuesserTerminal {

    public static void main(String[] args) {

        ArrayList<ArrayList<Double>> table = new ArrayList<>();

        table.add(new ArrayList<>(Arrays.asList(1.0, 0.0, 0.0)));
        table.add(new ArrayList<>(Arrays.asList(-1.0, 0.0, 0.0)));
        table.add(new ArrayList<>(Arrays.asList(0.0, 1.0, 0.0)));
        table.add(new ArrayList<>(Arrays.asList(0.0, -1.0, 0.0)));
        table.add(new ArrayList<>(Arrays.asList(0.0, 0.0, 1.0)));
        table.add(new ArrayList<>(Arrays.asList(0.0, 0.0, -1.0)));

        DiscreteGuesserV2 g = new DiscreteGuesserV2(table);

        Scanner scanner = new Scanner(System.in);

        // Select operating mode
        System.out.println("Select measurement mode:");
        System.out.println("1 - Monte Carlo (random measurements)");
        System.out.println("2 - Manual (enter measurement results)");

        int mode;

        while (true) {
            System.out.print("Mode: ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("1") || choice.equals("2")) {
                mode = Integer.parseInt(choice);
                break;
            }

            System.out.println("Invalid selection. Choose 1 or 2.");
        }

        // Only generate an actual state in Monte Carlo mode
        RandomState actualState = null;

        if (mode == 1) {

            Random random = new Random();

            int chosenIndex = random.nextInt(table.size());

            ArrayList<Double> chosen = table.get(chosenIndex);

            actualState = new RandomState(
                chosen.get(0),
                chosen.get(1),
                chosen.get(2)
            );

            System.out.println("Selected candidate #" + chosenIndex);
            System.out.println("Actual state: " + actualState);
        }

        System.out.println("--------------------------------");

        int measurementCount = 0;

        while (true) {

            System.out.print(
                "Choose direction (x, y, z), q to quit, or g to guess: "
            );

            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("q")) {
                break;
            }

            // Guess command
            if (input.equals("g")) {

                System.out.print("Right (r) or wrong (w): ");

                String response =
                    scanner.nextLine().trim().toLowerCase();

                if (response.equals("r")) {

                    System.out.println("Correct State Guessed!");

                } else if (response.equals("w")) {
                	measurementCount+=5;
                    System.out.println("Removing false candidate.");

                    g.removeIndex(g.guessIndex());

                    System.out.println("Next Best: " + g.currentPreditiction());
                    System.out.println(
                        "Recommended next direction: " + g.getNext()
                    );

                } else {
                    System.out.println("Invalid response.");
                }

                System.out.println("--------------------------------");
                continue;
            }

            // Validate direction
            if (!input.equals("x") &&
                !input.equals("y") &&
                !input.equals("z")) {

                System.out.println("Invalid direction. Try again.");
                continue;
            }

            char axis = input.charAt(0);

            int dir;

            switch (axis) {
                case 'x': dir = 0; break;
                case 'y': dir = 1; break;
                case 'z': dir = 2; break;
                default: continue;
            }

            int result;

            // Monte Carlo measurement
            if (mode == 1) {

                result = actualState.measure(axis);

            }

            // Manual measurement
            else {

                while (true) {

                    System.out.print("Enter measurement result (+1 or -1): ");

                    String value = scanner.nextLine().trim();

                    if (value.equals("1") || value.equals("+1")) {
                        result = 1;
                        break;
                    }

                    if (value.equals("-1")) {
                        result = -1;
                        break;
                    }

                    System.out.println("Invalid result. Enter +1 or -1.");
                }
            }

            // Update measurement count
            measurementCount++;

            // Give measurement to the guesser
            g.measure(dir, result);

            System.out.println("Measurement #" + measurementCount);
            System.out.println("Measurement result: " + result);

            // Display current prediction
            System.out.println(g.currentPreditiction());

            // Display recommended next direction
            System.out.println(
                "Recommended next direction: " + g.getNext()
            );

            System.out.println("--------------------------------");
        }

        System.out.println("\n========== FINAL RESULTS ==========");
        System.out.println("Total measurements: " + measurementCount);

        System.out.println("Final prediction:");
        System.out.println(g.currentPreditiction());

        if (mode == 1) {
            System.out.println("Actual state:");
            System.out.println(actualState);
        }

        scanner.close();
    }
}
