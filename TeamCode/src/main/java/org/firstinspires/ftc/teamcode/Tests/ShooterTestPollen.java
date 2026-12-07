package org.firstinspires.ftc.teamcode.Tests;

import static java.lang.Math.max;
import static java.lang.Math.min;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/*
 How to find baseline PIDF values
 1. Find max velocity (maxV; see "maxVelocity.java")
 2. kF = 32767 / maxV
 3. kP = 0.1 x F
 4. kI = 0.1 x P
 5. kD = 0 (by default - tune higher if
 Tuning guide
 Tuning the Position P Value
      The simplest customization to make to your PIDF values is to
      tune the position P value. The higher the value is, the faster the motor will move
      towards the target. However, if the value is too high, then the motor will overshoot
      the target and begin to oscillate.Tuning the Velocity PIDF Value
 Tuning the F value
      The F value is used to make a guess for what the motor power
      should be in a perfect system, based on the maximum velocity of
      your mechanism. Therefore, you should leave it at the value calculated
      in the section titled Calculating PIDF Values from Maximum Velocity.
 The remaining values (P, I, and D) work as they do in any other PID closed-loop system.
      There are many ways to tune these, which you can research yourself.
      Remember that the target value is a velocity, not a position.
 This YouTube video made by Worcester Polytechnic Institute serves as a starting point: https://www.youtube.com/watch?v=2Yif6PdXPWg.
*/


@TeleOp(name="Shooter Test - Nectar")
public class ShooterTestPollen extends OpMode {
    DcMotorEx motor1;
    double maxV = 2620;
    double defaultkF = 32767 / maxV;
    double defaultkP = 0.1 * defaultkF;
    double defaultkI = 0.1 * defaultkP;
    double defaultkD = 0;
    Boolean change_kI;

    double kP;
    double kI;
    double kD;
    double kF;
    double targetVelocity;
    int mode;

    double currentVelocity;

    String modeName;

    @Override
    public void init() {
        motor1 = hardwareMap.get(DcMotorEx.class, "shooter");
        motor1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motor1.setDirection(DcMotorSimple.Direction.REVERSE);
        kP = defaultkP;
        kI = defaultkI;
        kD = defaultkD;
        kF = defaultkF;
        motor1.setVelocityPIDFCoefficients(kP, kI, kD, kF);
        change_kI = false;

        mode = 0;

        targetVelocity = 1430;
        telemetry.addData("Status: ","Initialized");
        telemetry.update();
    }

    @Override
    public void loop() {
        motor1.setVelocity(targetVelocity);
        currentVelocity = motor1.getVelocity();


        if (gamepad1.rightStickButtonWasPressed()) {
            if (mode + 1 <= 4) {
                mode += 1;
            }
            else {
                mode = 0;
            }
        }

        if (mode == 0) {
            modeName = "--- Velocity ---";
            if (gamepad1.dpadUpWasPressed()) {
                targetVelocity += 5;
            }
            else if (gamepad1.dpadDownWasPressed()) {
                targetVelocity -= 5;
            }

        } else if (mode == 1) {
            modeName = "--- kP ---";
            if (gamepad1.dpadUpWasPressed()) {
                kP += 0.1;
            }
            else if (gamepad1.dpadDownWasPressed()) {
                kP -= 0.1;
            }

        } else if (mode == 2) {
            modeName = "--- kI ---";
            if (gamepad1.dpadUpWasPressed()) {
                kI += 0.005;
            }
            else if (gamepad1.dpadDownWasPressed()) {
                kI -= 0.005;
            }

        } else if (mode == 3) {
            modeName = "--- kD ---";
            if (gamepad1.dpadUpWasPressed()) {
                kD += 0.1;
            }
            else if (gamepad1.dpadDownWasPressed()) {
                kD -= 0.1;
            }

        } else if (mode == 4) {
            modeName = "--- kF ---";
            if (gamepad1.dpadUpWasPressed()) {
                kF += 0.1;
            }
            else if (gamepad1.dpadDownWasPressed()) {
                kF -= 0.1;
            }

        }

        telemetry.addData("Motor power:", motor1.getPower());
        telemetry.addData("Target Velocity: ", targetVelocity);
        telemetry.addData("Mode: ", modeName);
        telemetry.addData("Motor Velocity: ", currentVelocity);
        telemetry.addData("kP: ", kP);
        telemetry.addData("kI: ", kI);
        telemetry.addData("kD: ", kD);
        telemetry.addData("kF: ", kF);

        telemetry.update();

    }
}
