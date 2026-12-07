package org.firstinspires.ftc.teamcode.code.pipelines; //manually adjust this with your directory

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@Config
@TeleOp(name = "FlyWheel Single PIDF Tuner", group = "Tuning")
public class FlyWheelTunerSingle extends OpMode {

    public static String MOTOR_NAME = "Shooter";

    public static double TICKS_PER_REVOLUTION = 28.0;

    public static double TARGET_RPM = 2000.0;
    public static double HIGH_RPM = 2000.0;
    public static double LOW_RPM = 1500.0;

    public static double P = 0.0;
    public static double I = 0.0;
    public static double D = 0.0;
    public static double F = 0.0;

    public static double RPM_STEP = 200.0;
    public static double COEFFICIENT_STEP = 0.01;
    public static double READY_TOLERANCE_RPM = 75.0;

    private DcMotorEx flywheel;

    private double lastP = Double.NaN;
    private double lastI = Double.NaN;
    private double lastD = Double.NaN;
    private double lastF = Double.NaN;

    private int selectedCoefficient;
    private boolean running;

    private boolean previousA;
    private boolean previousB;
    private boolean previousX;
    private boolean previousY;
    private boolean previousDpadUp;
    private boolean previousDpadDown;
    private boolean previousLeftBumper;
    private boolean previousRightBumper;

    @Override
    public void init() {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        flywheel = hardwareMap.get(DcMotorEx.class, MOTOR_NAME);

        configureMotor(flywheel, DcMotor.Direction.FORWARD);

        applyPidfIfChanged();
        stopFlywheel();

        telemetry.addLine("Single-motor FlyWheel PIDF Tuner initialized");
        telemetry.addLine("A: run/stop, B: stop, Y: low/high RPM, X: next PIDF value");
        telemetry.addLine("D-pad: target RPM, bumpers: adjust selected PIDF value");
        telemetry.update();
    }

    @Override
    public void loop() {
        handleGamepadControls();
        applyPidfIfChanged();

        if (running) {
            double targetTicksPerSecond = rpmToTicksPerSecond(TARGET_RPM);
            flywheel.setVelocity(targetTicksPerSecond);
        } else {
            flywheel.setPower(0.0);
        }

        sendTelemetry();
    }

    @Override
    public void stop() {
        stopFlywheel();
    }

    private void configureMotor(DcMotorEx motor, DcMotor.Direction direction) {
        motor.setDirection(direction);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
    }

    private void handleGamepadControls() {

        if (gamepad1.a && !previousA) {
            running = !running;
        }

        if (gamepad1.b && !previousB) {
            stopFlywheel();
        }

        if (gamepad1.y && !previousY) {
            TARGET_RPM = Math.abs(TARGET_RPM - LOW_RPM)
                    < Math.abs(TARGET_RPM - HIGH_RPM)
                    ? HIGH_RPM
                    : LOW_RPM;
        }

        if (gamepad1.x && !previousX) {
            selectedCoefficient = (selectedCoefficient + 1) % 4;
        }

        if (gamepad1.dpad_up && !previousDpadUp) {
            TARGET_RPM += RPM_STEP;
        }

        if (gamepad1.dpad_down && !previousDpadDown) {
            TARGET_RPM = Math.max(0.0, TARGET_RPM - RPM_STEP);
        }

        if (gamepad1.right_bumper && !previousRightBumper) {
            adjustSelectedCoefficient(COEFFICIENT_STEP);
        }

        if (gamepad1.left_bumper && !previousLeftBumper) {
            adjustSelectedCoefficient(-COEFFICIENT_STEP);
        }

        previousA = gamepad1.a;
        previousB = gamepad1.b;
        previousX = gamepad1.x;
        previousY = gamepad1.y;
        previousDpadUp = gamepad1.dpad_up;
        previousDpadDown = gamepad1.dpad_down;
        previousLeftBumper = gamepad1.left_bumper;
        previousRightBumper = gamepad1.right_bumper;
    }

    private void adjustSelectedCoefficient(double delta) {
        switch (selectedCoefficient) {
            case 0:
                P = Math.max(0.0, P + delta);
                break;

            case 1:
                I = Math.max(0.0, I + delta);
                break;

            case 2:
                D = Math.max(0.0, D + delta);
                break;

            default:
                F = Math.max(0.0, F + delta);
                break;
        }
    }

    private void applyPidfIfChanged() {
        if (P == lastP && I == lastI && D == lastD && F == lastF) {
            return;
        }

        PIDFCoefficients coefficients =
                new PIDFCoefficients(P, I, D, F);

        flywheel.setPIDFCoefficients(
                DcMotor.RunMode.RUN_USING_ENCODER,
                coefficients
        );

        lastP = P;
        lastI = I;
        lastD = D;
        lastF = F;
    }

    private void sendTelemetry() {
        double currentRPM = getMotorRpm(flywheel);
        double error = TARGET_RPM - currentRPM;

        boolean ready = running &&
                Math.abs(error) <= READY_TOLERANCE_RPM;

        telemetry.addData("Status", running ? "RUNNING" : "STOPPED");
        telemetry.addData("Ready", ready ? "YES" : "NO");

        telemetry.addData("Target RPM", "%.0f", TARGET_RPM);
        telemetry.addData("Current RPM", "%.0f", currentRPM);
        telemetry.addData("Error RPM", "%.0f", error);

        telemetry.addData("Motor Power", "%.2f", flywheel.getPower());

        telemetry.addData("Selected", getSelectedCoefficientName());

        telemetry.addData("P", "%.8f", P);
        telemetry.addData("I", "%.8f", I);
        telemetry.addData("D", "%.8f", D);
        telemetry.addData("F", "%.8f", F);

        telemetry.addData("RPM Step", "%.0f", RPM_STEP);
        telemetry.addData("PIDF Step", "%.8f", COEFFICIENT_STEP);

        telemetry.addLine("A run/stop | B stop | Y low/high | X select PIDF");
        telemetry.addLine("D-pad target RPM | bumpers adjust selected PIDF");

        telemetry.update();
    }

    private String getSelectedCoefficientName() {
        switch (selectedCoefficient) {
            case 0:
                return "P";
            case 1:
                return "I";
            case 2:
                return "D";
            default:
                return "F";
        }
    }

    private double getMotorRpm(DcMotorEx motor) {
        return ticksPerSecondToRpm(Math.abs(motor.getVelocity()));
    }

    private void stopFlywheel() {
        running = false;
        flywheel.setPower(0.0);
    }

    private double rpmToTicksPerSecond(double rpm) {
        return (rpm / 60.0) * TICKS_PER_REVOLUTION;
    }

    private double ticksPerSecondToRpm(double ticksPerSecond) {
        return (ticksPerSecond / TICKS_PER_REVOLUTION) * 60.0;
    }
}
