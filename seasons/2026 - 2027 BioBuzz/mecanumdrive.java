package org.firstinspires.ftc.teamcode.code;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

// GUIDE TO NEW PROGRAMMERS ON HOW TO USE THIS PIPELINE IN OPMODES

// STEP 1: IMPORT THIS PIPELINE USING THE CODE BELOW
// import org.firstinspires.ftc.teamcode.code.mecanumdrive;

// STEP 2: INITIALIZE THE PIPELINE IN THE OPMODE
// DO NOT ADD THE CODE INSIDE THE INIT() FUNCTION
// mecanumdrive mecanumDrive = new mecanumdrive();

// STEP 3: INITIALIZE THE DRIVEBASE IN THE init() OR runOpMode() FUNCTION
// mecanumDrive.init(hardwareMap);

// STEP 4: INITIALIZE THE DRIVEBASE CONTROL IN THE LOOP() FUNCTION
// EXAMPLE CODE:
// double y = -gamepad1.left_stick_y;  // Forward/backward (inverted)
// double x = gamepad1.left_stick_x;   // Strafe left/right
// double rx = gamepad1.right_stick_x; // Rotate

// STEP 5: IMPLEMENT THE drivePower() OR driveFieldRelative() FUNCTION
// mecanumDrive.drivePower(y, x, rx);

public final class mecanumdrive {

    private DcMotorEx leftFront, leftBack, rightFront, rightBack;
    private IMU imu;

    public void init(HardwareMap hardwareMap) {

        // Drivebase Hardware Mapping
        // Motor names match your robot configuration
        leftFront = hardwareMap.get(DcMotorEx.class, "leftFront");
        leftBack = hardwareMap.get(DcMotorEx.class, "leftBack");
        rightFront = hardwareMap.get(DcMotorEx.class, "rightFront");
        rightBack = hardwareMap.get(DcMotorEx.class, "rightBack");

        // Direction Configuration
        // NOTE: Same directions as your working TeleOp code
        leftFront.setDirection(DcMotor.Direction.FORWARD);
        leftBack.setDirection(DcMotor.Direction.FORWARD);
        rightFront.setDirection(DcMotor.Direction.REVERSE);
        rightBack.setDirection(DcMotor.Direction.REVERSE);

        // Encoder Configuration

        // Reset encoders to zero
        leftFront.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        leftBack.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rightFront.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rightBack.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        leftFront.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        leftBack.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        rightFront.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        rightBack.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        // Set zero power behavior
        leftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // IMU Configuration
        imu = hardwareMap.get(IMU.class, "imu");

        RevHubOrientationOnRobot RevOrientation = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.LEFT,
                RevHubOrientationOnRobot.UsbFacingDirection.BACKWARD
        );

        imu.initialize(new IMU.Parameters(RevOrientation));
    }

    // Speed settings
    private static final double NORMAL_SPEED = 0.5;  // Default speed
    private static final double BOOST_SPEED = 0.5;   // Boost speed
    private boolean boostEnabled = false;

    /**
     * Enable or disable boost mode
     * Call this every cycle with your trigger input
     * Example: mecanumDrive.setBoost(gamepad1.right_trigger > 0.5);
     */
    public void setBoost(boolean boost) {
        this.boostEnabled = boost;
    }

    // Drive Power Function (Robot-Centric)
    // Uses the EXACT same logic as your working TeleOp code

    public void drivePower(double forward, double strafe, double rotate) {
        // Apply speed multiplier (normal or boost)
        double speed = boostEnabled ? BOOST_SPEED : NORMAL_SPEED;
        forward *= speed;
        strafe *= speed;
        rotate *= speed;
        // Mecanum drive calculations (same as your TeleOp)
        double frontLeftPower = forward + strafe + rotate;
        double frontRightPower = forward - strafe - rotate;
        double backLeftPower = forward - strafe + rotate;
        double backRightPower = forward + strafe - rotate;

        // NOTE TO PROGRAMMERS: MAXSPEED IS OPTIONAL.
        // DO NOT TOUCH WITHOUT LEAD PERMISSION.
        double maxSpeed = 1.0;

        // Normalization: find the maximum power
        double maxPower = Math.max(
                Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
        );

        // Only normalize if any power exceeds 1.0
        if (maxPower > 1.0) {
            frontLeftPower /= maxPower;
            frontRightPower /= maxPower;
            backLeftPower /= maxPower;
            backRightPower /= maxPower;
        }

        // Apply max speed limiter and set motor powers
        leftFront.setPower(maxSpeed * frontLeftPower);
        rightFront.setPower(maxSpeed * frontRightPower);
        leftBack.setPower(maxSpeed * backLeftPower);
        rightBack.setPower(maxSpeed * backRightPower);
    }

    // === ENCODER GETTERS ===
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


    // Field Relative Drivebase System

    public void driveFieldRelative(double forward, double strafe, double rotate) {
        // Get the robot's current heading from IMU
        double botHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);

        // Rotate the movement direction based on robot heading
        double rotX = strafe * Math.cos(-botHeading) - forward * Math.sin(-botHeading);
        double rotY = strafe * Math.sin(-botHeading) + forward * Math.cos(-botHeading);

        // Use the rotated values in the robot-centric drive function
        // NOTE: drivePower() already applies the speed/boost multiplier
        this.drivePower(rotY, rotX, rotate);
    }

    // Reset IMU heading (useful for field-centric driving)
    public void resetHeading() {
        imu.resetYaw();
    }

    // Stop all motors
    public void stop() {
        leftFront.setPower(0);
        rightFront.setPower(0);
        leftBack.setPower(0);
        rightBack.setPower(0);
    }

    /**
     * Check if boost is currently active
     */
    public boolean isBoostActive() {
        return boostEnabled;
    }
}
