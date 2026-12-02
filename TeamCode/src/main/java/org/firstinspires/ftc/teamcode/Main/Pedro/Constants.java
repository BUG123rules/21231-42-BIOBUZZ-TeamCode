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
        c.xPodOffset.set(-1.059717043178288);
        c.yPodOffset.set(0.3122724886015645);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.37273021558430536);
                Controller secondaryTranslationalForward = Controller.proportional(0.13771385512361303);
                Controller primaryTranslationalLateral = Controller.proportional(0.7826342584786922);
                Controller secondaryTranslationalLateral = Controller.proportional(0.28916244613534153);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.01314029358827783));
                c.brake.set(Controller.proportionalFeedforward(0.011169249550036155));

                c.headingFeedback.set(Controller.proportional(6.769071520516858));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.04485352887025878, 0.00732133297383841));

                c.linearBrakeCoefficients.set(Matrix.diag(0.08016680450039626, 0.021687428657742105));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.002336654171748759, 0.002901574329684365));

                c.maxAchievableForwardVelocity.set(75.48423026994678);
                c.maxAchievableStrafeVelocity.set(60.71022509355824);
                c.naturalForwardDeceleration.set(29.446841149497757);
                c.naturalStrafeDeceleration.set(67.27756570977886);
            }
    );
}