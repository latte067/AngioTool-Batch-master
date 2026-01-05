package AngioTool;

import Pixels.Rgb;
import Utils.RefVector;
import java.util.Arrays;
import java.lang.reflect.Method;

public class TestEdgeExclusion {
    public static void main(String[] args) {
        testParameters();
        testMaskingLogic();
    }

    private static void testParameters() {
        System.out.println("Testing AnalyzerParameters validation...");
        AnalyzerParameters p = AnalyzerParameters.defaults();
        p.shouldExcludeEdges = true;

        // Test 0%
        p.edgeExclusionPercentage = 0.0;
        RefVector<String> errors = p.validate();
        if (containsError(errors, "Edge exclusion percentage must be between")) {
            System.out.println("PASS: Detected invalid 0%");
        } else {
            System.out.println("FAIL: Did not detect invalid 0%");
        }

        // Test 50%
        p.edgeExclusionPercentage = 50.0;
        errors = p.validate();
        if (containsError(errors, "Edge exclusion percentage must be between")) {
            System.out.println("PASS: Detected invalid 50%");
        } else {
            System.out.println("FAIL: Did not detect invalid 50%");
        }

        // Test valid
        p.edgeExclusionPercentage = 10.0;
        errors = p.validate();
        if (!containsError(errors, "Edge exclusion percentage")) {
            System.out.println("PASS: Accepted valid 10%");
        } else {
            System.out.println("FAIL: Rejected valid 10%");
        }
    }

    private static void testMaskingLogic() {
        System.out.println("Testing Masking Logic (via Reflection)...");
        try {
            Method m = Analyzer.class.getDeclaredMethod("maskEdges", byte[].class, int.class, int.class, double.class);
            m.setAccessible(true);

            int w = 100;
            int h = 100;
            byte[] image = new byte[w * h];
            Arrays.fill(image, (byte) 255);

            // Apply 10% exclusion
            // 10% of 100 is 10 pixels.
            // Margins: 0-9 and 90-99 should be 0.
            m.invoke(null, image, w, h, 10.0);

            boolean pass = true;
            // Check top border
            for (int y = 0; y < 10; y++) {
                for (int x = 0; x < w; x++) {
                    if (image[y * w + x] != 0) {
                        pass = false;
                        System.out.println("FAIL: Pixel at " + x + "," + y + " should be 0");
                        break;
                    }
                }
            }

            // Check center (should remain 255)
            if (image[50 * w + 50] != (byte) 255) {
                pass = false;
                System.out.println("FAIL: Center pixel should be 255");
            }

            if (pass)
                System.out.println("PASS: Masking logic seems correct");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("FAIL: Exception during reflection test");
        }
    }

    private static boolean containsError(RefVector<String> errors, String substring) {
        for (int i = 0; i < errors.size; i++) {
            if (errors.buf[i].contains(substring))
                return true;
        }
        return false;
    }
}
