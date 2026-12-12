package game;

public final class MathService {
    private MathService() {}

    public static int isPrime(int number) {
        if (number < 2) return 0;
        for (int i = 2; i <= number / i; i++) {
            if (number % i == 0) return 0;
        }
        return 1;
    }

    public static int calculateMod(int a, int b) {
        if (b == 0) throw new IllegalArgumentException("Zero divisor");
        return a % b;
    }

    public static double calculateSin(double degree) {
        return Math.sin(Math.toRadians(degree));
    }

    public static double calculateCos(double degree) {
        return Math.cos(Math.toRadians(degree));
    }

    public static double calculateTan(double degree) {
        if (Math.abs(degree % 180) == 90) throw new IllegalArgumentException("Undefined tangent");
        return Math.tan(Math.toRadians(degree));
    }
}
