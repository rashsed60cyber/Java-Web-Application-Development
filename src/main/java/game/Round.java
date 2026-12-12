package game;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import static game.MathService.*;

record Round(String name, UUID id, int number, int dividend, int divisor, Trig first, Trig second) {
    record Trig(String function, int degrees) {
        double value() {
            return switch (function) {
                case "sin" -> calculateSin(degrees);
                case "cos" -> calculateCos(degrees);
                case "tan" -> calculateTan(degrees);
                default -> throw new IllegalArgumentException();
            };
        }
    }

    static Round generate(String name) {
        var rng = ThreadLocalRandom.current();
        var functions = Arrays.asList("sin", "cos", "tan");
        Collections.shuffle(functions);
        return new Round(name, UUID.randomUUID(), rng.nextInt(2, 100), rng.nextInt(12, 100),
                rng.nextInt(2, 10), new Trig(functions.get(0), rng.nextInt(1, 5) * 15),
                new Trig(functions.get(1), rng.nextInt(2, 6) * 15));
    }

    record Result(int score, List<Double> correct, List<Integer> marks) {}

    Result grade(List<String> answers) {
        if (answers == null || answers.size() != 4 || answers.stream().anyMatch(Objects::isNull)
                || !answers.get(0).matches("[01]")) throw new IllegalArgumentException();
        var correct = List.of((double)isPrime(number), (double)calculateMod(dividend, divisor),
                first.value(), second.value());
        var marks = new ArrayList<Integer>();
        int score = 0;
        for (int i = 0; i < 4; i++) {
            String input = answers.get(i);
            if (!input.matches("[+-]?(?:[0-9]+(?:[.][0-9]*)?|[.][0-9]+)")) throw new IllegalArgumentException();
            double given = i < 2 ? Integer.parseInt(input) : Double.parseDouble(input);
            if (!Double.isFinite(given)) throw new IllegalArgumentException();
            boolean match = Math.abs(given - correct.get(i)) <= (i < 2 ? 0 : 0.001);
            int points = match ? (i < 2 ? 2 : 3) : 0;
            marks.add(points);
            score += points;
        }
        return new Result(score, correct, marks);
    }
}
