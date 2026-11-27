package org.firstinspires.ftc.teamcode.Main.Meet2.Tests;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Main.Constants.HW_CONSTANTS;

@TeleOp(name="Color Test", group = "Tests")
public class ColorTest extends OpMode
{
    RevColorSensorV3 color;

    public void init()
    {
        color = hardwareMap.get(RevColorSensorV3.class, HW_CONSTANTS.COLOR_SENSE);
    }

    public void loop()
    {
        telemetry.addData("Distance: ", color.getDistance(DistanceUnit.MM));
    }
}
