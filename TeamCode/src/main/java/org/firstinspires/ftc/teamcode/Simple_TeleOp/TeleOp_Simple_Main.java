package org.firstinspires.ftc.teamcode.Simple_TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;


/*
    What to find:
     - all eight correct motor directions; reverse direction in codde if needed
     - servos' close and open positions, then input the value in code (need to test positions)
     - Tune for optimal velocity and PIDF values fo shooters (use testing programs in other classes)
     - Adjust tolerances
 */
@TeleOp(name = "Main TeleOp_2")
public class TeleOp_Simple_Main extends OpMode {
    static final double INTAKE_POWER = 1.0;
    static final double TRANSFER_POWER = 1.0;
    static final double NECTAR_SHOOTER_POWER = 1.0;
    static final double POLLEN_SHOOTER_POWER = 1.0;
    static final double targetV_nectar = 2200; // placeholder; change value as needed
    // Other values
    // Pollen shooter: 1250
    // Nectar shooter: 1430
    static final double targetV_pollen = 1490; // placeholder; change value as needed


    DcMotorEx frontLeft, frontRight, backLeft, backRight;
    DcMotorEx intake, transfer;
    DcMotorEx shooter_nectar, shooter_pollen;

    // Gates
    Servo gate_pollen;
    double open_gate_pollen = 0.0; // adjust gate values
    double close_gate_pollen = 0.30;
    Servo gate_nectar;
    double open_gate_nectar = 0.0;
    double close_gate_nectar = 0.30;

    // Shooter variables
    double deltaV_pollen;
    double deltaV_nectar;
    double currentV_pollen;
    double currentV_nectar;
    double tolerance_pollen = 60; // adjust as needed
    double tolerance_pollen_gate = 90;
    double tolerance_nectar = 120; //adjust as needed

    //PIDFs - adjust all placeholder values once tuning is complete (as of Dec 6, all are still incomplete)
    double kP_pol = 4.0;
    double kI_pol = 8.25;
    double kD_pol = 2;
    double kF_pol = 8.25;
    double kP_nect = 1.65;
    double kI_nect = 1.25;
    double kD_nect = 0;
    double kF_nect = 12.5;

    @Override
    public void init() {
        setHardwareMappings();
        setMotorsDirections();
        setMotorsBehaviors();
        closeGates(); // start every match with both gates closed
    }

    @Override
    public void loop() {
        robotCentricDrive();
        measure();
        if (gamepad1.left_trigger > 0.2) {
            intake.setPower(INTAKE_POWER * gamepad1.left_trigger);
            transfer.setPower(TRANSFER_POWER * gamepad1.left_trigger);
        } else if (gamepad1.right_trigger > 0.2) { // switch to else if later
            intake.setPower(-INTAKE_POWER * gamepad1.right_trigger);
            transfer.setPower(-TRANSFER_POWER * gamepad1.right_trigger);
        } else if (!gamepad1.a) {
            intake.setPower(0.0);
            transfer.setPower(0.0);
        }

        if (gamepad1.a) {
            shootPollen();
        }
        else {
            shooter_pollen.setVelocity(0);
            shooter_nectar.setVelocity(0);
            closeGates();
        }
//      if (gamepad1.x) {
//            forceShootAll();
//      }
//        if (Math.abs(deltaV_pollen) > tolerance_pollen && Math.abs(currentV_nectar) > tolerance_nectar)  {
//            intake.setPower(0.0);
//            transfer.setPower(0.0);
//        }
//        else {
//            intake.setPower(INTAKE_POWER);
//            transfer.setPower(TRANSFER_POWER);
//        }

        telemetry.addData("Intake (A)", intake.getPower());
        telemetry.addData("Transfer (B)", transfer.getPower());
        telemetry.addData("Nectar shooter (X)", shooter_nectar.getPower());
        telemetry.addData("Pollen shooter (Y)", shooter_pollen.getPower());
        telemetry.addData("pollen shooter Velocity: ", shooter_pollen.getVelocity());
        telemetry.addData("Nectar shooter Velocity: ", shooter_nectar.getVelocity());
        telemetry.addData("Pollen Target Velocity: ", targetV_pollen);
        telemetry.addData("P", kP_pol);
        telemetry.addData("I", kI_pol);
        telemetry.addData("D", kD_pol);
        telemetry.addData("F", kF_pol);

        telemetry.update();
    }

    private void robotCentricDrive() {
        double y = -gamepad1.left_stick_y; // Forward (stick y is negative when pushed up)
        double x = gamepad1.left_stick_x; // Strafe, scaled to counter imperfect strafing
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
        if (max > 1.0) {
            frontLeftPower /= max;
            backLeftPower /= max;
            frontRightPower /= max;
            backLeftPower /= max;

        }

        frontLeft.setPower(frontLeftPower); // divide by max later if needed
        backLeft.setPower(backLeftPower);
        frontRight.setPower(frontRightPower);
        backRight.setPower(backRightPower);
    }

    private void setHardwareMappings() {
        // Control Hub ports: 0 frontLeft, 1 frontRight, 2 backRight, 3 backLeft
        frontLeft = hardwareMap.get(DcMotorEx.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotorEx.class, "frontRight");
        backLeft = hardwareMap.get(DcMotorEx.class, "backLeft");
        backRight = hardwareMap.get(DcMotorEx.class, "backRight");

        // Expansion Hub
        shooter_nectar = hardwareMap.get(DcMotorEx.class, "shooter2");
        shooter_pollen = hardwareMap.get(DcMotorEx.class, "shooter1");
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        transfer = hardwareMap.get(DcMotorEx.class, "transfer");
        //Servos
        gate_pollen = hardwareMap.get(Servo.class, "gate");
        gate_nectar = hardwareMap.get(Servo.class, "nectarGate");
        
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

        gate_pollen.setDirection(Servo.Direction.REVERSE);

    }

    private void setMotorsDirections() {
        // Standard goBILDA mecanum setup: left side reversed.
        // If the robot drives backward when you push forward, swap all four.
        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backRight.setDirection(DcMotor.Direction.REVERSE);
        // Flip any of these if that mechanism spins the wrong way
        intake.setDirection(DcMotor.Direction.REVERSE);
        transfer.setDirection(DcMotor.Direction.FORWARD);
        shooter_nectar.setDirection(DcMotor.Direction.FORWARD);
        shooter_pollen.setDirection(DcMotor.Direction.FORWARD);
    }

    private void shootAll() {
        shootPollen();
        shootNectar();
    }

//    private void forceShootAll() {
//        gate_pollen.setPosition(open_gate_pollen);
//        gate_nectar.setPosition(open_gate_nectar);
//        shooter_nectar.setPower(1.0);
//        shooter_pollen.setPower(1.0);
//    }

    private void shootPollen() {
        shooter_pollen.setVelocity(targetV_pollen);
        // Gate opens only while the flywheel is at speed. A shot slows the wheel,
        // which closes the gate until it recovers, so each ball leaves at the same speed.
        if (Math.abs(deltaV_pollen) < tolerance_pollen_gate) {
            gate_pollen.setPosition(open_gate_pollen);
        } else {
            gate_pollen.setPosition(close_gate_pollen);
        }

        if(Math.abs(deltaV_pollen) < tolerance_pollen) {
            intake.setPower(1.0);
            transfer.setPower(1.0);
        }
    }


    private void shootNectar() {
        shooter_nectar.setVelocity(targetV_nectar);
        if (Math.abs(deltaV_nectar) < tolerance_nectar) {
            gate_nectar.setPosition(open_gate_nectar);
        } else {
            gate_nectar.setPosition(close_gate_nectar);
        }
    }

    private void closeGates() {
        gate_pollen.setPosition(close_gate_pollen);
        gate_nectar.setPosition(close_gate_nectar);
    }

    private void measure() {
        currentV_pollen = shooter_pollen.getVelocity();
        currentV_nectar = shooter_nectar.getVelocity();
        deltaV_pollen = (targetV_pollen - currentV_pollen);
        deltaV_nectar = (targetV_nectar - currentV_nectar);
    }

}
