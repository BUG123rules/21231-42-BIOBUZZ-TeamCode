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
        c.xPodOffset.set(-0.9521104407122756);
        c.yPodOffset.set(-0.7700850268987219);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.3980524126566365);
                Controller secondaryTranslationalForward = Controller.proportional(0.1470697303202721);
                Controller primaryTranslationalLateral = Controller.proportional(0.34221738774719196);
                Controller secondaryTranslationalLateral = Controller.proportional(0.12644018055557538);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.013601458421345367));
                c.brake.set(Controller.proportionalFeedforward(0.011561239658143561));

                c.headingFeedback.set(Controller.proportional(5.042550772280167));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.04263887249958103, 0.008517662135689923));

                c.linearBrakeCoefficients.set(Matrix.diag(0.10439631367080127, 0.06670311368084104));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0012145173902673835, 0.0016161214893595267));

                c.maxAchievableForwardVelocity.set(72.1539244433266);
                c.maxAchievableStrafeVelocity.set(59.92940383208092);
                c.naturalForwardDeceleration.set(35.14308044493938);
                c.naturalStrafeDeceleration.set(60.53066435043221);
            }
    );
}