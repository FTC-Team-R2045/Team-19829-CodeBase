package newteamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "TestDrive", group = "Competition")
public class TestDrive extends LinearOpMode {

    // Pipelines
    private MecanumDrive mecanumDrive = new MecanumDrive();
    private ShooterPID1 ShooterPID1 = new ShooterPID1();

    private DcMotorEx Intake = null;
    private DcMotorEx Shooter = null;
    private DcMotorEx Transfer = null;

    @Override
    public void runOpMode() {

        // Initialize mecanum drive pipeline
        mecanumDrive.init(hardwareMap);

        // Initialize other subsystems
        Intake = hardwareMap.get(DcMotorEx.class, "Intake");
        Shooter = hardwareMap.get(DcMotorEx.class, "Shooter");
        Transfer = hardwareMap.get(DcMotorEx.class, "Transfer");

        ShooterPID1.init(Shooter);

        telemetry.addData("Status", "✓ Initialized!");
        telemetry.addLine();
        telemetry.addLine("=== CONTROLS ===");
        telemetry.addData("Drive", "Left stick: Move | Right stick: Rotate");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // === MECANUM DRIVE ===
            double y = -gamepad1.left_stick_y;  // Forward/backward
            double x = gamepad1.left_stick_x;   // Strafe left/right
            double rx = gamepad1.right_stick_x; // Rotate

            mecanumDrive.drivePower(y, x, rx);

            // === INTAKE CONTROL ===
            if (gamepad1.right_bumper) {
                Intake.setPower(1);
            } else if (gamepad1.left_bumper) {
                Intake.setPower(-1);
            } else {
                Intake.setPower(0);
            }

            // === TRANSFER CONTROL ===
            if (gamepad1.dpad_down) {
                Transfer.setPower(1);
            } else if (gamepad1.dpad_up) {
                Transfer.setPower(-1);
            } else {
                Transfer.setPower(0);
            }

            // === SHOOTER CONTROL (Gamepad 2) ===
            if (gamepad2.y) {
                ShooterPID1.setHighSpeed();
            } else if (gamepad2.x) {
                ShooterPID1.setMediumSpeed();
            } else if (gamepad2.a) {
                ShooterPID1.setLowSpeed();
            } else if (gamepad2.b) {
                ShooterPID1.stop();
            }

            // Update PID controller every cycle
            ShooterPID1.update();

            // === TELEMETRY ===
            telemetry.addData("Drive Mode", "Robot-Centric");
            telemetry.addData("Input", "Y: %.2f | X: %.2f | RX: %.2f", y, x, rx);
            telemetry.addLine();

            // Ubah bagian ini di TestDrive.java:
            telemetry.addLine("=== SHOOTER ===");
            telemetry.addData("Status", ShooterPID1.isRunning() ? "🔥 RUNNING" : "⏸ STOPPED");
            telemetry.addData("Target RPM", "%.0f", ShooterPID1.getTargetRPM());
            telemetry.addData("Current RPM", "%.0f", ShooterPID1.getCurrentRPM());
            telemetry.addData("Power", "%.2f", ShooterPID1.getCurrentPower());

            telemetry.update();
        }

        // Cleanup
        mecanumDrive.stop();
        ShooterPID1.stop();
    }
}