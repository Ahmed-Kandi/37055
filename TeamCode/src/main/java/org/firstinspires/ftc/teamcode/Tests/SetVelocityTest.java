package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "Set Velocity Test")

public class SetVelocityTest extends OpMode {
    DcMotorEx shooter;
    double targetVelocity;

    @Override
    public void init() {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        targetVelocity = 1000;
    }

    @Override
    public void loop() {
        if (gamepad1.a) {

            shooter.setPower(0.6);
        }
        else {
            shooter.setVelocity(targetVelocity);
        }

    }
}
