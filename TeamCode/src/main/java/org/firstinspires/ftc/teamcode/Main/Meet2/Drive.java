package org.firstinspires.ftc.teamcode.Main.Meet2;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.bylazar.configurables.PanelsConfigurables;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Main.Constants.AllianceColors;
import org.firstinspires.ftc.teamcode.Main.Constants.AutoPassthrough;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Gate;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems.Turret;
import org.firstinspires.ftc.teamcode.Main.Pedro.Constants;

import java.util.List;


@TeleOp (name="DriveM2")
public class Drive extends OpMode
{
    private Follower follower;

    private Shooter shootCmds;
    private Intake intakeCmds;
    private Gate gateCmds;
    private Turret turretCmds;

    private AllianceColors alliance = AllianceColors.ALLIANCE_BLUE;

    private boolean shooting = false;

    private double offset = 0;


    public void init()
    {
        Scheduler.reset();

        follower = Constants.create(hardwareMap);
        shootCmds = new Shooter(hardwareMap);
        intakeCmds = new Intake(hardwareMap);
        gateCmds = new Gate(hardwareMap);
        turretCmds = new Turret(hardwareMap, AllianceColors.ALLIANCE_BLUE);

        //follower.setPose(AutoPassthrough.lastPos);
        follower.setPose(new Pose(60, 11, Math.toRadians(270)));
        follower.update();

        alliance = AutoPassthrough.alliance;

        List<LynxModule> hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs)
        {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
        }

        telemetry.setMsTransmissionInterval(500);
    }

    public void start()
    {
        gateCmds.closeGate();
//        intakeCmds.frontForward();
//        intakeCmds.backForward();
    }

    public void loop()
    {
        Scheduler.execute();
        follower.update();
        turretCmds.update(follower.pose(), offset);

//        DrivePowers powers = ManualDrive.fieldCentric(
//                alliance == AllianceColors.ALLIANCE_RED ? -gamepad1.left_stick_x : gamepad1.left_stick_x,
//                alliance == AllianceColors.ALLIANCE_RED ? -gamepad1.left_stick_y : gamepad1.left_stick_y,
//                -gamepad1.right_stick_x,
//                follower.pose().heading()
//        );
//        follower.manual(powers);
        follower.manual(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x
        );

        if (gamepad1.rightBumperWasPressed()) {intakeCmds.toggleFront(); intakeCmds.toggleBack();}
        if (gamepad1.leftBumperWasPressed()) {intakeCmds.frontReverse(); intakeCmds.backReverse();}
        if (gamepad1.leftBumperWasReleased()) {intakeCmds.frontForward(); intakeCmds.backOff();}

        if (gamepad2.triangleWasPressed()) schedule(shoot());
        if (gamepad2.dpadLeftWasPressed()) offset += 1;
        if (gamepad2.dpadRightWasPressed()) offset -= 1;

        telemetry.addData("Pose X", follower.pose().x());
        telemetry.addData("Pose Y", follower.pose().y());
        telemetry.addData("Pose H", Math.toDegrees(follower.pose().heading()));
    }

    private Command pause(double s)
    {
        return waitMs(s);
    }

    private Command shoot()
    {
        return sequential(
                instant(() -> shooting = true),
                shootCmds.SpinUp(1080),
                intakeCmds.Back(true, false),
                intakeCmds.Front(true, false),
                gateCmds.Open(),
                pause(200),
                gateCmds.Kick(),
                pause(500),
                gateCmds.Close(),
                shootCmds.SpinDown(),
                intakeCmds.Front(true, false),
                instant(() -> shooting = false)
        );
    }
}
