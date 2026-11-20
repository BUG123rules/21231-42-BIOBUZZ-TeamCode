package org.firstinspires.ftc.teamcode.Main.Meet1;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.bylazar.configurables.PanelsConfigurables;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Main.Constants.AllianceColors;
import org.firstinspires.ftc.teamcode.Main.Constants.AutoPassthrough;
import org.firstinspires.ftc.teamcode.Main.Meet1.Subsystems.Gate;
import org.firstinspires.ftc.teamcode.Main.Meet1.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Main.Meet1.Subsystems.Shooter;
import org.firstinspires.ftc.teamcode.Main.Pedro.Constants;


@TeleOp (name="DriveM1")
public class Drive extends OpMode
{
    private Follower follower;

    private Shooter shootCmds;
    private Intake intakeCmds;
    private Gate gateCmds;

    boolean reverse = false;

    private AllianceColors alliance = AllianceColors.ALLIANCE_BLUE;

    private double velocity = 1080;

    public void init()
    {
        Scheduler.reset();

        follower = Constants.create(hardwareMap);
        shootCmds = new Shooter(hardwareMap);
        intakeCmds = new Intake(hardwareMap);
        gateCmds = new Gate(hardwareMap);

        follower.setPose(AutoPassthrough.lastPos);
        follower.update();

        alliance = AutoPassthrough.alliance;

        //Enable Panels Telemetry
        PanelsConfigurables.refreshClass(Drive.class);
        telemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
    }

    public void start()
    {
        gateCmds.closeGate();
        intakeCmds.frontForward();
        intakeCmds.backForward();
    }

    public void loop()
    {
        Scheduler.execute();
        follower.update();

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

        if (gamepad2.triangleWasPressed()) schedule(shoot());
        if (gamepad2.optionsWasPressed()) intakeCmds.backReverse();
        if (gamepad2.optionsWasReleased()) intakeCmds.backForward();
        if (gamepad1.circleWasPressed()) intakeCmds.toggleFront();
        if (gamepad1.crossWasPressed())
        {
            if (reverse) {intakeCmds.frontForward(); intakeCmds.backForward(); reverse = false;}
            else {intakeCmds.frontReverse(); intakeCmds.backReverse(); reverse = true;}
        }

        if (gamepad2.squareWasPressed()) {intakeCmds.frontOff(); intakeCmds.backOff();}
        if (gamepad2.circleWasPressed()) {intakeCmds.frontOn(); intakeCmds.backForward();}


        telemetry.addData("Set Velocity: ", velocity);
        telemetry.addData("Real Velocity: ", shootCmds.getVelocity());
        telemetry.addData("Error: ", shootCmds.getVelocity() - velocity);
        telemetry.addData("Alliance: ", alliance);
        telemetry.addData("Pose: ", follower.pose());
        telemetry.update();
    }

    private Command pause(double s)
    {
        return waitMs(s);
    }

    private Command shoot()
    {
        return sequential(
                intakeCmds.Back(true, false),
                intakeCmds.Front(true, false),
                shootCmds.SpinUp(velocity),
                gateCmds.Open(),
                pause(200),
                gateCmds.Kick(),
                pause(500),
                gateCmds.Close(),
                shootCmds.SpinDown(),
                intakeCmds.Front(true, false)
        );
    }
}
