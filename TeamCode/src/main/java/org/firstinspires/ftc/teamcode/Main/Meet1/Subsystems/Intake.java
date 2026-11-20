package org.firstinspires.ftc.teamcode.Main.Meet1.Subsystems;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Main.Constants.HW_CONSTANTS;

public class Intake
{
    private final DcMotor intakeFront;
    private final DcMotor intakeBack;

    private boolean reverse;

    public Intake(HardwareMap hwMap)
    {
        intakeFront = hwMap.get(DcMotor.class, HW_CONSTANTS.INTAKE_FRONT);
        intakeBack = hwMap.get(DcMotorEx.class, HW_CONSTANTS.INTAKE_BACK);

        //intakeBack.setDirection(DcMotorSimple.Direction.REVERSE);

        reverse = false;
    }

    public void frontForward()
    {
        reverse = false;
        intakeFront.setPower(1);
    }

    public void frontReverse()
    {
        reverse = true;
        intakeFront.setPower(-1);
    }

    public void backReverse()
    {
        intakeBack.setPower(-1);
    }

    public void backForward()
    {
        intakeBack.setPower(1);
    }

    public void frontOn() {intakeFront.setPower(reverse ? -1 : 1);}

    public void frontOff() {intakeFront.setPower(0);}

    public void backOff() {intakeBack.setPower(0);}

    public void toggleFront()
    {
        if (Math.abs(intakeFront.getPower()) > 0.5) frontOff();
        else if (reverse) frontReverse();
        else frontForward();
    }

    public Command Front(boolean on, boolean reverse)
    {
        if (reverse)
        {
            return Command.build()
                    .setStart(() -> intakeFront.setPower(on ? -1 : 0))
                    .setDone(() -> true);
        } else {
            return Command.build()
                    .setStart(() -> intakeFront.setPower(on ? 1 : 0))
                    .setDone(() -> true);
        }


    }

    public Command Back(boolean on, boolean reverse)
    {
        if (reverse)
        {
            return Command.build()
                    .setStart(() -> intakeBack.setPower(on ? -1 : 0))
                    .setDone(() -> true);
        } else {
            return Command.build()
                    .setStart(() -> intakeBack.setPower(on ? 1 : 0))
                    .setDone(() -> true);
        }
    }
}
