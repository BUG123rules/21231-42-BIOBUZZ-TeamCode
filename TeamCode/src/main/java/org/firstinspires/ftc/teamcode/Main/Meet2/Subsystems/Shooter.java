package org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.controller.PIDFController;

import org.firstinspires.ftc.teamcode.Main.Constants.HW_CONSTANTS;

public class Shooter
{
    private final DcMotorEx flywheel;
    private final DcMotorEx secondary;


    public Shooter(HardwareMap hwMap)
    {
        flywheel = hwMap.get(DcMotorEx.class, HW_CONSTANTS.SHOOTER_MOTOR);

        secondary = hwMap.get(DcMotorEx.class, HW_CONSTANTS.SHOOTER_MOTOR_SECONDARY);
        secondary.setDirection(DcMotorSimple.Direction.REVERSE);

        flywheel.setVelocityPIDFCoefficients(90, 0, 0, 11);
        secondary.setVelocityPIDFCoefficients(90, 0, 0,11);
    }

    public void spinUp(double v)
    {
        flywheel.setVelocity(v);
        secondary.setVelocity(v);
    }

    public void spinDown()
    {
        flywheel.setPower(0);
        secondary.setPower(0);
    }

    public double getVelocity() {return flywheel.getVelocity();}

    public Command SpinUp(double velocity)
    {
        return Command.build()
                .setStart(() -> spinUp(velocity))
                .setDone(() -> Math.abs(velocity - getVelocity()) <= 10);
    }

    public Command SpinDown()
    {
        return Command.build()
                .setStart(this::spinDown)
                .setDone(() -> true);

    }
}
