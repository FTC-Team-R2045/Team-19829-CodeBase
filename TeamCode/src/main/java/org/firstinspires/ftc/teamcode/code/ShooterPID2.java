package org.firstinspires.ftc.teamcode.code;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * PID Controller for Shooter Motor
 * Maintains constant RPM even under load
 *
 * REQUIREMENTS:
 * - Your shooter motor MUST have an encoder connected
 * - Use DcMotorEx instead of DcMotor for velocity control
 *
 * USAGE:
 * ShooterPID shooterPID = new ShooterPID();
 * shooterPID.init(hardwareMap.get(DcMotorEx.class, "Shooter"));
 *
 * In loop:
 * shooterPID.setTargetRPM(3000); // Set desired RPM
 * shooterPID.update();
 *
 * To stop:
 * shooterPID.stop();
 */
public class ShooterPID2 {

    // PID Constants - TUNE THESE VALUES
    private static final double KP = 0.0001;
    private static final double KI = 0.00001;
    private static final double KD = 0.00001;
    private static final double KF = 0.00015;

    // Motor limits
    private static final double MAX_POWER = 1.0;
    private static final double MIN_POWER = 0.0;

    // Preset RPM values
    public static final double HIGH_SPEED_RPM = 3300;
    public static final double MED_SPEED_RPM = 3600;
    public static final double LOW_SPEED_RPM = 2900;

    private DcMotorEx shooterMotor1;  // First motor
    private DcMotorEx shooterMotor2;  // Second motor (NEW!)
    private ElapsedTime timer;

    // PID variables
    private double targetRPM;
    private double lastError;
    private double integralSum;
    private double lastTime;

    // Status
    private boolean isRunning;
    private double currentRPM;
    private double currentPower;

    public ShooterPID2() {
        this.targetRPM = 0;
        this.lastError = 0;
        this.integralSum = 0;
        this.isRunning = false;
        this.timer = new ElapsedTime();
        this.currentRPM = 0;
        this.currentPower = 0;
    }

    /**
     * Initialize the shooter motors (NOW TAKES 2 MOTORS!)
     * IMPORTANT: Motors MUST have encoders!
     */
    public void init(DcMotorEx motor1, DcMotorEx motor2) {
        this.shooterMotor1 = motor1;
        this.shooterMotor2 = motor2;

        // Set to use encoder for velocity measurements
        shooterMotor1.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        shooterMotor1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        shooterMotor2.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        shooterMotor2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Set zero power behavior
        shooterMotor1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        shooterMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Optional: Reverse one motor if they face opposite directions
        shooterMotor2.setDirection(DcMotorEx.Direction.REVERSE);

        timer.reset();
        lastTime = timer.seconds();
    }

    /**
     * Set target RPM for the shooter
     */
    public void setTargetRPM(double rpm) {
        if (Math.abs(rpm - targetRPM) > 500) {
            integralSum = 0;
            lastError = 0;
        }

        this.targetRPM = rpm;
        this.isRunning = (rpm > 0);
    }

    public void setHighSpeed() {
        setTargetRPM(HIGH_SPEED_RPM);
    }

    public void setMediumSpeed() {
        setTargetRPM(MED_SPEED_RPM);
    }

    public void setLowSpeed() {
        setTargetRPM(LOW_SPEED_RPM);
    }

    /**
     * Main update loop - CALL THIS EVERY CYCLE
     */
    public void update() {
        if (!isRunning) {
            shooterMotor1.setPower(0);
            shooterMotor2.setPower(0);
            currentPower = 0;
            integralSum = 0;
            lastError = 0;
            return;
        }

        // Get average velocity from both motors
        double velocity1 = Math.abs(shooterMotor1.getVelocity());
        double velocity2 = Math.abs(shooterMotor2.getVelocity());
        double avgVelocity = (velocity1 + velocity2) / 2.0;

        currentRPM = velocityToRPM(avgVelocity);

        // Calculate time delta
        double currentTime = timer.seconds();
        double deltaTime = currentTime - lastTime;
        lastTime = currentTime;
        if (deltaTime <= 0.001) {
            deltaTime = 0.001;
        }

        // PID calculations
        double error = targetRPM - currentRPM;

        // Proportional
        double P = KP * error;

        // Integral (with anti-windup)
        integralSum += error * deltaTime;
        integralSum = clamp(integralSum, -1000, 1000);
        double I = KI * integralSum;

        // Derivative
        double derivative = (error - lastError) / deltaTime;
        double D = KD * derivative;

        // Feedforward
        double F = KF * targetRPM;

        // Calculate total power
        double power = P + I + D + F;
        power = clamp(power, MIN_POWER, MAX_POWER);

        // Set BOTH motors to same power
        shooterMotor1.setPower(power);
        shooterMotor2.setPower(power);
        currentPower = power;

        // Update for next cycle
        lastError = error;
    }

    /**
     * Stop the shooter
     */
    public void stop() {
        setTargetRPM(0);
        shooterMotor1.setPower(0);
        shooterMotor2.setPower(0);
        currentPower = 0;
        integralSum = 0;
        lastError = 0;
    }

    public boolean isAtSpeed() {
        return isAtSpeed(50);
    }

    public boolean isAtSpeed(double toleranceRPM) {
        if (!isRunning) return false;
        return Math.abs(currentRPM - targetRPM) < toleranceRPM;
    }

    public double getCurrentRPM() {
        return currentRPM;
    }

    public double getTargetRPM() {
        return targetRPM;
    }

    public double getCurrentPower() {
        return currentPower;
    }

    public double getError() {
        return targetRPM - currentRPM;
    }

    public boolean isRunning() {
        return isRunning;
    }

    private double velocityToRPM(double ticksPerSecond) {
        final double TICKS_PER_REVOLUTION = 28.0;
        double revolutionsPerSecond = ticksPerSecond / TICKS_PER_REVOLUTION;
        return revolutionsPerSecond * 60.0;
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
