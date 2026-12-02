package org.firstinspires.ftc.teamcode.helper;

import android.os.Environment;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

public class RegressionLogger {
    private final File csvFile;
    private int shotCount = 0;

    public RegressionLogger() {
        File dir = new File(Environment.getExternalStorageDirectory(), "FIRST/data");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        csvFile = new File(dir, "shoot_regression.csv");

        // Create file with headers and Excel Weighted Linear Regression summary columns if new
        if (!csvFile.exists()) {
            try (FileWriter writer = new FileWriter(csvFile, false)) {
                writer.append("Distance_X,Velocity_Y,Balls_Made,Weight_W,WX,WY,WXX,WXY,,Weighted_Slope_M,Weighted_Intercept_B\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void logShot(double distance, double velocity, int ballsMade) {
        shotCount++;
        // Row number in Excel (Row 1 is header, so first shot is Row 2)
        int row = shotCount + 1;

        try (FileWriter writer = new FileWriter(csvFile, true)) {
            // Columns:
            // A: Distance_X
            // B: Velocity_Y
            // C: Balls_Made (0 to 4)
            // D: Weight_W = (Balls_Made / 4)^2
            // E: WX = D * A
            // F: WY = D * B
            // G: WXX = D * A^2
            // H: WXY = D * A * B
            String line = String.format(Locale.US,
                    "%.2f,%.1f,%d,=(C%d/4)^2,=D%d*A%d,=D%d*B%d,=D%d*(A%d^2),=D%d*A%d*B%d",
                    distance, velocity, ballsMade,
                    row, row, row, row, row, row, row, row, row, row
            );

            // On the very first data row (Row 2), include the master Weighted Linear Regression formulas in J2 and K2
            if (shotCount == 1) {
                // Weighted Slope (J2) & Weighted Intercept (K2) across rows 2 to 500
                String slopeFormula = "=(SUM(D2:D500)*SUM(H2:H500)-SUM(E2:E500)*SUM(F2:F500))/(SUM(D2:D500)*SUM(G2:G500)-(SUM(E2:E500)^2))";
                String interceptFormula = "=(SUM(F2:F500)-J2*SUM(E2:E500))/SUM(D2:D500)";
                line += ",," + slopeFormula + "," + interceptFormula;
            }

            writer.append(line).append("\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int getShotCount() {
        return shotCount;
    }
}