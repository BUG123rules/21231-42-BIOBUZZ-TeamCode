package org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Main.Constants.HW_CONSTANTS;

public class Gate
{
    private final Servo gate;

    public Gate(HardwareMap hwMap)
    {
        gate = hwMap.get(Servo.class, HW_CONSTANTS.GATE_SERVO);
        gate.setDirection(Servo.Direction.REVERSE);
    }

    public void openGate()
    {
        gate.setPosition(0.85);
    }

    public void closeGate()
    {
        gate.setPosition(1);
    }

    public void kick()
    {
        gate.setPosition(0.85);
    }

    public Command Open()
    {
        return Command.build()
                .setStart(this::openGate)
                .setDone(() -> true);
    }

    public Command Close()
    {
        return Command.build()
                .setStart(this::closeGate)
                .setDone(() -> true);
    }

    public Command Kick()
    {
        return Command.build()
                .setStart(this::kick)
                .setDone(() -> true);
    }
}
