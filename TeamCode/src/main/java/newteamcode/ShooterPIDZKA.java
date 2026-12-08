package newteamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/*
 * HOW TO USE IN OPMODES
 *
 * 1. Declare as a field:   ShooterPIDZKA shooterPIDZKA = new ShooterPIDZKA();
 * 2. In init/runOpMode:    shooterPIDZKA.init(hardwareMap, telemetry);
 * 3. Every cycle:          shooterPIDZKA.loop(gamepad1, telemetry);
 * 4. At the end:           shooterPIDZKA.stop();
 *
 * Controls (gamepad): Right bumper = toggle shooter on/off
 */
@Config
public class ShooterPIDZKA {

    // ---- Dashboard-tunable values ----
    public static double HIGH_SPEED = 1500;
    public static double AT_SPEED_TOLERANCE = 50;

    // PIDF for velocity control (tune live in FTC Dashboard).
    // kF is the main term: kF = 32767 / (max ticks per second at full power).
    // If velocity settles ABOVE target -> lower kF. If BELOW target -> raise kF.
    public static double kP = 1.622;
    public static double kI = 0.162;
    public static double kD = 0;
    public static double kF = 13.5;

    // ---- Hardware ----
    public DcMotorEx Shooter;

    // ---- State ----
    private double targetVelocity = 0;
    private boolean isRunning = false;
    private boolean lastRB = false;
    private double appliedP = Double.NaN, appliedI = Double.NaN, appliedD = Double.NaN, appliedF = Double.NaN;

    // ---- Init ----

    public void init(HardwareMap hwmap, Telemetry telemetry) {
        init(hwmap.get(DcMotorEx.class, "Shooter"));

        telemetry.addData("Status", "ShooterPIDZKA Ready");
        telemetry.update();
    }

    /** Use this overload if the motor is already mapped in the OpMode. */
    public void init(DcMotorEx motor) {
        this.Shooter = motor;

        Shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        Shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        Shooter.setDirection(DcMotorSimple.Direction.FORWARD);
        applyPIDFIfChanged();
    }

    /** Sends PIDF to the motor only when a Dashboard value actually changed. */
    private void applyPIDFIfChanged() {
        if (kP != appliedP || kI != appliedI || kD != appliedD || kF != appliedF) {
            Shooter.setPIDFCoefficients(
                    DcMotor.RunMode.RUN_USING_ENCODER,
                    new PIDFCoefficients(kP, kI, kD, kF));
            appliedP = kP;
            appliedI = kI;
            appliedD = kD;
            appliedF = kF;
        }
    }

    // ---- Gamepad control (same style as multi2) ----

    public void loop(Gamepad gamepad, Telemetry telemetry) {
        handleControls(gamepad);
        update();
        sendTelemetry(telemetry);
    }

    private void handleControls(Gamepad gamepad) {
        // Right bumper: toggle shooter
        boolean currentRB = gamepad.right_bumper;
        if (currentRB && !lastRB) {
            if (isRunning) {
                stop();
            } else {
                setHighSpeed();
            }
        }
        lastRB = currentRB;
    }

    private void sendTelemetry(Telemetry telemetry) {
        telemetry.addLine("=== SHOOTER ===");
        telemetry.addData("Status", isRunning ? "RUNNING" : "STOPPED");
        telemetry.addData("Target Velo", "%.0f", getTargetVelocity());
        telemetry.addData("Current Velo", "%.0f", getCurrentVelocity());
        telemetry.addData("Power", "%.2f", getCurrentPower());

        Telemetry dashboardTelemetry = FtcDashboard.getInstance().getTelemetry();
        dashboardTelemetry.addData("target", targetVelocity);
        dashboardTelemetry.addData("velocity", getCurrentVelocity());
        dashboardTelemetry.update();
    }

    // ---- Speed control ----

    public void setTargetVelocity(double velocity) {
        this.targetVelocity = velocity;
        this.isRunning = velocity > 0;
        Shooter.setVelocity(isRunning ? targetVelocity : 0);
    }

    public void setHighSpeed() { setTargetVelocity(HIGH_SPEED); }

    public void stop() { setTargetVelocity(0); }

    /** Re-applies the target velocity. Called every cycle by loop(). */
    public void update() {
        applyPIDFIfChanged();
        Shooter.setVelocity(isRunning ? targetVelocity : 0);
    }

    // ---- Status ----

    public boolean isAtSpeed() {
        return isAtSpeed(AT_SPEED_TOLERANCE);
    }

    public boolean isAtSpeed(double tolerance) {
        if (!isRunning) return false;
        return Math.abs(getCurrentVelocity() - targetVelocity) < tolerance;
    }

    public double getCurrentVelocity() { return Math.abs(Shooter.getVelocity()); }

    public double getTargetVelocity() { return targetVelocity; }

    public double getCurrentPower() { return Shooter.getPower(); }

    public boolean isRunning() { return isRunning; }
}