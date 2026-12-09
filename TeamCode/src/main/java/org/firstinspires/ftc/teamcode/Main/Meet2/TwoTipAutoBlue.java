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
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.pedro.PedroCommands.hold;

import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.Main.Constants.AllianceColors;
import org.firstinspires.ftc.teamcode.Main.Constants.AutoPassthrough;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Gate;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Turret;
import org.firstinspires.ftc.teamcode.Main.Pedro.Constants;

@Autonomous(name = "2 Tip Blue", group = "Autonomous", preselectTeleOp = "DriveM1")
public class TwoTipAutoBlue extends OpMode {

    private Follower follower;

    private Gate gateCmds;
    private Shooter shooterCmds;
    private Intake intakeCmds;
    private Turret turretCmds;

    boolean shooting = false;

    @Override
    public void init() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        intakeCmds = new Intake(hardwareMap);
        gateCmds = new Gate(hardwareMap);
        shooterCmds = new Shooter(hardwareMap);
        turretCmds = new Turret(hardwareMap, AllianceColors.ALLIANCE_BLUE);

        gateCmds.closeGate();
        turretCmds.update(follower.pose(), 0, true);
        intakeCmds.pollinatorUp();

        AutoPassthrough.alliance = AllianceColors.ALLIANCE_BLUE;
        AutoPassthrough.lastPos = start;

        shooterCmds.spinDown();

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

        turretCmds.update(follower.pose(), 0, shooting);
//        intakeCmds.update(shooting);



        telemetry.addData("x", follower.pose().x());
        telemetry.addData("y", follower.pose().y());
        telemetry.addData("heading", Math.toDegrees(follower.pose().heading()));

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
                instant(() -> shooterCmds.spinUp(1050)),
                follow(follower, path1()),

                instant(() -> shooting = true),
                shooterCmds.SpinUp(1050),
                gateCmds.Open(),
                pause(100),
                intakeCmds.Front(true, false),
                intakeCmds.Back(true, false),
                pause(800),
                shooterCmds.SpinDown(),
                intakeCmds.Front(false, false),
                intakeCmds.Back(false, false),
                gateCmds.Close(),
                instant(() -> shooting = false),

                follow(follower, path2()),
                intakeCmds.Pollinator(false),
                intakeCmds.Front(true, false),
                intakeCmds.Back(true, false),
                pause(250),
                follow(follower, path3()),
                pause(1500),
                intakeCmds.Front(false, false),
                intakeCmds.Back(false, false),
                parallel(
                        follow(follower, path4()),
                        sequential(
                                pause(750),
                                instant(() -> shooterCmds.spinUp(1050))
                        )
                ),

                instant(() -> shooting = true),
                shooterCmds.SpinUp(1055),
                gateCmds.Open(),
                pause(100),
                intakeCmds.Front(true, false),
                intakeCmds.Back(true, false),
                pause(800),
                shooterCmds.SpinUp(1070),
                follow(follower, path5()),
                pause(2000),
                shooterCmds.SpinDown(),
                intakeCmds.Front(false, false),
                intakeCmds.Back(false, false),
                gateCmds.Close(),
                instant(() -> shooting = false),
                parallel(
                        follow(follower, path6()),
                        sequential(
                                pause(250),
                                intakeCmds.Pollinator(true)
                        )
                ),
                pause(1000),
                instant(this::requestOpModeStop)
        );
    }

    //START OF AUTO CRAP

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(80, 132, 90);
    private final Pose path1 = poseFactory.of(80, 115, 90);
    private final Pose point2Start = poseFactory.of(80, 113, 0);
    private final Pose point2 = poseFactory.of(120, 93, 90);
    private final Pose point3 = poseFactory.of(126.25, 93, 0);
    private final Pose point4 = poseFactory.of(92.8, 20, 270);
    private final Pose point4Control1 = poseFactory.of(112, 77, 0);
    private final Pose point4Control2 = poseFactory.of(128, 64, 0);
    private final Pose point5 = poseFactory.of(93.5, 14.5, 270);
    private final Pose point6Start = poseFactory.of(93.5, 14.5, 270);
    private final Pose point6 = poseFactory.of(131, 18.5, 0);
    private final Pose point6Control1 = poseFactory.of(91, 31.5, 0);


    public Path path1() {
        return Paths.line(start, path1).constant(path1);
    }

    public Path path2() {
        return Paths.line(point2Start, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).constant(point3);
    }

    public Path path4() {
        return Paths.curve(point3, point4Control1, point4Control2, point4).linear(point3, point4);
    }

    public Path path5() {
        return Paths.line(point4, point5).constant(point5);
    }

    public Path path6() {
        return Paths.curve(point6Start, point6Control1, point6).linear(point6Start, point6);
    }

    //END OF AUTO CRAP
}
