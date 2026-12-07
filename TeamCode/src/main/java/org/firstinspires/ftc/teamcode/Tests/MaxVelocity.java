package org.firstinspires.ftc.teamcode.Tests;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.linearOpMode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

// Value found in trial 1: 2620
@TeleOp(name = "Max Velocity Test")
public class MaxVelocity extends OpMode {
    DcMotorEx shooter;
    double currentVelocity;
    double maxVelocity = 0.0;

    @Override
    public void init() {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    @Override
    public void loop() {
        shooter.setPower(1.0);
        currentVelocity = shooter.getVelocity();
        if (currentVelocity > maxVelocity) {
            maxVelocity = currentVelocity;
        }

        telemetry.addData("Current Velocity: ", currentVelocity);
        telemetry.addData("Maximum Velocity: ", maxVelocity);
        telemetry.update();
    }
}

