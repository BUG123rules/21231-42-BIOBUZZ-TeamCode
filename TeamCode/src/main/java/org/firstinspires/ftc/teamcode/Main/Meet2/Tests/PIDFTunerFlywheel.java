package org.firstinspires.ftc.teamcode.Main.Meet2.Tests;

import com.bylazar.configurables.PanelsConfigurables;
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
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

        PanelsConfigurables.refreshClass(PIDFTunerFlywheel.class);
        telemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
    }

    public void loop()
    {
        fly.setVelocityPIDFCoefficients(P, I,D,F);
        if (gamepad1.triangleWasPressed())
        {
            fly.setVelocity(200);
        }
        if (gamepad1.crossWasPressed())
        {
            fly.setPower(0);
        }

        telemetry.addData("Set Speed", 200);
        telemetry.addData("Real Speed", fly.getVelocity());
        telemetry.addLine();
        telemetry.addData("Error", fly.getVelocity() - 200);
        telemetry.update();
    }
}
