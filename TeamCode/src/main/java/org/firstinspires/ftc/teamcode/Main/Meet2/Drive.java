package org.firstinspires.ftc.teamcode.Main.Meet2;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Main.Constants.AllianceColors;
import org.firstinspires.ftc.teamcode.Main.Constants.AutoPassthrough;
import org.firstinspires.ftc.teamcode.Main.Constants.HW_CONSTANTS;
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

    private Servo rgb;

    private AllianceColors alliance = AllianceColors.ALLIANCE_BLUE;

    private boolean shooting = false;
    private boolean safeToShoot = false;

    private double offset = 0;

    private final ElapsedTime lightTime = new ElapsedTime();
    private final double[] lightQueue = new double[] {0.5, 0.5};

    public void init()
    {
        Scheduler.reset();

        follower = Constants.create(hardwareMap);
        shootCmds = new Shooter(hardwareMap);
        intakeCmds = new Intake(hardwareMap);
        gateCmds = new Gate(hardwareMap);
        turretCmds = new Turret(hardwareMap, AllianceColors.ALLIANCE_BLUE);

        rgb = hardwareMap.get(Servo.class, HW_CONSTANTS.INDICATOR);

        //follower.setPose(AutoPassthrough.lastPos);
        follower.setPose(new Pose(81, 131, Math.toRadians(90)));
        follower.update();

        alliance = AutoPassthrough.alliance;

        List<LynxModule> hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs)
        {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
        }

        telemetry.setMsTransmissionInterval(1000);
        lightTime.reset();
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
        intakeCmds.update(shooting);

        runLight();

        DrivePowers powers = ManualDrive.fieldCentric(
                alliance == AllianceColors.ALLIANCE_RED ? -gamepad1.left_stick_y : gamepad1.left_stick_y,
                alliance == AllianceColors.ALLIANCE_RED ? -gamepad1.left_stick_x : gamepad1.left_stick_x,
                -gamepad1.right_stick_x,
                follower.pose().heading()
        );
        follower.manual(powers);

//        follower.manual(
//                -gamepad1.left_stick_y,
//                -gamepad1.left_stick_x,
//                -gamepad1.right_stick_x
//        );

        if (shooting) turretCmds.update(follower.pose(), offset);

        if (gamepad1.rightBumperWasPressed()) {intakeCmds.toggleFront();}
        if (gamepad1.leftBumperWasPressed()) {intakeCmds.out();}
        if (gamepad1.leftBumperWasReleased()) {intakeCmds.in();}

        if (gamepad2.triangleWasPressed() && safeToShoot) schedule(shoot());
        if (gamepad2.crossWasPressed()) schedule(shoot());
        if (gamepad2.squareWasPressed()) shootCmds.spinUp(1050);
        if (gamepad2.circleWasPressed()) shootCmds.spinDown();
        if (gamepad2.dpadLeftWasPressed()) offset += 1;
        if (gamepad2.dpadRightWasPressed()) offset -= 1;


        if (alliance == AllianceColors.ALLIANCE_RED || alliance == AllianceColors.ALLIANCE_BLUE)
        {
            double minX = (alliance == AllianceColors.ALLIANCE_RED) ? 32 : 67;
            double maxX = (alliance == AllianceColors.ALLIANCE_RED) ? 80 : 104;

            if (follower.pose().x() > minX && follower.pose().x() < maxX)
            {
                double heading = Math.toDegrees(follower.pose().heading());
                if (follower.pose().y() < 72)
                {
                    if (follower.pose().y() > 13 && follower.pose().y() < 28 && heading > 10 && heading < 170)
                        safeToShoot = true;
                } else {
                    if (follower.pose().y() > 108 && follower.pose().y() < 127 && heading > 190 && heading < 350)
                        safeToShoot = true;
                }
            }
        } else safeToShoot = false;

        telemetry.addData("Pose X", follower.pose().x());
        telemetry.addData("Pose Y", follower.pose().y());
        telemetry.addData("Pose H", Math.toDegrees(follower.pose().heading()));
    }

    private void runLight()
    {
        int timer = 500;

        if (intakeCmds.getFrontPower() == 1) lightQueue[0] = 0.5;
        if (intakeCmds.getFrontPower() == -1) lightQueue[0] = 0.722;
        if (intakeCmds.getFrontPower() == 0) lightQueue[0] = 0.28;

//        if (shooting) lightQueue[1] = 0.66;
//        else if (safeToShoot) lightQueue[1] = 0.6;
        lightQueue[1] = lightQueue[0];

        if (lightTime.milliseconds() < timer) rgb.setPosition(lightQueue[0]);
        if (lightTime.milliseconds() > timer) rgb.setPosition(lightQueue[1]);
        if (lightTime.milliseconds() > 2 * timer) lightTime.reset();
    }

    private Command pause(double s)
    {
        return waitMs(s);
    }

    private Command shoot()
    {
        return sequential(
                instant(() -> shooting = true),
                shootCmds.SpinUp(1060),
                gateCmds.Open(),
                pause(250),
                intakeCmds.Back(true, false),
                intakeCmds.Front(true, false),
                pause(1200),
                gateCmds.Close(),
                shootCmds.SpinDown(),
                intakeCmds.Front(true, false),
                instant(() -> shooting = false)
        );
    }
}
