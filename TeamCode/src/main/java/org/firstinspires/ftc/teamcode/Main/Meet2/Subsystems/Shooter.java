package org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Main.Constants.HW_CONSTANTS;

public class Shooter
{
    private final DcMotorEx flywheel;

    public Shooter(HardwareMap hwMap)
    {
        flywheel = hwMap.get(DcMotorEx.class, HW_CONSTANTS.SHOOTER_MOTOR);
        flywheel.setVelocityPIDFCoefficients(500, 0, 250, 11.22);
    }

    public void spinUp(double v)
    {
        flywheel.setVelocityPIDFCoefficients(500, 0, 250, 11.22);
        flywheel.setVelocity(v);
    }

    public void spinDown()
    {
        flywheel.setPower(0);
    }

    public double getVelocity() {return flywheel.getVelocity();}

    public Command SpinUp(double velocity)
    {
        return Command.build()
                .setStart(() -> spinUp(velocity))
                .setDone(() -> Math.abs(velocity - getVelocity()) <= 50);
    }

    public Command SpinDown()
    {
        return Command.build()
                .setStart(this::spinDown)
                .setDone(() -> true);

    }
}
