import java.nio.file.*;
import java.util.*;
import java.math.BigInteger;

public class PolynomialSolver {

    public static void main(String[] args) throws Exception {
        // Change filePath for testcase2.json when needed
        String filePath = "testcase1.json";  
        List<String> lines = Files.readAllLines(Paths.get(filePath));

        Map<String, String[]> roots = new LinkedHashMap<>();
        int n = 0, k = 0;
        String currentKey = null;

        for (String rawLine : lines) {
            String line = rawLine.trim();

            if (line.contains("\"n\"")) {
                n = Integer.parseInt(line.replaceAll("\\D+", ""));
            } else if (line.contains("\"k\"")) {
                k = Integer.parseInt(line.replaceAll("\\D+", ""));
            } else if (line.matches("\"\\d+\".*\\{?")) {
                // Start of a root block like "1": { ...
                currentKey = line.split(":")[0].replace("\"", "").trim();
                roots.put(currentKey, new String[2]);
            } else if (line.contains("\"base\"")) {
                String base = line.split(":")[1].replaceAll("[^0-9]", "");
                roots.get(currentKey)[0] = base;
            } else if (line.contains("\"value\"")) {
                String value = line.split(":")[1].replaceAll("[^0-9a-zA-Z]", "");
                roots.get(currentKey)[1] = value;
            }
        }

        int m = k - 1; // degree of polynomial
        List<Integer> xVals = new ArrayList<>();
        List<BigInteger> yVals = new ArrayList<>();

        for (Map.Entry<String, String[]> entry : roots.entrySet()) {
            int x = Integer.parseInt(entry.getKey());
            int base = Integer.parseInt(entry.getValue()[0]);
            String value = entry.getValue()[1];
            BigInteger y = new BigInteger(value, base);

            xVals.add(x);
            yVals.add(y);
        }

        // Build system using first k points
        double[][] matrix = new double[k][k];
        double[] rhs = new double[k];

        for (int i = 0; i < k; i++) {
            int x = xVals.get(i);
            rhs[i] = yVals.get(i).doubleValue();
            for (int j = 0; j < k; j++) {
                matrix[i][j] = Math.pow(x, j);
            }
        }

        double[] coeffs = gaussianElimination(matrix, rhs);

        // ✅ Only return c (constant term = a0)
        System.out.println("c = " + (int)Math.round(coeffs[0]));
    }

    static double[] gaussianElimination(double[][] A, double[] b) {
        int n = b.length;
        for (int i = 0; i < n; i++) {
            double diag = A[i][i];
            for (int j = 0; j < n; j++) A[i][j] /= diag;
            b[i] /= diag;

            for (int k = 0; k < n; k++) {
                if (k != i) {
                    double factor = A[k][i];
                    for (int j = 0; j < n; j++) A[k][j] -= factor * A[i][j];
                    b[k] -= factor * b[i];
                }
            }
        }
        return b;
    }
}
