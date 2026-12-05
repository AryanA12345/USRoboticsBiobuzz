package org.firstinspires.ftc.teamcode.TeleOp;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.controllers.PIDController;
import com.pedropathing.math.Pose;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.skeletonarmy.marrow.telemetry.FormatBuilder;
import com.skeletonarmy.marrow.telemetry.HtmlColor;
import com.skeletonarmy.marrow.telemetry.MarrowTelemetry;
import com.skeletonarmy.marrow.telemetry.modifiers.BoldModifier;
import com.skeletonarmy.marrow.telemetry.modifiers.ColorModifier;
import com.skeletonarmy.marrow.telemetry.modifiers.EmptyModifier;
import com.skeletonarmy.marrow.telemetry.modifiers.HtmlTextSize;
import com.skeletonarmy.marrow.telemetry.modifiers.SizeModifier;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.CV.CVPathGenWeaver;
import org.firstinspires.ftc.teamcode.DisabledTeleOp.CVTest1;
import org.firstinspires.ftc.teamcode.helper.KeybindManager;
import org.firstinspires.ftc.teamcode.helper.Launcher;
import org.firstinspires.ftc.teamcode.helper.OpModeStorage;
import org.firstinspires.ftc.teamcode.helper.RobotRenderer;
import org.firstinspires.ftc.teamcode.helper.ShooterConstants;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagGameDatabase;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;


@Disabled
@TeleOp(name = "Tabley TeleOp TestA With Keybinds")
public class TableyTeleOpTestAWithKeybinds extends LinearOpMode {

    private Launcher launcher;
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose waypoint1 = poseFactory.of(56.14, 11.77, 270);
    private final Pose waypoint2 = poseFactory.of(61.9166, 131.2101, 90);

    private boolean lastShootButtonState = false;
    private CVPathGenWeaver pather;

    private boolean hiveIsRight = true;
    private boolean isOriented = false;
    private double targetX;
    private double targetY;
    private PIDController headingPID = new PIDController(1.2, 0.0, 0.0);

    private double offset = ShooterConstants.offset;
    private boolean isRed;

    @Override
    public void runOpMode() throws InterruptedException {
        KeybindManager.loadKeybinds();

        telemetry = new MarrowTelemetry(telemetry);
        launcher = new Launcher(hardwareMap);
        DcMotor intake = hardwareMap.get(DcMotor.class, "intake");
        Servo parkArm = hardwareMap.get(Servo.class, "parkArm");
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        isRed = OpModeStorage.isRedAlliance;

        Servo releaseP = hardwareMap.get(Servo.class, "releaseP");

        follower = Constants.create(hardwareMap);
        follower.setPose(OpModeStorage.autonomousEndPose);

        waitForStart();
        resetRuntime();
        launcher.spinUp();
        follower.setPose(OpModeStorage.autonomousEndPose);

        follower.update();
        parkArm.setPosition(0.0);

        while (opModeIsActive()) {
            offset = ShooterConstants.offset;

            DrivePowers powers = ManualDrive.fieldCentric(
                    -gamepad1.left_stick_y,
                    -gamepad1.left_stick_x,
                    -gamepad1.right_stick_x,
                    follower.pose().heading()
            );

            // --- 1. ORIENT TOGGLE ---
            if (KeybindManager.checkPressed(gamepad1, KeybindManager.orient)) {
                isOriented = !isOriented;
            }

            if (gamepad1.dpadDownWasPressed()) {
                hiveIsRight = !hiveIsRight;
            }

            // --- 2. WAYPOINT AUTO-DRIVE ---
            if (KeybindManager.checkPressed(gamepad1, KeybindManager.autoDrive)) {
                if (follower.pose().y() > 70) {
                    follower.follow(Paths.line(follower.pose(), waypoint2).linear(follower.pose(), waypoint2));
                } else {
                    follower.follow(Paths.line(follower.pose(), waypoint1).linear(follower.pose(), waypoint1));
                }
            }

            if (follower.pose().y() > 70) {
                hiveIsRight = false;
            } else {
                hiveIsRight = true;
            }

            if (isOriented) {
                if (hiveIsRight) {
                    targetX = 58;
                    targetY = 52;
                } else {
                    targetX = 58;
                    targetY = 90;
                }

                Pose robotPose = follower.pose();
                double currentX = robotPose.x();
                double currentY = robotPose.y();

                double distanceToTarget = Math.hypot(targetX - currentX, targetY - currentY);
                double baseAngle = Math.atan2(targetY - currentY, targetX - currentX);
                double lateralOffset = offset;
                double dynamicOffset = Math.atan2(lateralOffset, distanceToTarget);
                double arctanOrientation = baseAngle + Math.PI + dynamicOffset;

                powers = ManualDrive.headingLock(follower, headingPID, powers, arctanOrientation);
            }

            boolean driverMovingSticks = Math.abs(gamepad1.left_stick_x) > 0.1
                    || Math.abs(gamepad1.left_stick_y) > 0.1
                    || Math.abs(gamepad1.right_stick_x) > 0.1;

            if (!follower.isBusy() || driverMovingSticks) {
                ManualDrive.driveOrHold(follower, powers);
            }
            follower.update();

            Pose robotPose = follower.pose();

            // --- 3. SHOOTING ---
            boolean currentShootButton = KeybindManager.checkHeld(gamepad1, KeybindManager.shoot);
            boolean triggerShoot = (currentShootButton && !lastShootButtonState);
            launcher.update(triggerShoot);
            lastShootButtonState = currentShootButton;

            // --- 4. DYNAMIC RESET POSITION ---
            if (KeybindManager.checkPressed(gamepad1, KeybindManager.resetPose)) {
                follower.setPose(poseFactory.of(9.3, 131.5, 0));
            }

            // --- 5. MANUAL FORCE RELEASE SERVO ---
            if (launcher.getCurrentState() != Launcher.ShootState.RUN_RELEASE && KeybindManager.checkHeld(gamepad1, KeybindManager.forceRelease)) {
                Launcher.servoOverride = true;
                releaseP.setPosition(0.0);
            } else {
                Launcher.servoOverride = false;
            }

            // --- 6. INTAKE & OUTTAKE (REVERSE INTAKE) ---
            double intakePower = 0.0;
            if (KeybindManager.checkHeld(gamepad1, KeybindManager.intake)) {
                intakePower = 1.0;
            } else if (KeybindManager.checkHeld(gamepad1, KeybindManager.outtake)) {
                intakePower = -1.0;
            }
            intake.setPower(intakePower);

            // --- TELEMETRY ---
            telemetry.addData("Shoot State", String.valueOf(launcher.getCurrentState()), new BoldModifier());
            telemetry.addData("Flywheel P Velocity", launcher.getFlywheelPVelocity());
            telemetry.addData("Robot X", robotPose.x());
            telemetry.addData("Robot Y", robotPose.y());
            telemetry.addData("Robot Heading", Math.toDegrees(robotPose.heading()));
            new FormatBuilder(isOriented())
                    .addConditional(this::isOriented, new ColorModifier(HtmlColor.LIME_GREEN), new ColorModifier(HtmlColor.RED))
                    .italic()
                    .printData(telemetry, "Is Oriented (Auto-Align)");
            new FormatBuilder(timeLeft())
                    .addConditional(this::last10Seconds, new ColorModifier(HtmlColor.RED), new ColorModifier(HtmlColor.LIME_GREEN))
                    .bold()
                    .addConditional(this::last10Seconds, new SizeModifier(HtmlTextSize.BIG), new EmptyModifier())
                    .printData(telemetry, "Time Remaining");
            RobotRenderer.drawRobot(follower);
            telemetry.update();
        }

        launcher.stop();
    }

    private int timeLeft() {
        return (int) (120 - getRuntime());
    }

    private boolean last10Seconds() {
        return timeLeft() <= 10;
    }

    private boolean isOriented() {
        return isOriented;
    }
}