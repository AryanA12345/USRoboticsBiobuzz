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

        if (!csvFile.exists()) {
            try (FileWriter writer = new FileWriter(csvFile, false)) {
                // Header columns without voltage
                writer.append("Distance_X,Target_Velocity_Y,Actual_Velocity,Robot_Heading_Deg,Balls_Made,Weight_W,WX,WY,WXX,WXY,,Weighted_Slope_M,Weighted_Intercept_B\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void logShot(double distance, double targetVelocity, double actualVelocity, double headingDeg, int ballsMade) {
        shotCount++;
        int row = shotCount + 1;

        try (FileWriter writer = new FileWriter(csvFile, true)) {
            // Columns: A=Dist, B=TargetVel, C=ActualVel, D=Heading, E=BallsMade, F=Weight, etc.
            String line = String.format(Locale.US,
                    "%.2f,%.1f,%.1f,%.2f,%d,=(E%d/4)^2,=F%d*A%d,=F%d*B%d,=F%d*(A%d^2),=F%d*A%d*B%d",
                    distance, targetVelocity, actualVelocity, headingDeg, ballsMade,
                    row, row, row, row, row, row, row, row, row
            );

            if (shotCount == 1) {
                String slopeFormula = "=(SUM(F2:F500)*SUM(J2:J500)-SUM(G2:G500)*SUM(H2:H500))/(SUM(F2:F500)*SUM(I2:I500)-(SUM(G2:G500)^2))";
                String interceptFormula = "=(SUM(H2:H500)-K2*SUM(G2:G500))/SUM(F2:F500)";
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