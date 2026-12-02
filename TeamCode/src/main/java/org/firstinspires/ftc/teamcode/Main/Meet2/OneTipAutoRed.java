package org.firstinspires.ftc.teamcode.Main.Meet2;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.Main.Constants.AllianceColors;
import org.firstinspires.ftc.teamcode.Main.Constants.AutoPassthrough;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Gate;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Main.Pedro.Constants;

@Autonomous(name = "1 Tip Red", group = "Autonomous", preselectTeleOp = "DriveM1")
public class OneTipAutoRed extends OpMode {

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

        AutoPassthrough.alliance = AllianceColors.ALLIANCE_RED;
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

        telemetry.addData("X: ", follower.pose().x());
        telemetry.addData("Y: ", follower.pose().y());
        telemetry.addData("Heading: ", follower.pose().heading());

        if (follower.currentPath() != null) {
            telemetry.addLine();
            telemetry.addData("Current path distance remaining: ", follower.distanceToEndpoint());
            telemetry.addData("Path number: ", follower.pathIndex());
        }

        telemetry.update();
        AutoPassthrough.lastPos = follower.pose();
    }

    private Command pause(double s)
    {
        return waitMs(s);
    }

    public Command autoRoutine() {
        return sequential(
                follow(follower, path1()),
                shooterCmds.SpinUp(1080),
                gateCmds.Open(),
                pause(1000),
                gateCmds.Kick(),
                pause(500),
                shooterCmds.SpinDown(),
                gateCmds.Close(),
                intakeCmds.Front(false, true),
                intakeCmds.Back(false, true),
                follow(follower, path2())
        );
    }

    //START OF AUTO CRAP

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(60, 11, -90);
    private final Pose point1 = poseFactory.of(60, 25, -90);
    private final Pose point2 = poseFactory.of(13.5364, 93.8797, -94.3751);
    private final Pose point2Control1 = poseFactory.of(9.3585, 39.273, 0);

    public Path path1() {
        return Paths.line(start, point1).constant(point1);
    }

    public Path path2() {
        return Paths.curve(point1, point2Control1, point2).reverseTangent();
    }

    //END OF AUTO CRAP
}
