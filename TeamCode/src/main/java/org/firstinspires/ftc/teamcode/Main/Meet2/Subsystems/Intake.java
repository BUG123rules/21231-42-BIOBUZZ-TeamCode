package org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems;

import com.pedropathing.ivy.Command;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Main.Constants.HW_CONSTANTS;

public class Intake
{
    private final DcMotor intakeFront;
    private final DcMotor intakeBack;
    private final RevColorSensorV3 dist;

    private boolean reverse;

    private ElapsedTime hitTimer = new ElapsedTime();
    private boolean hitPrevious = false;

    public Intake(HardwareMap hwMap)
    {
        intakeFront = hwMap.get(DcMotor.class, HW_CONSTANTS.INTAKE_FRONT);
        intakeBack = hwMap.get(DcMotorEx.class, HW_CONSTANTS.INTAKE_BACK);
        dist = hwMap.get(RevColorSensorV3.class, HW_CONSTANTS.COLOR_SENSE);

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
        if (Math.abs(intakeFront.getPower()) >= 0.5) frontOff();
        else if (reverse) frontReverse();
        else frontForward();
    }

    public void toggleBack()
    {
        if (Math.abs(intakeBack.getPower()) >= 0.5) backOff();
        else if (reverse) backReverse();
        else backForward();
    }

//    public boolean[] checkHit()
//    {
//        double distance = dist.getDistance(DistanceUnit.MM);
//        if (distance < 72 && !hitPrevious)
//        {
//            hitPrevious = true;
//            //hitTimer.reset();
//            return new boolean[] {true, false};
//        }
////        else if (distance < 72 && hitTimer.seconds() >= 0.15)
////        {
////            return new boolean[] {true, true};
////        }
////        else if (distance < 72) return new boolean[] {true, false};
//        else if (distance > 72 && hitPrevious)
//        {
//            hitPrevious = false;
//            return new boolean[] {false, true};
//        }
//        else return new boolean[] {false, false};
//    }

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
