package org.firstinspires.ftc.teamcode.TeleOp;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.controllers.PIDController;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.skeletonarmy.marrow.telemetry.FormatBuilder;
import com.skeletonarmy.marrow.telemetry.HtmlColor;
import com.skeletonarmy.marrow.telemetry.MarrowTelemetry;
import com.skeletonarmy.marrow.telemetry.modifiers.BoldModifier;
import com.skeletonarmy.marrow.telemetry.modifiers.ColorModifier;

import org.firstinspires.ftc.teamcode.helper.Launcher;
import org.firstinspires.ftc.teamcode.helper.RegressionLogger;
import org.firstinspires.ftc.teamcode.helper.ShooterConstants;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "ShootRegression")
public class ShootRegression extends LinearOpMode {

    private Launcher launcher;
    private Follower follower;
    private RegressionLogger logger;

    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final PIDController headingPID = new PIDController(1.2, 0.0, 0.0);

    private boolean isOriented = false;
    private boolean lastRightBumper = false;

    // Velocity and Scoring State
    private double targetVelocity = ShooterConstants.launchP;
    private boolean awaitingScoreInput = false;
    private int ballsScored = 4; // Default selection (0-4)

    // Snapshot of distance & velocity at the exact moment the shot was fired
    private double loggedDistance = 0.0;
    private double loggedVelocity = 0.0;

    @Override
    public void runOpMode() throws InterruptedException {
        telemetry = new MarrowTelemetry(telemetry);
        launcher = new Launcher(hardwareMap);
        logger = new RegressionLogger();

        DcMotor intake = hardwareMap.get(DcMotor.class, "intake");
        Servo releaseP = hardwareMap.get(Servo.class, "releaseP");

        follower = Constants.create(hardwareMap);
        follower.setPose(poseFactory.of(9.3, 131.5, 0));
        follower.update();

        waitForStart();
        launcher.spinUpCustomVelocity(targetVelocity);

        while (opModeIsActive()) {
            Pose robotPose = follower.pose();

            // 1. Always calculate live distance to the active Hive
            double targetX = 58.0;
            double targetY = (robotPose.y() > 70.0) ? 90.0 : 52.0;
            double distanceToTarget = Math.hypot(targetX - robotPose.x(), targetY - robotPose.y());

            // 2. Driving & Optional Auto-Align
            DrivePowers powers = ManualDrive.fieldCentric(
                    -gamepad1.left_stick_y,
                    -gamepad1.left_stick_x,
                    -gamepad1.right_stick_x,
                    robotPose.heading()
            );

            if (gamepad1.yWasPressed()) {
                isOriented = !isOriented;
            }

            if (isOriented) {
                double baseAngle = Math.atan2(targetY - robotPose.y(), targetX - robotPose.x());
                double dynamicOffset = Math.atan2(ShooterConstants.offset, distanceToTarget);
                double targetHeading = baseAngle + Math.PI + dynamicOffset;
                powers = ManualDrive.headingLock(follower, headingPID, powers, targetHeading);
            }

            ManualDrive.driveOrHold(follower, powers);
            follower.update();

            // 3. Velocity Adjustment & Shot Scoring State Machine
            if (!awaitingScoreInput) {
                if(gamepad1.aWasPressed()){
                    follower.setPose(poseFactory.of(9.3, 131.5, 0));
                }
                // Adjust target shooter velocity with D-Pad Up / Down
                if (gamepad1.dpadUpWasPressed()) {
                    targetVelocity += 50.0;
                }
                if (gamepad1.dpadDownWasPressed()) {
                    targetVelocity = Math.max(0.0, targetVelocity - 50.0);
                }

                // Keep flywheels spinning at the chosen target velocity
                launcher.spinUpCustomVelocity(targetVelocity);

                // Trigger shot on Right Bumper
                boolean currentRightBumper = gamepad1.right_bumper;
                boolean triggerShoot = (currentRightBumper && !lastRightBumper);
                lastRightBumper = currentRightBumper;

                if (triggerShoot) {
                    // Record the exact distance & velocity used for this shot
                    loggedDistance = distanceToTarget;
                    loggedVelocity = targetVelocity;
                    awaitingScoreInput = true;
                    ballsScored = 4; // Reset counter default
                }

                launcher.update(triggerShoot);

            } else {
                // Keep launcher state machine running while waiting for driver score input
                launcher.update(false);

                // Toggle 0 to 4 balls scored using D-Pad Left / Right
                if (gamepad1.dpadLeftWasPressed()) {
                    ballsScored = Math.max(0, ballsScored - 1);
                }
                if (gamepad1.dpadRightWasPressed()) {
                    ballsScored = Math.min(4, ballsScored + 1);
                }

                // Press A to confirm and log to the Excel CSV file
                // Press A to confirm and log to the CSV file
                if (gamepad1.aWasPressed()) {
                    double robotHeadingDeg = Math.toDegrees(robotPose.heading());
                    double actualVel = launcher.getFlywheelPVelocity();

                    logger.logShot(loggedDistance, loggedVelocity, actualVel, robotHeadingDeg, ballsScored);
                    awaitingScoreInput = false;
                }
            }

            // 4. Basic Intake & Manual Release Controls
            if (launcher.getCurrentState() != Launcher.ShootState.RUN_RELEASE) {
                releaseP.setPosition(gamepad1.left_bumper ? 0.0 : 1.0);
            }
            intake.setPower(gamepad1.left_trigger_pressed ? 1.0 : gamepad1.right_trigger);

            // 5. Telemetry
            if (awaitingScoreInput) {
                new FormatBuilder("ACTION REQUIRED: Rate Shot! (D-Pad L/R to change, A to Save)")
                        .setColor(HtmlColor.YELLOW)
                        .bold()
                        .printLine(telemetry);
                telemetry.addData("Balls Made (out of 4)", ballsScored);
                telemetry.addData("Recorded Distance (in)", "%.2f", loggedDistance);
                telemetry.addData("Recorded Velocity", "%.0f", loggedVelocity);
            } else {
                telemetry.addData("Mode", "READY TO SHOOT (D-Pad Up/Down for Vel, RB to Fire)");
                telemetry.addData("Target Velocity", "%.0f", targetVelocity, new BoldModifier());
                telemetry.addData("Actual Flywheel P Vel", "%.0f", launcher.getFlywheelPVelocity());
                telemetry.addData("Live Distance to Hive (in)", "%.2f", distanceToTarget);
            }

            new FormatBuilder(isOriented)
                    .addConditional(() -> isOriented, new ColorModifier(HtmlColor.LIME_GREEN), new ColorModifier(HtmlColor.RED))
                    .printData(telemetry, "Auto-Align");

            telemetry.addData("Total Logged Shots", logger.getShotCount());
            telemetry.update();
        }

        launcher.stop();
    }
}