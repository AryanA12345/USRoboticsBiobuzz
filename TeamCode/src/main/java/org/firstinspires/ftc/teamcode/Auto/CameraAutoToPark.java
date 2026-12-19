package org.firstinspires.ftc.teamcode.Auto;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.acmerobotics.dashboard.FtcDashboard;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.skeletonarmy.marrow.prompts.OptionPrompt;
import com.skeletonarmy.marrow.prompts.Prompter;
import com.skeletonarmy.marrow.prompts.ValuePrompt;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.ExposureControl;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.helper.Launcher;
import org.firstinspires.ftc.teamcode.helper.OpModeStorage;
import org.firstinspires.ftc.teamcode.helper.ShooterConstants;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagGameDatabase;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.concurrent.TimeUnit;

@Autonomous(name = "CameraAutoToPark", group = "Autonomous")
public class CameraAutoToPark extends LinearOpMode {

    private static final double DASHBOARD_STREAM_FPS = 15;
    private Follower follower;


    private VisionPortal visionPortal;
    private AprilTagProcessor aprilTagProcessor;
    private String cameraInitError = "OK";
    private boolean exposureApplied = false;
    private String exposureStatus = "WAITING_FOR_STREAM";


    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose originalPos = poseFactory.of(9.3,131.5, 0);


    private final Pose start = poseFactory.of(9.4801, 132.7627, 90);
    private final Pose path1 = poseFactory.of(28.9817, 127.4382, 127.9513);
    private final Pose path1Segment1Heading = poseFactory.of(28.9817, 127.4382, 90);
    private final Pose path1Segment2Target = poseFactory.of(66.3, 86, 0);
    private final Pose point2 = poseFactory.of(14.2431, 118.4552, 0);

    private Path path2;
    private Path path3;
    private Path path4;

    private Launcher launcher;
    private DcMotor intake;
    private Servo parkArm;
    private boolean doneWaiting = false;
    private double calculatedVelocity = 1220;
    private Servo releaseP;

    // Autonomous routine

    private void waitForTip() {
        while (opModeIsActive()) {
            applyMaxExposureOnceStreamReady();
            if(opModeIsActive()){OpModeStorage.autonomousEndPose = follower.pose();}
            if (findAllianceCluster()!=null){
                doneWaiting = true;
                return;
            }
        }
    }
    public Command autoRoutine() {
        Command waitForTip = sequential(
                instant(()->waitForTip())
        );
        Command getShootCommand = sequential(

                    instant(() -> {
                        //releaseN.setPosition(1.0);
                        releaseP.setPosition(0.0);
                    }),
                    waitMs(2000),
                    instant(() -> {
                        //releaseN.setPosition(0.0);
                        releaseP.setPosition(1.0);
                    }),
                    waitMs(500)
            );

        return sequential(

                //instant(()->launcher.spinUp()),
                //instant(()->intake.setPower(1.0)),
                follow(follower, path1()),
                waitMs(2000),
                waitForTip,
                waitMs(2000),
                //launcher.
                getShootCommand,
                //launcher.getShootCommand(),

                follow(follower, path2())



                //instant(()->parkArm.setPosition(1.0)),


        );
    }

    private Prompter prompter;
    private FlowerAuto.Alliance selectedAlliance = FlowerAuto.Alliance.RED;
    private double delay = 0;
    private enum Alliance {
        RED, BLUE
    }
    private boolean isRed = true;
    public void onPromptsComplete() {
        selectedAlliance = prompter.get("alliance");
        isRed = (selectedAlliance == FlowerAuto.Alliance.RED);
        delay = prompter.get("delay");


        //telemetry.addData("Selected Alliance", team);
        telemetry.addData("Selected Delay", delay);
        telemetry.update();
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        parkArm = hardwareMap.get(Servo.class, "parkArm");
        releaseP = hardwareMap.get(Servo.class, "releaseP");
        launcher = new Launcher(hardwareMap);
        follower.setPose(originalPos);
        follower.update();

        parkArm.setPosition(0.0);

        prompter = new Prompter(this);
        prompter.prompt("alliance", new OptionPrompt<>("Select Alliance", FlowerAuto.Alliance.RED, FlowerAuto.Alliance.BLUE))
                .prompt("delay", new ValuePrompt<>("Start Delay", Double.class, 0.0, 30.0, 0.0, 1.0))
                .showSummary()
                .onComplete(this::onPromptsComplete);

        while (!isStarted() && !isStopRequested()) {
            prompter.run();
            follower.update();
        }
        initAprilTag();
        initDashboardStream();
        waitForStart();
        applyMaxExposureOnceStreamReady();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            applyMaxExposureOnceStreamReady();
            follower.update();

            AprilTagClusterDetection desiredCluster = findAllianceCluster();
            boolean hiveIsRight = follower.pose().y() <= 70;
            double targetX;
            double targetY;
            if (hiveIsRight) {
                targetX = 58;
                targetY = 52;
            } else {
                targetX = 58;
                targetY = 90;
            }

            double distanceToTarget = Math.max(1e-3, Math.hypot(targetX - follower.pose().x(), targetY - follower.pose().y()));

            if(launcher.getCurrentState()==Launcher.ShootState.IDLE && doneWaiting) {
                if (desiredCluster != null && desiredCluster.ftcPose != null) {
                    double x = desiredCluster.ftcPose.range;
                    calculatedVelocity = (ShooterConstants.Carry / (1.0 + Math.exp(-(ShooterConstants.K * x + ShooterConstants.L)))) + 10/*+ShooterConstants.regressionOffset*/;
                    launcher.spinUpCustomVelocity(calculatedVelocity);
                } else {
                    double x = distanceToTarget;
                    calculatedVelocity = (ShooterConstants.x3 * x * x * x + ShooterConstants.x2 * x * x + ShooterConstants.x1 * x + ShooterConstants.x0+10);
                    launcher.spinUpCustomVelocity(calculatedVelocity);
                }
            }

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }
            telemetry.addData("Exposure: ", exposureStatus);

            telemetry.update();
            Scheduler.execute();
            if(opModeIsActive()){OpModeStorage.autonomousEndPose = follower.pose();}
            OpModeStorage.isRedAlliance = (selectedAlliance == FlowerAuto.Alliance.RED);
        }
        stopDashboardStream();
        if (visionPortal != null) {
            visionPortal.close();
        }
    }

    public Path path1() {
        return Paths.line(follower.pose(), path1).heading(Interpolator.piecewise().until(0.0997, Interpolator.constant(path1Segment1Heading)).until(1, Interpolator.facingPoint(path1Segment2Target).reverse()));
    }

    public Path path2() {
        return Paths.line(path1, point2).constant(point2);
    }


    private void applyMaxExposureOnceStreamReady() {
        if (/*exposureApplied || */visionPortal == null) {
            return;
        }
        if (visionPortal.getCameraState() != VisionPortal.CameraState.STREAMING) {
            exposureStatus = "WAITING (" + visionPortal.getCameraState() + ")";
            return;
        }
        try {
            ExposureControl exposureControl = visionPortal.getCameraControl(ExposureControl.class);
            if (exposureControl == null) {
                exposureStatus = "WAITING_FOR_CONTROL";
                return;
            }
            if (exposureControl.getMode() != ExposureControl.Mode.Manual) {
                exposureControl.setMode(ExposureControl.Mode.Manual);
            }

            long maxExposureMs = (long)ShooterConstants.exposureModifier;
            if (maxExposureMs < 1) {
                maxExposureMs = 1;
            }

            boolean applied = exposureControl.setExposure(maxExposureMs, TimeUnit.MILLISECONDS);
            if (applied) {
                exposureStatus = "APPLIED: " + maxExposureMs + " ms";
                exposureApplied = true;
            } else {
                exposureStatus = "RETRYING (" + maxExposureMs + " ms)";
            }
        } catch (Throwable t) {
            exposureStatus = "ERR: " + t.getClass().getSimpleName() + ": " + t.getMessage();
        }
    }


    private void initAprilTag() {
        try {
            cameraInitError = "OK";
            exposureApplied = false;
            exposureStatus = "WAITING_FOR_STREAM";
            aprilTagProcessor = new AprilTagProcessor.Builder()
                    .setTagLibrary(AprilTagGameDatabase.getCurrentGameTagLibrary())
                    .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                    .build();
            visionPortal = new VisionPortal.Builder()
                    .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))
                    .addProcessor(aprilTagProcessor)
                    .enableLiveView(true)
                    .setAutoStartStreamOnBuild(true)
                    .build();
            visionPortal.resumeLiveView();
        } catch (Throwable t) {
            aprilTagProcessor = null;
            visionPortal = null;
            cameraInitError = t.getClass().getSimpleName() + ": " + t.getMessage();
        }
    }

    private void initDashboardStream() {
        if (visionPortal == null) {
            return;
        }
        try {
            FtcDashboard dashboard = FtcDashboard.getInstance();
            if (dashboard != null) {
                dashboard.startCameraStream(visionPortal, DASHBOARD_STREAM_FPS);
            }
        } catch (Throwable ignored) {
        }
    }

    private void stopDashboardStream() {
        try {
            FtcDashboard dashboard = FtcDashboard.getInstance();
            if (dashboard != null) {
                dashboard.stopCameraStream();
            }
        } catch (Throwable ignored) {
        }
    }

    private AprilTagClusterDetection findAllianceCluster() {
        if (aprilTagProcessor == null) {
            return null;
        }
        try {
            String requiredAlliance = isRed ? "RED" : "BLUE";
            for (AprilTagDetection detection : aprilTagProcessor.getDetections()) {
                if (detection instanceof AprilTagClusterDetection) {
                    AprilTagClusterDetection clusterDet = (AprilTagClusterDetection) detection;
                    if (clusterDet.metadata != null
                            && clusterDet.metadata.name != null
                            && clusterDet.ftcPose != null
                            && clusterDet.metadata.name.toUpperCase().contains(requiredAlliance)
                            && Math.abs(clusterDet.ftcPose.roll) < 90.0) {
                        return clusterDet;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
