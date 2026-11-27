package org.firstinspires.ftc.teamcode.Main.Meet2.Tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "Servo Test", group="Tests")
public class ServoTest extends OpMode
{
    private Servo servo;

    private double pos = 0.5;

    public void init()
    {
        servo = hardwareMap.get(Servo.class, "Gate");
        servo.setDirection(Servo.Direction.REVERSE);
    }

    public void loop()
    {
        if (gamepad1.leftBumperWasPressed()) pos -= 0.1;
        if (gamepad1.rightBumperWasPressed()) pos += 0.1;
        if (gamepad1.leftTriggerWasPressed()) pos -= 0.01;
        if (gamepad1.rightTriggerWasPressed()) pos += 0.01;

        servo.setPosition(pos);

        telemetry.addData("Pos: ", pos);
    }
}
