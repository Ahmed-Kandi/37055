package org.firstinspires.ftc.teamcode.Simple_TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;


/**
 * Simple backup TeleOp. Each mechanism motor is on its own button and only runs while held.
 *
 * Controls (gamepad1):
 *   Left stick    - drive forward/back and strafe (mecanum)
 *   Right stick x - turn
 *   A - intake (also pushes nectar up to the nectar shooter)
 *   B - transfer (pushes pollen up to the pollen shooter)
 *   X - nectar shooter
 *   Y - pollen shooter
 *   D-pad down - reverse intake and transfer (unjam)
 */


/*
    What to find:
     - all eight correct motor directions; reverse direction in code if needed
     - servos' close and open positions, then input the value in code (need to test positions)
     - Tune for optimal velocity and PIDF values fo shooters (use testing programs in other classes)
     - Adjust tolerances
 */
@TeleOp(name = "Main TeleOp")
public class TeleOp_Simple_Main extends OpMode {
    static final double INTAKE_POWER = 1.0;
    static final double TRANSFER_POWER = 1.0;
    static final double NECTAR_SHOOTER_POWER = 1.0;
    static final double POLLEN_SHOOTER_POWER = 1.0;
    static final double targetV_nectar = 1430; // placeholder; change value as needed
    static final double targetV_pollen = 1250; // placeholder; change value as needed


    DcMotorEx frontLeft, frontRight, backLeft, backRight;
    DcMotorEx intake, transfer;
    DcMotorEx shooter_nectar, shooter_pollen;

    // Gates
    Servo gate_pollen;
    double open_gate_pollen = 0.4; // adjust gate values
    double close_gate_pollen = 0.0;
    Servo gate_nectar;
    double open_gate_nectar = 0.4;
    double close_gate_nectar = 0.6;

    // Shooter variables
    double deltaV_pollen;
    double deltaV_nectar;
    double currentV_pollen;
    double currentV_nectar;
    double tolerance_pollen = 100; // adjust as needed
    double tolerance_nectar = 120; //adjust as needed

    //PIDFs - adjust all placeholder values once tuning is complete (as of Dec 6, all are still incomplete)
    double kP_pol = 1.30;
    double kI_pol = 1.05;
    double kD_pol = 0;
    double kF_pol = 10.5;
    double kP_nect = 1.65;
    double kI_nect = 1.25;
    double kD_nect = 0;
    double kF_nect = 12.5;

    @Override
    public void init() {
        setHardwareMappings();
        setMotorsDirections();
        setMotorsBehaviors();
    }

    @Override
    public void loop() {
        robotCentricDrive();
        measure();

        if (gamepad1.left_trigger > 0.3) {
            intake.setPower(INTAKE_POWER);
            transfer.setPower(TRANSFER_POWER);
        }

        if (gamepad1.a) {
            shootAll();
        }

        if (gamepad1.x) {
            forceShootAll();
        }

        telemetry.addData("Intake (A)", intake.getPower());
        telemetry.addData("Transfer (B)", transfer.getPower());
        telemetry.addData("Nectar shooter (X)", shooter_nectar.getPower());
        telemetry.addData("Pollen shooter (Y)", shooter_pollen.getPower());
        telemetry.update();
    }

    private void robotCentricDrive() {
        double y = -gamepad1.left_stick_y; // Forward (stick y is negative when pushed up)
        double x = gamepad1.left_stick_x * 1.1; // Strafe, scaled to counter imperfect strafing
        double rx = gamepad1.right_stick_x; // Rotate

        double frontLeftPower = y + x + rx;
        double backLeftPower = y - x + rx;
        double frontRightPower = y - x - rx;
        double backRightPower = y + x - rx;

        // Keep all powers in [-1, 1] while preserving their ratios
        double max =
                Math.max(1.0, Math.max(
                        Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                        Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))));

        frontLeft.setPower(frontLeftPower / max);
        backLeft.setPower(backLeftPower / max);
        frontRight.setPower(frontRightPower / max);
        backRight.setPower(backRightPower / max);
    }

    private void setHardwareMappings() {
        // Control Hub
        frontLeft = hardwareMap.get(DcMotorEx.class, "FrontLeft");
        frontRight = hardwareMap.get(DcMotorEx.class, "FrontRight");
        backLeft = hardwareMap.get(DcMotorEx.class, "BackLeft");
        backRight = hardwareMap.get(DcMotorEx.class, "BackRight");

        // Expansion Hub
        shooter_nectar = hardwareMap.get(DcMotorEx.class, "shooter 1");
        shooter_pollen = hardwareMap.get(DcMotorEx.class, "shooter 2");
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        transfer = hardwareMap.get(DcMotorEx.class, "transfer");
        //Servos
        gate_pollen = hardwareMap.get(Servo.class, "pollen gate");
        gate_nectar = hardwareMap.get(Servo.class, "nectar gate");
        
    }

    private void setMotorsBehaviors() {
        // drive motors
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        // other motors - shooters coast so flywheels spin down on their own
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        shooter_nectar.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        shooter_pollen.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Plain power control everywhere - works even if an encoder cable is loose
        frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        transfer.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        shooter_nectar.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter_pollen.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        //PIDFs
        shooter_pollen.setVelocityPIDFCoefficients(kP_pol, kI_pol, kD_pol, kF_pol);
        shooter_nectar.setVelocityPIDFCoefficients(kP_nect, kI_nect, kD_nect, kF_nect);

    }

    private void setMotorsDirections() {
        // Standard goBILDA mecanum setup: left side reversed.
        // If the robot drives backward when you push forward, swap all four.
        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.FORWARD);
        // Flip any of these if that mechanism spins the wrong way
        intake.setDirection(DcMotor.Direction.FORWARD);
        transfer.setDirection(DcMotor.Direction.FORWARD);
        shooter_nectar.setDirection(DcMotor.Direction.REVERSE);
        shooter_pollen.setDirection(DcMotor.Direction.FORWARD);
    }

    private void shootAll() {
        shootPollen();
        shootNectar();
         if (deltaV_nectar > Math.abs(tolerance_nectar) && deltaV_pollen > Math.abs(tolerance_pollen)) {
             intake.setPower(0);
             transfer.setPower(0);
         }
    }

    private void forceShootAll() {
        gate_pollen.setPosition(open_gate_pollen);
        gate_nectar.setPosition(open_gate_nectar);
        shooter_nectar.setPower(1.0);
        shooter_pollen.setPower(1.0);
    }

    private void shootPollen() {
        shooter_pollen.setVelocity(targetV_pollen);
        if (deltaV_pollen < Math.abs(tolerance_pollen)) {
            intake.setPower(INTAKE_POWER);
            transfer.setPower(TRANSFER_POWER);
            gate_pollen.setPosition(open_gate_pollen);
        }
        else {
            gate_pollen.setPosition(close_gate_pollen);
        }
    }

    private void shootNectar() {
        shooter_nectar.setVelocity(targetV_nectar);
        if (deltaV_nectar < Math.abs(tolerance_nectar)) {
            intake.setPower(INTAKE_POWER);
            transfer.setPower(TRANSFER_POWER);
            gate_nectar.setPosition(open_gate_nectar);
        }
        else {
            gate_nectar.setPosition(close_gate_nectar);
        }
    }

    private void measure() {
        currentV_pollen = shooter_pollen.getVelocity();
        currentV_nectar = shooter_nectar.getVelocity();
        deltaV_pollen = (targetV_pollen - currentV_pollen);
        deltaV_nectar = (targetV_nectar - currentV_nectar);
    }

}
