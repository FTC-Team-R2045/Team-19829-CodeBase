package newteamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

/*
 * HOW TO USE THIS PIPELINE IN OPMODES
 *
 * 1. Declare it as a field (NOT inside init()):
 *      MecanumDrive mecanumDrive = new MecanumDrive();
 *
 * 2. Initialize it in init() / runOpMode():
 *      mecanumDrive.init(hardwareMap);
 *
 * 3. Call it every cycle in loop() / while (opModeIsActive()):
 *      mecanumDrive.loop(gamepad1);          // robot-centric
 *      mecanumDrive.loop(gamepad1, true);    // field-centric
 *
 * 4. Or drive it manually with your own values:
 *      mecanumDrive.drivePower(forward, strafe, rotate);
 *      mecanumDrive.driveFieldRelative(forward, strafe, rotate);
 */
public final class MecanumDrive {

    // ---- Speed settings ----
    private static final double NORMAL_SPEED = 0.5;
    private static final double BOOST_SPEED = 0.5;

    // NOTE TO PROGRAMMERS: MAX_SPEED IS OPTIONAL.
    // DO NOT TOUCH WITHOUT LEAD PERMISSION.
    private static final double MAX_SPEED = 1.0;

    // ---- Hardware ----
    private DcMotorEx leftFront, leftBack, rightFront, rightBack;
    private IMU imu;

    // ---- State ----
    private boolean boostEnabled = false;

    public void init(HardwareMap hwmap) {
        leftFront = hwmap.get(DcMotorEx.class, "leftFront");
        leftBack = hwmap.get(DcMotorEx.class, "leftBack");
        rightFront = hwmap.get(DcMotorEx.class, "rightFront");
        rightBack = hwmap.get(DcMotorEx.class, "rightBack");

        leftFront.setDirection(DcMotor.Direction.FORWARD);
        leftBack.setDirection(DcMotor.Direction.FORWARD);
        rightFront.setDirection(DcMotor.Direction.REVERSE);
        rightBack.setDirection(DcMotor.Direction.REVERSE);

        for (DcMotorEx motor : new DcMotorEx[]{leftFront, leftBack, rightFront, rightBack}) {
            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }

        imu = hwmap.get(IMU.class, "imu");
        RevHubOrientationOnRobot orientation = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.LEFT,
                RevHubOrientationOnRobot.UsbFacingDirection.BACKWARD);
        imu.initialize(new IMU.Parameters(orientation));
    }

    // ---- Gamepad control (same style as multi1) ----

    public void loop(Gamepad gamepad) {
        loop(gamepad, false);
    }

    public void loop(Gamepad gamepad, boolean fieldRelative) {
        double forward = -gamepad.left_stick_y;
        double strafe = gamepad.left_stick_x;
        double rotate = gamepad.right_stick_x;

        if (fieldRelative) {
            driveFieldRelative(forward, strafe, rotate);
        } else {
            drivePower(forward, strafe, rotate);
        }
    }

    // ---- Drive functions ----

    /** Robot-centric drive. */
    public void drivePower(double forward, double strafe, double rotate) {
        double speed = boostEnabled ? BOOST_SPEED : NORMAL_SPEED;
        forward *= speed;
        strafe *= speed;
        rotate *= speed;

        double frontLeftPower = forward + strafe + rotate;
        double frontRightPower = forward - strafe - rotate;
        double backLeftPower = forward - strafe + rotate;
        double backRightPower = forward + strafe - rotate;

        // Normalize so no wheel exceeds 1.0
        double maxPower = Math.max(
                Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                Math.max(Math.abs(backLeftPower), Math.abs(backRightPower)));

        if (maxPower > 1.0) {
            frontLeftPower /= maxPower;
            frontRightPower /= maxPower;
            backLeftPower /= maxPower;
            backRightPower /= maxPower;
        }

        leftFront.setPower(MAX_SPEED * frontLeftPower);
        rightFront.setPower(MAX_SPEED * frontRightPower);
        leftBack.setPower(MAX_SPEED * backLeftPower);
        rightBack.setPower(MAX_SPEED * backRightPower);
    }

    /** Field-centric drive (uses IMU heading). */
    public void driveFieldRelative(double forward, double strafe, double rotate) {
        double botHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);

        double rotX = strafe * Math.cos(-botHeading) - forward * Math.sin(-botHeading);
        double rotY = strafe * Math.sin(-botHeading) + forward * Math.cos(-botHeading);

        // drivePower() already applies the speed/boost multiplier
        drivePower(rotY, rotX, rotate);
    }

    // ---- Boost ----

    /** Call every cycle, e.g. mecanumDrive.setBoost(gamepad1.right_trigger > 0.5); */
    public void setBoost(boolean boost) {
        this.boostEnabled = boost;
    }

    public boolean isBoostActive() {
        return boostEnabled;
    }

    // ---- Utilities ----

    public void resetHeading() {
        imu.resetYaw();
    }

    public void stop() {
        leftFront.setPower(0);
        rightFront.setPower(0);
        leftBack.setPower(0);
        rightBack.setPower(0);
    }

    // ---- Encoder getters ----

    public int getLeftFrontEncoder() {
        return leftFront.getCurrentPosition();
    }

    public int getLeftBackEncoder() {
        return leftBack.getCurrentPosition();
    }

    public int getRightFrontEncoder() {
        return rightFront.getCurrentPosition();
    }

    public int getRightBackEncoder() {
        return rightBack.getCurrentPosition();
    }
}