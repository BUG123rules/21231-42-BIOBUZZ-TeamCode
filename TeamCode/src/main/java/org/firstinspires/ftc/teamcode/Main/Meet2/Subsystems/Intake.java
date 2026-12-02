package org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems;

import com.pedropathing.ivy.Command;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Main.Constants.HW_CONSTANTS;

public class Intake
{
    private final DcMotorEx intakeFront;
    private final DcMotorEx intakeBack;

    private boolean reverse;
    private boolean on;

    private final ElapsedTime currentTimer = new ElapsedTime();
    private final ElapsedTime commandTimer = new ElapsedTime();
    private boolean ballPrev = false;

    int pollen = 0;

    public Intake(HardwareMap hwMap)
    {
        intakeFront = hwMap.get(DcMotorEx.class, HW_CONSTANTS.INTAKE_FRONT);
        intakeBack = hwMap.get(DcMotorEx.class, HW_CONSTANTS.INTAKE_BACK);

        //intakeBack.setDirection(DcMotorSimple.Direction.REVERSE);

        reverse = false;
    }

    public void toggleFront()
    {
        intakeFront.setPower(intakeFront.getPower() != 0 ? 0 : 1);
        commandTimer.reset();
    }

    public void out()
    {
        intakeFront.setPower(-1);
        intakeBack.setPower(-1);
        commandTimer.reset();
    }

    public void in()
    {
        intakeFront.setPower(1);
        intakeBack.setPower(0);
        commandTimer.reset();
    }

    public void update(boolean shooting)
    {
        if (!shooting)
        {
            if (!reverse && commandTimer.milliseconds() > 300) {
                double threshold = 1;
                double current = intakeFront.getCurrent(CurrentUnit.AMPS);

                if (current > threshold && !ballPrev)
                {
                    currentTimer.reset();
                    intakeBack.setPower(1);
                    ballPrev = true;
                }

                if (current < threshold && currentTimer.milliseconds() > 200)
                {
                    intakeBack.setPower(0);
                    ballPrev = false;
                }

                if (currentTimer.milliseconds() > 400 && ballPrev)
                {
                    intakeBack.setPower(0);
                    intakeFront.setPower(0);
                    ballPrev = false;
                }
            }
        }
    }

    public double getFrontPower()
    {
        return intakeFront.getPower();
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
