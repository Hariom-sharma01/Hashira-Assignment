import java.io.*;
import java.math.BigInteger;
import java.util.*;
import org.json.simple.*;
import org.json.simple.parser.JSONParser;

public class SecretFinder {

    public static void main(String[] args) {
        try {
            // ---- Load JSON files ----
            JSONObject test1 = (JSONObject) new JSONParser().parse(new FileReader("testcase1.json"));
            JSONObject test2 = (JSONObject) new JSONParser().parse(new FileReader("testcase2.json"));

            BigInteger secret1 = findSecret(test1);
            BigInteger secret2 = findSecret(test2);

            System.out.println("Secret for Testcase 1: " + secret1);
            System.out.println("Secret for Testcase 2: " + secret2);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Main method to compute c (the constant term)
    private static BigInteger findSecret(JSONObject json) {
        JSONObject keys = (JSONObject) json.get("keys");
        long k = (long) keys.get("k");

        // Collect all (x, y) points
        List<Integer> xVals = new ArrayList<>();
        List<BigInteger> yVals = new ArrayList<>();

        for (Object keyObj : json.keySet()) {
            String key = keyObj.toString();
            if (key.equals("keys")) continue;
            int x = Integer.parseInt(key);
            JSONObject valObj = (JSONObject) json.get(key);
            int base = Integer.parseInt((String) valObj.get("base"));
            String valueStr = (String) valObj.get("value");

            // Decode the value using base
            BigInteger y = new BigInteger(valueStr, base);
            xVals.add(x);
            yVals.add(y);
        }

        // Sort points by x value
        List<Integer> sortedIndices = new ArrayList<>();
        for (int i = 0; i < xVals.size(); i++) sortedIndices.add(i);
        sortedIndices.sort(Comparator.comparingInt(xVals::get));

        // Use first k points
        List<Integer> x = new ArrayList<>();
        List<BigInteger> y = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            x.add(xVals.get(sortedIndices.get(i)));
            y.add(yVals.get(sortedIndices.get(i)));
        }

        // ---- Lagrange Interpolation for f(0) ----
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigInteger term = y.get(i);
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                numerator = numerator.multiply(BigInteger.valueOf(-x.get(j)));
                denominator = denominator.multiply(BigInteger.valueOf(x.get(i) - x.get(j)));
            }

            // term *= (numerator / denominator)
            BigInteger frac = term.multiply(numerator).divide(denominator);
            result = result.add(frac);
        }

        return result;
    }
}
