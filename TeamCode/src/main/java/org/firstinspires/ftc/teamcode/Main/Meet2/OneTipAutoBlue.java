package org.firstinspires.ftc.teamcode.Main.Meet2;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.pedro.PedroCommands.hold;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.Main.Constants.AllianceColors;
import org.firstinspires.ftc.teamcode.Main.Constants.AutoPassthrough;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Gate;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Main.Pedro.Constants;

@Autonomous(name = "1 Tip Blue", group = "Autonomous", preselectTeleOp = "DriveM1")
public class OneTipAutoBlue extends OpMode {

    private Follower follower;

    private Gate gateCmds;
    private Shooter shooterCmds;
    private Intake intakeCmds;

    @Override
    public void init() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        intakeCmds = new Intake(hardwareMap);
        gateCmds = new Gate(hardwareMap);
        shooterCmds = new Shooter(hardwareMap);

        gateCmds.closeGate();

        AutoPassthrough.alliance = AllianceColors.ALLIANCE_BLUE;
        AutoPassthrough.lastPos = start;

        telemetry.addLine("Auto Ready");
    }

    public void start()
    {
//        intakeCmds.frontReverse();
//        intakeCmds.backForward();

        schedule(autoRoutine());
    }

    public void loop()
    {
        follower.update();
        Scheduler.execute();

        telemetry.addData("x", follower.pose().x());
        telemetry.addData("y", follower.pose().y());
        telemetry.addData("heading", follower.pose().heading());

        if (follower.currentPath() != null) {
            telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
            telemetry.addData("Path number", follower.pathIndex());
        }

        telemetry.update();
    }

    private Command pause(double s)
    {
        return waitMs(s);
    }

    public Command autoRoutine() {
        return sequential(
                //follow(follower, path1()),
                shooterCmds.SpinUp(1080),
                gateCmds.Open(),
                pause(700),
                gateCmds.Kick(),
                pause(500),
                shooterCmds.SpinDown(),
                gateCmds.Close(),
                intakeCmds.Front(false, true),
                intakeCmds.Back(false, true),
                follow(follower, path2())
                //hold(follower)
        );
    }

    //START OF AUTO CRAP

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(60, 11, -90);
    private final Pose point1 = poseFactory.of(60, 25, -90);
    private final Pose point2Start = poseFactory.of(60, 25, -90);
    private final Pose point2 = poseFactory.of(10.1, 10.1, 180);
    private final Pose point2Control1 = poseFactory.of(40.6449, 18.7099, 0);
    private final Pose point3Start = poseFactory.of(10.1, 10.1, 180);
    private final Pose point3 = poseFactory.of(55, 25, -90);
    private final Pose point4Start = poseFactory.of(55, 25, -90);
    private final Pose point4 = poseFactory.of(14.5712, 47.0775, 180);
    private final Pose point4Control1 = poseFactory.of(33.3813, 46.6657, 0);
    private final Pose point5Start = poseFactory.of(14.5712, 47.0775, 180);
    private final Pose point5 = poseFactory.of(55, 115, 90);
    private final Pose point5Control1 = poseFactory.of(25.6952, 121.847, 0);
    private final Pose point6 = poseFactory.of(46.7911, 127.6775, 90);
    private final Pose point7 = poseFactory.of(55, 115, 90);
    private final Pose point8 = poseFactory.of(13.4552, 115.2927, 90);

    public Path path1() {
        return Paths.line(start, point1).linear(start, point1);
    }

    public Path path2() {
        return Paths.curve(point2Start, point2Control1, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.line(point3Start, point3).linear(point3Start, point3);
    }

    public Path path4() {
        return Paths.curve(point4Start, point4Control1, point4).linear(point4Start, point4);
    }

    public Path path5() {
        return Paths.curve(point5Start, point5Control1, point5).linear(point5Start, point5);
    }

    public Path path6() {
        return Paths.line(point5, point6).constant(point6);
    }

    public Path path7() {
        return Paths.line(point6, point7).constant(point7);
    }

    public Path path8() {
        return Paths.line(point7, point8).constant(point8);
    }

    //END OF AUTO CRAP
}
