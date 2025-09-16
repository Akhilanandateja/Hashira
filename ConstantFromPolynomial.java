import java.math.BigInteger;
import java.nio.file.*;
public class ConstantFromPolynomial {
    static BigInteger parse(String v, int base) {
        return new BigInteger(v, base);
    }
    static BigInteger[] multiplyRoot(BigInteger[] coeffs, BigInteger root) {
        BigInteger[] newCoeff = new BigInteger[coeffs.length + 1];
        for (int i = 0; i < newCoeff.length; i++) newCoeff[i] = BigInteger.ZERO;

        for (int i = 0; i < coeffs.length; i++) {
            newCoeff[i + 1] = newCoeff[i + 1].add(coeffs[i]);
            newCoeff[i] = newCoeff[i].subtract(coeffs[i].multiply(root));
        }
        return newCoeff;
    }
    static String polyToString(BigInteger[] coeffs) {
        StringBuilder sb = new StringBuilder();
        for (int i = coeffs.length - 1; i >= 0; i--) {
            BigInteger c = coeffs[i];
            if (c.equals(BigInteger.ZERO)) continue;
            if (sb.length() > 0) sb.append(c.signum() >= 0 ? " + " : " - ");
            else if (c.signum() < 0) sb.append("-");
            sb.append(c.abs());
            if (i > 0) sb.append("*x");
            if (i > 1) sb.append("^").append(i);
        }
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        String json = Files.readString(Path.of("input.json"));
        int n = Integer.parseInt(json.replaceAll("(?s).*\"n\"\\s*:\\s*(\\d+).*", "$1"));
        int k = Integer.parseInt(json.replaceAll("(?s).*\"k\"\\s*:\\s*(\\d+).*", "$1"));
        BigInteger[] coeffs = new BigInteger[1];
        coeffs[0] = BigInteger.ONE;
        for (int i = 1; i <= n; i++) {
            String block = json.replaceAll("(?s).*\"" + i + "\"\\s*:\\s*\\{([^}]*)}.*", "$1");
            int base = Integer.parseInt(block.replaceAll("(?s).*\"base\"\\s*:\\s*\"?(\\d+)\"?.*", "$1"));
            String val = block.replaceAll("(?s).*\"value\"\\s*:\\s*\"?([0-9a-zA-Z]+)\"?.*", "$1");
            BigInteger root = parse(val, base);
            coeffs = multiplyRoot(coeffs, root);
        }
        for (int i = 0; i < coeffs.length; i++) coeffs[i] = coeffs[i].multiply(BigInteger.valueOf(k));

        System.out.println("Expanded polynomial P(x) =");
        System.out.println(polyToString(coeffs));
        System.out.println("\nConstant term c = " + coeffs[0]);
    }
}