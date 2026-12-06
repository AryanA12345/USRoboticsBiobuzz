//package org.firstinspires.ftc.teamcode.Auto;
//
//import static com.pedropathing.api.Paths.*;
//
//import com.pedropathing.api.Paths;
//
//import com.pedropathing.api.PoseFactory;
//import com.pedropathing.follower.Follower;
//import com.pedropathing.math.Pose;
//import com.pedropathing.paths.Path;
//import com.pedropathing.ivy.Command;
//import com.pedropathing.ivy.Scheduler;
//import static com.pedropathing.ivy.Scheduler.schedule;
//import static com.pedropathing.ivy.commands.Commands.*;
//import static com.pedropathing.ivy.groups.Groups.parallel;
//import static com.pedropathing.ivy.groups.Groups.sequential;
//import static com.pedropathing.ivy.pedro.PedroCommands.follow;
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
//import com.pedropathing.paths.interpolator.Interpolator;
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorSimple;
//import com.qualcomm.robotcore.hardware.Servo;
//import com.skeletonarmy.marrow.prompts.Prompter;
//import com.skeletonarmy.marrow.prompts.ValuePrompt;
//
//import org.firstinspires.ftc.teamcode.helper.Launcher;
//import org.firstinspires.ftc.teamcode.helper.OpModeStorage;
//import org.firstinspires.ftc.teamcode.pedro.Constants;
//
//@Autonomous(name = "FlowerAuto", group = "Autonomous")
//public class FlowerAuto extends LinearOpMode {
//
//    private Follower follower;
//    private Launcher launcher;
//
//    private final PoseFactory poseFactory = PoseFactory.degrees();
//
//    private final Pose originalPos = poseFactory.of(9.3,131.5, 0);
//
//    private final Pose start = poseFactory.of(54.8241, 9.1829, 90);
//    private final Pose point1 = poseFactory.of(55.891, 12.3049, -88.2174);
//    private final Pose point1Segment1Heading = poseFactory.of(55.891, 12.3049, 270);
//    private final Pose point1Segment2Target = poseFactory.of(54.5, 57, 0);
//    private final Pose point2 = poseFactory.of(9.0021, 9.0491, -90);
//    private final Pose point2Control1 = poseFactory.of(22.967, 46.7774, 0);
//    private final Pose point2Segment1Heading = poseFactory.of(9.0021, 9.0491, 270);
//    private final Pose point2Segment2Start = poseFactory.of(9.0021, 9.0491, -90);
//    private final Pose point2Segment2End = poseFactory.of(9.0021, 9.0491, 270);
//    private final Pose point2Segment3Heading = poseFactory.of(9.0021, 9.0491, -90);
//    private final Pose point3 = poseFactory.of(60.3467, 36.4895, -270);
//    private final Pose point3Control1 = poseFactory.of(61.1441, 15.4866, 0);
//    private final Pose point3Segment1Heading = poseFactory.of(66.29, 36.6858, 270);
//    private final Pose point3Segment2Start = poseFactory.of(66.29, 36.6858, -90);
//    private final Pose point3Segment2End = poseFactory.of(66.29, 36.6858, 90);
//    private final Pose point4 = poseFactory.of(66.29, 88.8708, 90);
//    private final Pose point5 = poseFactory.of(31.3005, 127.7061, 126.7959);
//    private final Pose point5Control1 = poseFactory.of(64.6735, 101.9397, 0);
//    private final Pose point5Control2 = poseFactory.of(51.5925, 106.0281, 0);
//    private final Pose point5Control3 = poseFactory.of(47.2902, 119.6069, 0);
//    private final Pose point5Segment2Target = poseFactory.of(61, 88, 0);
//    //
//    //private final Pose point6 = poseFactory.of(49.2393, 129.7829, 107.8078);
//    //private final Pose point6Control1 = poseFactory.of(54.7469, 104.043, 0);
//    //private final Pose point6Segment1Target = poseFactory.of(62.5, 88.5, 0);
//    //
//    //private final Pose point6 = poseFactory.of(17.0921, 117.658, 147.2941);
//    //private final Pose point6Control1 = poseFactory.of(39.235, 110.1131, 0);
////    private final Pose point6Control1 = poseFactory.of(39.235, 110.1131, 0);
////    private final Pose point6Segment1Target = poseFactory.of(62.5, 88.5, 0);
////    private final Pose point6Segment2Start = poseFactory.of(23.2852, 112.4645, 144.5912);
////    private final Pose point6Segment2End = poseFactory.of(23.2852, 112.4645, 110);
//    private final Pose point6 = poseFactory.of(26.6025, 110.4811, 110);
//    private final Pose point6Control1 = poseFactory.of(39.235, 110.1131, 0);
//    private final Pose point6Segment1Target = poseFactory.of(62.5, 88.5, 0);
//    private final Pose point6Segment2Start = poseFactory.of(26.6025, 110.4811, 143.1021);
//    private final Pose point6Segment2End = poseFactory.of(26.6025, 110.4811, 110);
//    private final Pose point7 = poseFactory.of(10.2468, 47.4569, 180);
//    private final Pose point7Control1 = poseFactory.of(15.3277, 99.041, 0);
//    private final Pose point7Control2 = poseFactory.of(42.5517, 55.7283, 0);
//    private final Pose point7Segment1Target = poseFactory.of(46, 139, 0);
//    private final Pose point7Segment2Start = poseFactory.of(10.2468, 47.4569, 69.2631);
//    private final Pose point7Segment2End = poseFactory.of(10.2468, 47.4569, 180);
//    private final Pose point8 = poseFactory.of(14.1948, 116.8291, 157.7073);
//    private final Pose point8Control1 = poseFactory.of(54.4988, 123.3861, 0);
//    private final Pose point8Segment1Target = poseFactory.of(1.75, 46.5, 0);
//    private final Pose point8Segment2Start = poseFactory.of(14.1948, 116.8291, -136.7676);
//    private final Pose point8Segment2End = poseFactory.of(14.1948, 116.8291, 150);
//    private final Pose point8Segment3Target = poseFactory.of(65, 96, 0);
//    /*
//    private final Pose start = poseFactory.of(54.8241, 9.1829, 90);
//    private final Pose point1 = poseFactory.of(55.891, 12.3049, -88.2174);
//    private final Pose point1Segment1Heading = poseFactory.of(55.891, 12.3049, 270);
//    private final Pose point1Segment2Target = poseFactory.of(54.5, 57, 0);
//    private final Pose point2 = poseFactory.of(9.1767, 14.5665, -90);
//    private final Pose point2Control1 = poseFactory.of(22.967, 46.7774, 0);
//    private final Pose point2Segment1Heading = poseFactory.of(9.1767, 14.5665, 270);
//    private final Pose point2Segment2Start = poseFactory.of(9.1767, 14.5665, -90);
//    private final Pose point2Segment2End = poseFactory.of(9.1767, 14.5665, 270);
//    private final Pose point2Segment3Heading = poseFactory.of(9.1767, 14.5665, -90);
//    private final Pose point3 = poseFactory.of(66.1282, 36.7428, -270);
//    private final Pose point3Control1 = poseFactory.of(61.1441, 15.4866, 0);
//    private final Pose point3Segment1Heading = poseFactory.of(66.1282, 36.7428, 270);
//    private final Pose point3Segment2Start = poseFactory.of(66.1282, 36.7428, -90);
//    private final Pose point3Segment2End = poseFactory.of(66.1282, 36.7428, 90);
//    private final Pose point4 = poseFactory.of(66.0378, 88.9323, 90);
//    private final Pose point5 = poseFactory.of(31.3005, 127.7061, 126.7959);
//    private final Pose point5Control1 = poseFactory.of(64.6735, 101.9397, 0);
//    private final Pose point5Control2 = poseFactory.of(51.5925, 106.0281, 0);
//    private final Pose point5Control3 = poseFactory.of(47.2902, 119.6069, 0);
//    private final Pose point5Segment2Target = poseFactory.of(61, 88, 0);
////    private final Pose point6 = poseFactory.of(26.6025, 110.4811, 110);
////    private final Pose point6Control1 = poseFactory.of(39.235, 110.1131, 0);
////    private final Pose point6Segment1Target = poseFactory.of(62.5, 88.5, 0);
////    private final Pose point6Segment2Start = poseFactory.of(26.6025, 110.4811, 143.1021);
////    private final Pose point6Segment2End = poseFactory.of(26.6025, 110.4811, 110);
//    private final Pose point6 = poseFactory.of(21.0372, 111.4391, 0);
//    private final Pose point6Control1 = poseFactory.of(39.235, 110.1131, 0);
//    private final Pose point6Segment1Target = poseFactory.of(62.5, 88.5, 0);
//    private final Pose point6Segment2Start = poseFactory.of(21.0372, 111.4391, 146.7658);
//    private final Pose point6Segment2End = poseFactory.of(21.0372, 111.4391, 0);
//
//     */
//
//    private Path path3 = path3();
//    private Path path4 = path4();
//    private Path path5 = path5();
//
//    private double delay = 0;
//
//    private Prompter prompter;
//
//
//
//
//    public void onPromptsComplete() {
//        //team = prompter.get("alliance");
//        delay = prompter.get("delay");
//
//
//        //telemetry.addData("Selected Alliance", team);
//        telemetry.addData("Selected Delay", delay);
//        telemetry.update();
//    }
//
//
//    // Autonomous routine
//
//    //private DcMotor intake;
//    private Servo parkArm;
//
//    public Command autoRoutine(DcMotor intake, Servo parkArm, /*Servo flowerIntake,*/ Launcher launcher) {
//        Command timedIntake = sequential(
//                instant(() -> intake.setPower(1.0)),
//                waitMs(2000)//,
//                //instant(() -> intake.setPower(0.0))
//        );
//        Command releaseIntake = sequential(
//                instant(() -> intake.setPower(-1.0)),
//                waitMs(1000),
//                instant(() -> intake.setPower(1.0))
//        );
//
//        Command waitTimedIntake = sequential(
//                waitMs(2500),
//                instant(() -> intake.setPower(1.0)),
//                waitMs(2000)//,
//                //instant(() -> intake.setPower(0.0))
//        );
//
//        return sequential(
//                instant(launcher::spinUp),
//                releaseIntake,
//                //instant(()->intake.setPower(1.0)),
//                follow(follower, path1()),
//                launcher.getShootCommand(),
//
//                // Run path 2 and intake timing together
//                parallel(
//                        follow(follower, path2())
//                        //waitTimedIntake
//                ),
//                timedIntake,
//
//                // Chained paths 3, 4, 5
//                follow(follower, chainedPath()),
//                launcher.getShootCommand(),
//
//                //instant(() -> flowerIntake.setPosition(1.0)),
//
//                follow(follower, path6()),//,
//                instant(()->parkArm.setPosition(1.0)),
//                instant(()->intake.setPower(0.0))
//                /*timedIntake,
//                launcher.getShootCommand(),
//
//                follow(follower, path7()),
//                timedIntake,
//
//                // Path 8 followed by delayed servo reset and final shoot
//                follow(follower, path8()),
//                sequential(
//                        waitMs(2000)//,
//                        //instant(() -> flowerIntake.setPosition(0.0))
//                ),
//                launcher.getShootCommand()
//
//                 */
//        );
//    }
//
//    @Override
//    public void runOpMode() {
//        Scheduler.reset();
//        follower = Constants.create(hardwareMap);
//        follower.setPose(originalPos);
//        follower.update();
//        DcMotor intake = hardwareMap.get(DcMotor.class, "intake");
//        intake.setDirection(DcMotorSimple.Direction.REVERSE);
//        //Servo flowerIntake = hardwareMap.get(Servo.class, "flowerIntake");
//        Servo parkArm = hardwareMap.get(Servo.class, "parkArm");
//        launcher = new Launcher(hardwareMap);
//        prompter = new Prompter(this);
//
//        prompter.prompt("delay", new ValuePrompt<>("Start Delay", Double.class, 0.0, 30.0, 0.0, 1.0))
//                .showSummary()
//                .onComplete(this::onPromptsComplete);
//
//        while (!isStarted() && !isStopRequested()) {
//            prompter.run();
//            follower.update();
//        }
//        parkArm.setPosition(0.0);
//
//        waitForStart();
//        schedule(autoRoutine(intake, parkArm, /*flowerIntake,*/ launcher));
//
//        while (opModeIsActive()) {
//            OpModeStorage.autonomousEndPose = follower.pose();
//            follower.update();
//            Scheduler.execute();
//
//            telemetry.addData("x", follower.pose().x());
//            telemetry.addData("y", follower.pose().y());
//            telemetry.addData("heading", Math.toDegrees(follower.pose().heading()));
//
//            if (follower.currentPath() != null) {
//                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
//                telemetry.addData("Path number", follower.pathIndex());
//            }
//
//            telemetry.update();
//            //OpModeStorage.autonomousEndPose = follower.pose();
//        }
//        //OpModeStorage.autonomousEndPose = follower.pose();
//    }
//
//    public Path path1() {
//        return Paths.line(/*start*/follower.pose(), point1).heading(Interpolator.piecewise().until(0.1268, Interpolator.constant(point1Segment1Heading)).until(1, Interpolator.facingPoint(point1Segment2Target).reverse()));
//    }
//
//    public Path path2() {
//        return Paths.curve(point1, point2Control1, point2).heading(Interpolator.piecewise().until(0.1306, Interpolator.constant(point2Segment1Heading)).until(0.5501, Interpolator.linear(point2Segment2Start, point2Segment2End)).until(1, Interpolator.constant(point2Segment3Heading)));
//    }
//
//    public Path path3() {
//        return Paths.curve(point2, point3Control1, point3).heading(Interpolator.piecewise().until(0.193, Interpolator.constant(point3Segment1Heading)).until(1, Interpolator.linear(point3Segment2Start, point3Segment2End)));
//    }
//
//    public Path path4() {
//        return Paths.line(point3, point4).constant(point4);
//    }
//
//    public Path path5() {
//        return Paths.curve(point4, point5Control1, point5Control2, point5Control3, point5).heading(Interpolator.piecewise().until(0.7151, Interpolator.tangent).until(1, Interpolator.facingPoint(point5Segment2Target).reverse()));
//    }
//
//    /*public Path path6() {
//        return Paths.curve(point5, point6Control1, point6).heading(Interpolator.piecewise().until(1, Interpolator.facingPoint(point6Segment1Target).reverse()));
//    }
//     */
//    public Path path6() {
//        return Paths.curve(point5, point6Control1, point6).heading(Interpolator.piecewise().until(1, Interpolator.facingPoint(point6Segment1Target).reverse()));
//    }
//
////    public Path path6() {
////        return Paths.curve(point5, point6Control1, point6).heading(Interpolator.piecewise().until(0.7647, Interpolator.facingPoint(point6Segment1Target).reverse()).until(1, Interpolator.linear(point6Segment2Start, point6Segment2End)));
////    }
//    //public Path path6() {
//   //     return Paths.curve(point5, point6Control1, point6).heading(Interpolator.piecewise().until(0.7647, Interpolator.facingPoint(point6Segment1Target).reverse()).until(1, Interpolator.linear(point6Segment2Start, point6Segment2End)));
//   // }
//
//    /*public Path path7() {
//        return Paths.curve(point6, point7Control1, point7Control2, point7).heading(Interpolator.piecewise().until(0.1319, Interpolator.facingPoint(point7Segment1Target)).until(1, Interpolator.linear(point7Segment2Start, point7Segment2End)));
//    }
//
//    public Path path8() {
//        return Paths.curve(point7, point8Control1, point8).heading(Interpolator.piecewise().until(0.1892, Interpolator.facingPoint(point8Segment1Target)).until(0.75, Interpolator.linear(point8Segment2Start, point8Segment2End)).until(1, Interpolator.facingPoint(point8Segment3Target).reverse()));
//    }
//
//     */
//    public Path chainedPath(){
//        return Paths.path(path3,path4,path5);
//    }
//}
package org.firstinspires.ftc.teamcode.Auto;

import static com.pedropathing.api.Paths.*;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.skeletonarmy.marrow.prompts.Prompter;
import com.skeletonarmy.marrow.prompts.ValuePrompt;

import org.firstinspires.ftc.teamcode.helper.Launcher;
import org.firstinspires.ftc.teamcode.helper.OpModeStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "FlowerAuto", group = "Autonomous")
public class FlowerAuto extends LinearOpMode {

    private Follower follower;
    private Launcher launcher;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose originalPos = poseFactory.of(9.3,131.5, 0);

    private final Pose start = poseFactory.of(54.8241, 9.1829, 90);
    private final Pose point1 = poseFactory.of(55.891, 12.3049, -88.2174);
    private final Pose point1Segment1Heading = poseFactory.of(55.891, 12.3049, 270);
    private final Pose point1Segment2Target = poseFactory.of(54.5, 57, 0);
    private final Pose point2 = poseFactory.of(9.0021, 9.0491, -90);
    private final Pose point2Control1 = poseFactory.of(22.967, 46.7774, 0);
    private final Pose point2Segment1Heading = poseFactory.of(9.0021, 9.0491, 270);
    private final Pose point2Segment2Start = poseFactory.of(9.0021, 9.0491, -90);
    private final Pose point2Segment2End = poseFactory.of(9.0021, 9.0491, 270);
    private final Pose point2Segment3Heading = poseFactory.of(9.0021, 9.0491, -90);
    private final Pose point3 = poseFactory.of(60.3467, 36.4895, -270);
    private final Pose point3Control1 = poseFactory.of(61.1441, 15.4866, 0);
    private final Pose point3Segment1Heading = poseFactory.of(66.29, 36.6858, 270);
    private final Pose point3Segment2Start = poseFactory.of(66.29, 36.6858, -90);
    private final Pose point3Segment2End = poseFactory.of(66.29, 36.6858, 90);
    private final Pose point4 = poseFactory.of(66.29, 88.8708, 90);
    private final Pose point5 = poseFactory.of(31.3005, 127.7061, 126.7959);
    private final Pose point5Control1 = poseFactory.of(64.6735, 101.9397, 0);
    private final Pose point5Control2 = poseFactory.of(51.5925, 106.0281, 0);
    private final Pose point5Control3 = poseFactory.of(47.2902, 119.6069, 0);
    private final Pose point5Segment2Target = poseFactory.of(61, 88, 0);
    /*
    private final Pose point6 = poseFactory.of(49.2393, 129.7829, 107.8078);
    private final Pose point6Control1 = poseFactory.of(54.7469, 104.043, 0);
    private final Pose point6Segment1Target = poseFactory.of(62.5, 88.5, 0);
    */
    private final Pose point6 = poseFactory.of(17.0921, 117.658, 147.2941);
    private final Pose point6Control1 = poseFactory.of(39.235, 110.1131, 0);
    private final Pose point6Segment1Target = poseFactory.of(62.5, 88.5, 0);
    private final Pose point7 = poseFactory.of(10.2468, 47.4569, 180);
    private final Pose point7Control1 = poseFactory.of(15.3277, 99.041, 0);
    private final Pose point7Control2 = poseFactory.of(42.5517, 55.7283, 0);
    private final Pose point7Segment1Target = poseFactory.of(46, 139, 0);
    private final Pose point7Segment2Start = poseFactory.of(10.2468, 47.4569, 69.2631);
    private final Pose point7Segment2End = poseFactory.of(10.2468, 47.4569, 180);
    private final Pose point8 = poseFactory.of(14.1948, 116.8291, 157.7073);
    private final Pose point8Control1 = poseFactory.of(54.4988, 123.3861, 0);
    private final Pose point8Segment1Target = poseFactory.of(1.75, 46.5, 0);
    private final Pose point8Segment2Start = poseFactory.of(14.1948, 116.8291, -136.7676);
    private final Pose point8Segment2End = poseFactory.of(14.1948, 116.8291, 150);
    private final Pose point8Segment3Target = poseFactory.of(65, 96, 0);

    private Path path3 = path3();
    private Path path4 = path4();
    private Path path5 = path5();

    private double delay = 0;

    private Prompter prompter;




    public void onPromptsComplete() {
        //team = prompter.get("alliance");
        delay = prompter.get("delay");


        //telemetry.addData("Selected Alliance", team);
        telemetry.addData("Selected Delay", delay);
        telemetry.update();
    }


    // Autonomous routine

    //private DcMotor intake;
    //private Servo flowerIntake;

    public Command autoRoutine(DcMotor intake, /*Servo flowerIntake,*/ Launcher launcher) {
        Command timedIntake = sequential(
                instant(() -> intake.setPower(1.0)),
                waitMs(2000)//,
                //instant(() -> intake.setPower(0.0))
        );

        Command waitTimedIntake = sequential(
                waitMs(2500),
                instant(() -> intake.setPower(1.0)),
                waitMs(2000)//,
                //instant(() -> intake.setPower(0.0))
        );

        return sequential(
                instant(launcher::spinUp),
                instant(()->intake.setPower(1.0)),
                follow(follower, path1()),
                launcher.getShootCommand(),

                // Run path 2 and intake timing together
                parallel(
                        follow(follower, path2())
                        //waitTimedIntake
                ),
                timedIntake,

                // Chained paths 3, 4, 5
                follow(follower, chainedPath()),
                launcher.getShootCommand(),

                //instant(() -> flowerIntake.setPosition(1.0)),

                follow(follower, path6()),//,
                instant(()->intake.setPower(0.0))
                /*timedIntake,
                launcher.getShootCommand(),

                follow(follower, path7()),
                timedIntake,

                // Path 8 followed by delayed servo reset and final shoot
                follow(follower, path8()),
                sequential(
                        waitMs(2000)//,
                        //instant(() -> flowerIntake.setPosition(0.0))
                ),
                launcher.getShootCommand()

                 */
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(originalPos);
        follower.update();
        DcMotor intake = hardwareMap.get(DcMotor.class, "intake");
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        //Servo flowerIntake = hardwareMap.get(Servo.class, "flowerIntake");
        launcher = new Launcher(hardwareMap);
        prompter = new Prompter(this);

        prompter.prompt("delay", new ValuePrompt<>("Start Delay", Double.class, 0.0, 30.0, 0.0, 1.0))
                .showSummary()
                .onComplete(this::onPromptsComplete);

        while (!isStarted() && !isStopRequested()) {
            prompter.run();
            follower.update();
        }

        waitForStart();
        schedule(autoRoutine(intake, /*flowerIntake,*/ launcher));

        while (opModeIsActive()) {
            OpModeStorage.autonomousEndPose = follower.pose();
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", Math.toDegrees(follower.pose().heading()));

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
            //OpModeStorage.autonomousEndPose = follower.pose();
        }
        //OpModeStorage.autonomousEndPose = follower.pose();
    }

    public Path path1() {
        return Paths.line(/*start*/follower.pose(), point1).heading(Interpolator.piecewise().until(0.1268, Interpolator.constant(point1Segment1Heading)).until(1, Interpolator.facingPoint(point1Segment2Target).reverse()));
    }

    public Path path2() {
        return Paths.curve(point1, point2Control1, point2).heading(Interpolator.piecewise().until(0.1306, Interpolator.constant(point2Segment1Heading)).until(0.5501, Interpolator.linear(point2Segment2Start, point2Segment2End)).until(1, Interpolator.constant(point2Segment3Heading)));
    }

    public Path path3() {
        return Paths.curve(point2, point3Control1, point3).heading(Interpolator.piecewise().until(0.193, Interpolator.constant(point3Segment1Heading)).until(1, Interpolator.linear(point3Segment2Start, point3Segment2End)));
    }

    public Path path4() {
        return Paths.line(point3, point4).constant(point4);
    }

    public Path path5() {
        return Paths.curve(point4, point5Control1, point5Control2, point5Control3, point5).heading(Interpolator.piecewise().until(0.7151, Interpolator.tangent).until(1, Interpolator.facingPoint(point5Segment2Target).reverse()));
    }

    /*public Path path6() {
        return Paths.curve(point5, point6Control1, point6).heading(Interpolator.piecewise().until(1, Interpolator.facingPoint(point6Segment1Target).reverse()));
    }
     */
    public Path path6() {
        return Paths.curve(point5, point6Control1, point6).heading(Interpolator.piecewise().until(1, Interpolator.facingPoint(point6Segment1Target).reverse()));
    }

    public Path path7() {
        return Paths.curve(point6, point7Control1, point7Control2, point7).heading(Interpolator.piecewise().until(0.1319, Interpolator.facingPoint(point7Segment1Target)).until(1, Interpolator.linear(point7Segment2Start, point7Segment2End)));
    }

    public Path path8() {
        return Paths.curve(point7, point8Control1, point8).heading(Interpolator.piecewise().until(0.1892, Interpolator.facingPoint(point8Segment1Target)).until(0.75, Interpolator.linear(point8Segment2Start, point8Segment2End)).until(1, Interpolator.facingPoint(point8Segment3Target).reverse()));
    }
    public Path chainedPath(){
        return Paths.path(path3,path4,path5);
    }
}