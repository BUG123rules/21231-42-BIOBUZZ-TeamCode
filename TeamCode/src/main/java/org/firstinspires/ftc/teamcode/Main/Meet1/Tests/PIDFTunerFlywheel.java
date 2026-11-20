package org.firstinspires.ftc.teamcode.Main.Meet1.Tests;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.Main.Constants.HW_CONSTANTS;

@TeleOp(name="Flywheel PIDF Tuner", group="Tests")
@Configurable
public class PIDFTunerFlywheel extends OpMode
{
    private DcMotorEx fly;

    private static double P;
    private static double I;
    private static double D;
    private static double F;

    public void init()
    {
        fly = hardwareMap.get(DcMotorEx.class, HW_CONSTANTS.SHOOTER_MOTOR);

        fly.setVelocityPIDFCoefficients(P, I, D,F);
    }

    public void loop()
    {

        fly.setVelocityPIDFCoefficients(P, I,D,F);
        if (gamepad1.triangleWasPressed())
        {
            fly.setPower(1);
            fly.setVelocity(1080);
        }
        if (gamepad1.crossWasPressed())
        {
            fly.setPower(0);
        }

        telemetry.addData("Set Speed: ", 1080);
        telemetry.addData("Real Speed: ", fly.getVelocity());
        telemetry.addLine();
        telemetry.addData("Error: ", fly.getVelocity() - 1080);
        telemetry.update();
    }
}
