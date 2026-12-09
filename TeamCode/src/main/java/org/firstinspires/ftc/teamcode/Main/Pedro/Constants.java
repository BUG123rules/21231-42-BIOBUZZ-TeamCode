package org.firstinspires.ftc.teamcode.Main.Pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("LeftFront");
        c.frontRightName.set("RightFront");
        c.backLeftName.set("LeftBack");
        c.backRightName.set("RightBack");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("odo");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(2.1583973141167108);
        c.yPodOffset.set(-3.1275237075925815);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.5048267249922923);
                Controller secondaryTranslationalForward = Controller.proportional(0.1865199856661257);
                Controller primaryTranslationalLateral = Controller.proportional(0.8398517347560392);
                Controller secondaryTranslationalLateral = Controller.proportional(0.3103027747406974);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.01438882105913644));
                c.brake.set(Controller.proportionalFeedforward(0.012230497900265975));

                c.headingFeedback.set(Controller.proportional(6.556441910195337));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06244401055816387, 0.005729651076392381));

                c.linearBrakeCoefficients.set(Matrix.diag(0.13357852002592469, 0.04407928613513008));
                c.quadraticBrakeCoefficients.set(Matrix.diag(9.670549135897938E-4, 0.0023253815984076273));

                c.maxAchievableForwardVelocity.set(72.65863261590269);
                c.maxAchievableStrafeVelocity.set(54.61351510332105);
                c.naturalForwardDeceleration.set(32.106194771753984);
                c.naturalStrafeDeceleration.set(65.85454181607054);
            }
    );
}