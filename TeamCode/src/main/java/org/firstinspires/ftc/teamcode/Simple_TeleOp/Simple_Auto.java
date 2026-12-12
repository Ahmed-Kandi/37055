package org.firstinspires.ftc.teamcode.Simple_TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

//@Autonomous(name = "Leave Auto")
public class Simple_Auto extends OpMode {

    DcMotorEx frontLeft, frontRight, backLeft, backRight, shooter_pollen, shooter_nectar;
    ElapsedTime runtime;

    double kP_pol = 1.30;
    double kI_pol = 1.05;
    double kD_pol = 0;
    double kF_pol = 10.5;
    double kP_nect = 1.65;
    double kI_nect = 1.25;
    double kD_nect = 0;
    double kF_nect = 12.5;

    double moveDuration = 3;
    double shootTimeStop = 20;

    double opVelocity_pollen = 2000;
    double opVelocity_nectar = 2100;


    @Override
    public void init() {
        setHardwareMappings();
        setMotorsDirections();
        setMotorsBehaviors();

    }

    @Override
    public void start() {
        runtime.reset();
    }

    @Override
    public void loop() {
        while (runtime.seconds() < moveDuration) {
            frontLeft.setPower(0.5);
            frontRight.setPower(0.5);
            backLeft.setPower(0.5);
            backRight.setPower(0.5);
        }
        if (runtime.seconds() > moveDuration + 3 && runtime.seconds() < shootTimeStop) {
            shooter_pollen.setVelocity(opVelocity_pollen);
            shooter_nectar.setVelocity(opVelocity_nectar);
        }
    }

    private void setHardwareMappings() {
        frontLeft = hardwareMap.get(DcMotorEx.class, "FrontLeft");
        frontRight = hardwareMap.get(DcMotorEx.class, "FrontRight");
        backLeft = hardwareMap.get(DcMotorEx.class, "BackLeft");
        backRight = hardwareMap.get(DcMotorEx.class, "BackRight");
        shooter_nectar = hardwareMap.get(DcMotorEx.class, "shooter 1");
        shooter_pollen = hardwareMap.get(DcMotorEx.class, "shooter 2");

    }
    private void setMotorsBehaviors() {
        // drive motors
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        // other motors


        // drive motor modes
        frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        shooter_nectar.setVelocityPIDFCoefficients(kP_nect, kI_nect, kD_nect, kF_nect);
        shooter_pollen.setVelocityPIDFCoefficients(kP_pol, kI_pol, kD_pol, kF_pol);
    }

    private void setMotorsDirections() {
        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backRight.setDirection(DcMotor.Direction.REVERSE);

    }
}
