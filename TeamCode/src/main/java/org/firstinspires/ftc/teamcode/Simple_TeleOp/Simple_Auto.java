package org.firstinspires.ftc.teamcode.Simple_TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

/*
    Leave Auto: drive straight forward for DRIVE_SECONDS, then stop.
    Hardware names and motor directions match TeleOp_Simple_Main - change both together.
 */
@Autonomous(name = "Leave Auto")
public class Simple_Auto extends OpMode {

    static final double DRIVE_POWER = 0.5;

    static final double SHOOT_SECONDS = 15;
    static final double DRIVE_SECONDS = 18; // tune on the field

    double targetV_pollen = 2000;
    double targetV_nectar = 2200;
    double kP_pol = 1.30;
    double kI_pol = 1.05;
    double kD_pol = 0;
    double kF_pol = 10.5;
    double kP_nect = 1.65;
    double kI_nect = 1.25;
    double kD_nect = 0;
    double kF_nect = 12.5;


    DcMotorEx frontLeft, frontRight, backLeft, backRight, shooterNectar, shooterPollen;
    final ElapsedTime runtime = new ElapsedTime();

    @Override
    public void init() {
        setHardwareMappings();
        setMotorsDirections();
        setMotorsBehaviors();
        telemetry.addLine("Ready - press START");
        telemetry.update();
    }

    @Override
    public void start() {
        // Start timing when the match starts, not when INIT is pressed
        runtime.reset();
    }

    @Override
    public void loop() {
        // loop() is called repeatedly by the SDK - never block in here with a while loop
        if (runtime.seconds() < SHOOT_SECONDS) {
            shoot();
        } else if (runtime.seconds() < DRIVE_SECONDS && runtime.seconds() > SHOOT_SECONDS) {
            setDrivePower(0.7);
        }
        else {
            stop();
        }

        telemetry.addData("Time", "%.1f / %.1f s", runtime.seconds(), DRIVE_SECONDS);
        telemetry.update();
    }

    @Override
    public void stop() {
        setDrivePower(0.0);
    }

    private void setDrivePower(double power) {
        frontLeft.setPower(power);
        frontRight.setPower(power);
        backLeft.setPower(power);
        backRight.setPower(power);
    }

    private void shoot() {
        shooterNectar.setVelocity(targetV_nectar);
        shooterPollen.setVelocity(targetV_pollen);

    }

    private void setHardwareMappings() {
        // Control Hub ports: 0 frontLeft, 1 frontRight, 2 backRight, 3 backLeft
        frontLeft = hardwareMap.get(DcMotorEx.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotorEx.class, "frontRight");
        backLeft = hardwareMap.get(DcMotorEx.class, "backLeft");
        backRight = hardwareMap.get(DcMotorEx.class, "backRight");
        shooterPollen = hardwareMap.get(DcMotorEx.class, "shooter1");
        shooterNectar = hardwareMap.get(DcMotorEx.class, "shooter2");

    }

    private void setMotorsBehaviors() {
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        shooterNectar.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooterPollen.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        shooterPollen.setVelocityPIDFCoefficients(kP_pol, kI_pol, kD_pol, kF_pol);
        shooterNectar.setVelocityPIDFCoefficients(kP_nect, kI_nect, kD_nect, kF_nect);

    }

    private void setMotorsDirections() {
        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backRight.setDirection(DcMotor.Direction.REVERSE);
        shooterNectar.setDirection(DcMotor.Direction.REVERSE);
        shooterNectar.setDirection(DcMotor.Direction.FORWARD);
    }
}
