package org.firstinspires.ftc.teamcode.Main.Meet2.Subsystems;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.Main.Constants.AllianceColors;
import org.firstinspires.ftc.teamcode.Main.Constants.HW_CONSTANTS;

public class Turret
{
    private Servo right;
    private Servo left;

    private final AllianceColors alliance;

    private final Pose redOne = new Pose(58, 58);
    private Pose redTwo;
    private final Pose blueOne = new Pose(80, 56);
    private final Pose blueTwo = new Pose(83, 81);

    private double lastPos;
    private double filteredPos;

    double hiveDist = 90;

    public Turret(HardwareMap hwMap, AllianceColors alliance)
    {
        left = hwMap.get(Servo.class, HW_CONSTANTS.TURRET);
        right = hwMap.get(Servo.class, HW_CONSTANTS.TURRET_SECONDARY);

        this.alliance = alliance;
    }
    
    public void update(Pose pose, double offset, boolean shooting)
    {
        int currentHive = pose.y() < 72 ? 1 : 2;
        Pose aimPoint = new Pose(0, 0);

        if (alliance == AllianceColors.ALLIANCE_BLUE)
        {
            if (currentHive == 1) aimPoint = blueOne;
            else aimPoint = blueTwo;
        }
        else if (alliance == AllianceColors.ALLIANCE_RED)
        {
            if (currentHive == 1) aimPoint = redOne;
            else aimPoint = redTwo;
        }

        double xDist = aimPoint.x() - pose.x();
        double yDist = aimPoint.y() - pose.y();
        hiveDist = Math.sqrt(Math.pow(xDist, 2) + Math.pow(yDist, 2));
        double target = Math.atan2(yDist, xDist);
        target -= pose.heading();
        target = Math.toDegrees(target);
        target += offset;
        target = degToServo(target);

        if (shooting)
        {
            right.setPosition(target);
            left.setPosition(target);
        }
    }

    public double getDistToGoal()
    {
        return hiveDist;
    }

    private double degToServo(double deg)
    {
        double offset = ((deg % 360) + 360) % 360 - 180;
        offset = Math.max(-87.5, Math.min(87.5, offset));
        double f = 0.5 + offset / 175;

        return Range.clip(f, 0, 1);
    }
}
