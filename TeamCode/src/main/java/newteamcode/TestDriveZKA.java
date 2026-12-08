package newteamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "TestDriveZKA", group = "Competition")
public class TestDriveZKA extends OpMode {

    // ---- Subsystems ----
    private final MecanumDrive mecanumDrive = new MecanumDrive();
    private final ShooterPIDZKA shooterPIDZKA = new ShooterPIDZKA();

    // ---- Hardware ----
    private DcMotorEx intake;
    private DcMotorEx transfer;

    // ---- State ----
    private boolean intakeTransferOn = false;
    private boolean lastLB = false;

    @Override
    public void init() {
        mecanumDrive.init(hardwareMap);
        shooterPIDZKA.init(hardwareMap, telemetry);

        intake = hardwareMap.get(DcMotorEx.class, "Intake");
        transfer = hardwareMap.get(DcMotorEx.class, "Transfer");

        telemetry.addData("Status", "Initialized!");
        telemetry.addLine("=== CONTROLS (Gamepad 1) ===");
        telemetry.addData("Drive", "Left stick: Move | Right stick: Rotate");
        telemetry.addData("Shooter", "Right bumper: Toggle on/off");
        telemetry.addData("Intake + Transfer", "Left bumper: Toggle on/off");
        telemetry.addData("Intake (manual)", "RT: In | LT: Out");
        telemetry.addData("Transfer (manual)", "D-pad Down: In | D-pad Up: Out");
        telemetry.update();
    }

    @Override
    public void loop() {
        mecanumDrive.loop(gamepad1);
        shooterPIDZKA.loop(gamepad1, telemetry);
        handleIntakeTransfer();

        telemetry.addData("Intake + Transfer", intakeTransferOn ? "ON" : "OFF");
        telemetry.addData("Drive Mode", "Robot-Centric");
        telemetry.addData("Input", "Y: %.2f | X: %.2f | RX: %.2f",
                -gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
    }

    @Override
    public void stop() {
        mecanumDrive.stop();
        shooterPIDZKA.stop();
        intake.setPower(0);
        transfer.setPower(0);
    }

    // Left bumper toggles intake + transfer together; when off, manual controls apply
    private void handleIntakeTransfer() {
        boolean currentLB = gamepad1.left_bumper;
        if (currentLB && !lastLB) {
            intakeTransferOn = !intakeTransferOn;
        }
        lastLB = currentLB;

        if (intakeTransferOn) {
            intake.setPower(1);
            transfer.setPower(-1);
        } else {
            handleIntakeManual();
            handleTransferManual();
        }
    }

    private void handleIntakeManual() {
        intake.setPower(gamepad1.right_trigger - gamepad1.left_trigger);
    }

    private void handleTransferManual() {
        if (gamepad1.dpad_down) {
            transfer.setPower(1);
        } else if (gamepad1.dpad_up) {
            transfer.setPower(-1);
        } else {
            transfer.setPower(0);
        }
    }
}