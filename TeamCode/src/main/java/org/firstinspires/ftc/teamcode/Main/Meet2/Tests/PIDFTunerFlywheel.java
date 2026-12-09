package org.firstinspires.ftc.teamcode.Main.Meet2.Tests;

import com.bylazar.configurables.PanelsConfigurables;
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.gamepad.GamepadManager;
import com.bylazar.gamepad.PanelsGamepad;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.seattlesolvers.solverslib.controller.PIDFController;

import org.firstinspires.ftc.teamcode.Main.Constants.HW_CONSTANTS;

@TeleOp(name="Flywheel PIDF Tuner", group="Tests")
@Configurable
public class PIDFTunerFlywheel extends OpMode
{
    private DcMotorEx fly;
    private DcMotorEx fly2;

    private static double P;
    private static double F;

    private static double P1;
    private static double F1;

    double v = 800;

    boolean shooting = false;
    public void init()
    {
        fly = hardwareMap.get(DcMotorEx.class, HW_CONSTANTS.SHOOTER_MOTOR);
        fly2 = hardwareMap.get(DcMotorEx.class, HW_CONSTANTS.SHOOTER_MOTOR_SECONDARY);

        fly.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        fly2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        PanelsConfigurables.refreshClass(PIDFTunerFlywheel.class);
        telemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());
        fly2.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    public void loop()
    {
        fly.setVelocityPIDFCoefficients(P, 0, 0, F);
        fly2.setVelocityPIDFCoefficients(P1, 0, 0,F1);

        if (gamepad1.triangleWasPressed())
        {
            fly.setVelocity(800);
            fly2.setVelocity(800);
            v = 800;
        }
        if (gamepad1.squareWasPressed())
        {
            fly.setVelocity(1050);
            fly2.setVelocity(1050);
            v = 1050;
        }
        if (gamepad1.crossWasPressed())
        {
            fly.setPower(0);
            fly2.setPower(0);
        }

        telemetry.addLine();
        telemetry.addData("Set Speed", v);
        telemetry.addData("Real Speed", fly.getVelocity());
        telemetry.addData("Real Speed 2", fly2.getVelocity());
        telemetry.addLine();
        telemetry.addData("Error", fly.getVelocity() - v);
        telemetry.addLine();
        telemetry.addData("P", P);
        telemetry.addData("F", F);
        telemetry.update();
    }
}
