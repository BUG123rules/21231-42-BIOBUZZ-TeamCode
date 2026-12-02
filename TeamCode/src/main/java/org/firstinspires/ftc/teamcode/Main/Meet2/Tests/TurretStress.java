package org.firstinspires.ftc.teamcode.Main.Meet2.Tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Main.Constants.HW_CONSTANTS;

@TeleOp (name="Turret STRESS Test", group = "Tests")
public class TurretStress extends OpMode
{
    private Servo one;
    private Servo two;

    ElapsedTime dt = new ElapsedTime();

    int sign = 1;

    public void init()
    {
        one = hardwareMap.get(Servo.class, HW_CONSTANTS.TURRET);
        two = hardwareMap.get(Servo.class, HW_CONSTANTS.TURRET_SECONDARY);
        dt.reset();

        one.setPosition(0);
    }

    public void loop()
    {
        telemetry.addData("Delta Time", dt.milliseconds());

        if (dt.milliseconds() > 500)
        {
            one.setPosition(one.getPosition() + (sign * 0.01));
            dt.reset();
        }

        if (one.getPosition() == 1) sign = -1;
        if (one.getPosition() == 0) sign = 1;
    }

}
