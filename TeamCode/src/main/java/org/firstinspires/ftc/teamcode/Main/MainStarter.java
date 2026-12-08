package org.firstinspires.ftc.teamcode.Main;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "Simple TeleOp [Starter bot]")
public class MainStarter extends OpMode {
    DcMotorEx rightDrive;
    DcMotorEx leftDrive;
    DcMotorEx intake;
    DcMotorEx shooter;

    CRServo leftIntake;
    CRServo rightIntake;

    CRServo rightTransfer;
    CRServo leftTransfer;
    private double leftInput;
    private double rightInput;

    double rightTrigger;
    double leftTrigger;

    private double left;
    private double right;
    private double rotation;


    double shootPower;
    double shootVelocity;
    double delta;
    double optimalVelocity;


    @Override
    public void init() {
        telemetry.addData("Status", "Initialized");

        rightDrive = hardwareMap.get(DcMotorEx.class, "right_drive");
        leftDrive = hardwareMap.get(DcMotorEx.class, "left_drive");
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");

        leftIntake = hardwareMap.get(CRServo.class, "flower_left");
        rightIntake = hardwareMap.get(CRServo.class, "flower_right");
        rightTransfer = hardwareMap.get(CRServo.class, "transfer_right");
        leftTransfer = hardwareMap.get(CRServo.class, "transfer_left");


        leftDrive.setDirection(DcMotorEx.Direction.REVERSE);
        rightDrive.setDirection(DcMotorEx.Direction.FORWARD);
        intake.setDirection(DcMotorEx.Direction.FORWARD);
        shooter.setDirection(DcMotorEx.Direction.FORWARD);

        leftIntake.setDirection(CRServo.Direction.REVERSE);
        rightIntake.setDirection(CRServo.Direction.FORWARD);
        rightTransfer.setDirection(CRServo.Direction.FORWARD);
        leftTransfer.setDirection(CRServo.Direction.REVERSE);


        shootPower = 0;
        optimalVelocity = 2000;

    }

    @Override
    public void loop() {
        //Drivetrain
        leftInput = gamepad1.left_stick_y;
        rightInput = -gamepad1.left_stick_y;
        rotation = gamepad1.right_stick_y;

        if (rotation > 0.05 || rotation < -0.05) {
            left = rotation;
            right = rotation; // switch (+/-) if needed
        }
        else {
            left = leftInput;
            right = rightInput;
        }

        leftDrive.setPower(left);
        rightDrive.setPower(right);

        // Shooter
        shootVelocity = shooter.getVelocity();
        delta = shootVelocity - optimalVelocity;

        leftTrigger = gamepad1.left_trigger;
        rightTrigger = gamepad1.right_trigger;
        // Tune motor power values
        if (gamepad1.b) { // 'b' is right button on right side of gamepad
            shooter.setPower(1.0);
//            if (delta < -100) {
//                shootPower = 0.9;
//            }
//            if (delta < 100 && delta > -100) {
//                shootPower = 0.55;
//                leftIntake.setPower(0.8);
//                rightIntake.setPower(0.8);
//            }
//            if (delta > 100) {
//                shootPower = 0.45;
//            }
        }
        else {
            shooter.setPower(0);
        }



        intake.setPower(leftTrigger); // adjust if needed
        leftIntake.setPower(leftTrigger);
        rightIntake.setPower(leftTrigger);
        leftTransfer.setPower(leftTrigger);
        rightTransfer.setPower(leftTrigger);

        telemetry.addData("Right Trigger Value", rightTrigger);
        telemetry.addData("Shooter Velocity", shooter.getVelocity());
        telemetry.addData("shooter button pressed?: ", gamepad1.b);
        telemetry.update();


    }
}
