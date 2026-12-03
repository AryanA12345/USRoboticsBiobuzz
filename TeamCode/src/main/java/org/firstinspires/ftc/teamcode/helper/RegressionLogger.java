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
                // Added Distance_Squared column
                writer.append("Distance_X,Distance_Squared,Target_Velocity_Y,Actual_Velocity,Robot_Heading_Deg,Balls_Made,Weight_W\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void logShot(double distance, double targetVelocity, double actualVelocity, double headingDeg, int ballsMade) {
        shotCount++;
        int row = shotCount + 1;

        try (FileWriter writer = new FileWriter(csvFile, true)) {
            // Columns: A=Dist, B=Dist^2, C=TargetVel, D=ActualVel, E=Heading, F=BallsMade, G=Weight
            String line = String.format(Locale.US,
                    "%.2f,%.2f,%.1f,%.1f,%.2f,%d,=(F%d/4)^2",
                    distance, distance * distance, targetVelocity, actualVelocity, headingDeg, ballsMade,
                    row
            );

            writer.append(line).append("\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int getShotCount() {
        return shotCount;
    }
}