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
    static final double DRIVE_SECONDS = 3.0; // tune on the field

    DcMotorEx frontLeft, frontRight, backLeft, backRight;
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
        if (runtime.seconds() < DRIVE_SECONDS) {
            setDrivePower(DRIVE_POWER);
        } else {
            setDrivePower(0.0);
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

    private void setHardwareMappings() {
        // Control Hub ports: 0 frontLeft, 1 frontRight, 2 backRight, 3 backLeft
        frontLeft = hardwareMap.get(DcMotorEx.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotorEx.class, "frontRight");
        backLeft = hardwareMap.get(DcMotorEx.class, "backLeft");
        backRight = hardwareMap.get(DcMotorEx.class, "backRight");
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
    }

    private void setMotorsDirections() {
        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backRight.setDirection(DcMotor.Direction.REVERSE);
    }
}
