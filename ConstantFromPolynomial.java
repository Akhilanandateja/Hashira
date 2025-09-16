import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConstantFromPolynomial {
    public record Point(BigInteger x, BigInteger y) {}

    static class Polynomial {
        private final BigInteger[] coeffs;

        public Polynomial(BigInteger constant) {
            this.coeffs = new BigInteger[]{constant};
        }

        private Polynomial(BigInteger[] coeffs) {
            this.coeffs = coeffs;
        }

        public static Polynomial fromRoot(BigInteger c) {
            return new Polynomial(new BigInteger[]{c.negate(), BigInteger.ONE});
        }

        public Polynomial multiply(Polynomial other) {
            int newDegree = (this.coeffs.length - 1) + (other.coeffs.length - 1);
            BigInteger[] newCoeffs = new BigInteger[newDegree + 1];
            Arrays.fill(newCoeffs, BigInteger.ZERO);

            for (int i = 0; i < this.coeffs.length; i++) {
                for (int j = 0; j < other.coeffs.length; j++) {
                    newCoeffs[i + j] = newCoeffs[i + j].add(this.coeffs[i].multiply(other.coeffs[j]));
                }
            }
            return new Polynomial(newCoeffs);
        }

        public Polynomial multiply(BigInteger scalar) {
            BigInteger[] newCoeffs = new BigInteger[this.coeffs.length];
            for (int i = 0; i < this.coeffs.length; i++) {
                newCoeffs[i] = this.coeffs[i].multiply(scalar);
            }
            return new Polynomial(newCoeffs);
        }

        public Polynomial divide(BigInteger scalar) {
            BigInteger[] newCoeffs = new BigInteger[this.coeffs.length];
            for (int i = 0; i < this.coeffs.length; i++) {
                newCoeffs[i] = this.coeffs[i].divide(scalar);
            }
            return new Polynomial(newCoeffs);
        }

        public Polynomial add(Polynomial other) {
            int newLength = Math.max(this.coeffs.length, other.coeffs.length);
            BigInteger[] newCoeffs = new BigInteger[newLength];

            for (int i = 0; i < newLength; i++) {
                BigInteger thisCoeff = (i < this.coeffs.length) ? this.coeffs[i] : BigInteger.ZERO;
                BigInteger otherCoeff = (i < other.coeffs.length) ? other.coeffs[i] : BigInteger.ZERO;
                newCoeffs[i] = thisCoeff.add(otherCoeff);
            }
            return new Polynomial(newCoeffs);
        }

        public BigInteger[] getCoefficients() {
            return coeffs;
        }
    }

    public static void main(String[] args) {
        String fileName = "input.json";
        try {
            String content = Files.readString(Path.of(fileName));
            int n = parseJsonValue(content, "n");
            int k = parseJsonValue(content, "k");
            
            List<Point> allPoints = parseJsonPoints(content, n);

            if (allPoints.size() < k) {
                System.err.println("Error: Not enough data points to perform interpolation.");
                return;
            }
            List<Point> selectedPoints = allPoints.subList(0, k);

            Polynomial finalPolynomial = performLagrangeInterpolation(selectedPoints);
            
            // Print only the final constant value
            System.out.println(finalPolynomial.getCoefficients()[0]);

        } catch (IOException e) {
            System.err.println("Error reading file: " + fileName);
        } catch (Exception e) {
            System.err.println("An error occurred during processing: " + e.getMessage());
        }
    }

    private static Polynomial performLagrangeInterpolation(List<Point> points) {
        Polynomial totalPolynomial = new Polynomial(BigInteger.ZERO);

        for (int i = 0; i < points.size(); i++) {
            Point currentPoint = points.get(i);
            Polynomial basisPolynomial = new Polynomial(BigInteger.ONE);
            BigInteger denominator = BigInteger.ONE;
            for (int j = 0; j < points.size(); j++) {
                if (i == j) continue;
                Point otherPoint = points.get(j);
                basisPolynomial = basisPolynomial.multiply(Polynomial.fromRoot(otherPoint.x()));
                denominator = denominator.multiply(currentPoint.x().subtract(otherPoint.x()));
            }
            Polynomial term = basisPolynomial.multiply(currentPoint.y()).divide(denominator);
            totalPolynomial = totalPolynomial.add(term);
        }
        return totalPolynomial;
    }

    private static int parseJsonValue(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        throw new RuntimeException("Key '" + key + "' not found in JSON.");
    }
    
    private static List<Point> parseJsonPoints(String json, int numPoints) {
        List<Point> points = new ArrayList<>();
        for (int i = 1; i <= numPoints; i++) {
            String key = String.valueOf(i);
            Pattern blockPattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\\{([^}]+)\\}");
            Matcher blockMatcher = blockPattern.matcher(json);

            if (blockMatcher.find()) {
                String block = blockMatcher.group(1);
                Pattern basePattern = Pattern.compile("\"base\"\\s*:\\s*\"?(\\d+)\"?");
                Pattern valuePattern = Pattern.compile("\"value\"\\s*:\\s*\"([a-zA-Z0-9]+)\"");

                Matcher baseMatcher = basePattern.matcher(block);
                Matcher valueMatcher = valuePattern.matcher(block);

                if (baseMatcher.find() && valueMatcher.find()) {
                    int base = Integer.parseInt(baseMatcher.group(1));
                    String valueStr = valueMatcher.group(1);
                    points.add(new Point(BigInteger.valueOf(i), new BigInteger(valueStr, base)));
                }
            }
        }
        return points;
    }
}