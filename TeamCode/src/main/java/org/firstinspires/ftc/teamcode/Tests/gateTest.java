package org.firstinspires.ftc.teamcode.Tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp(name="Gate Test")
public class gateTest extends OpMode {
    Servo gate;
    double gatePos;
    final ElapsedTime runtime = new ElapsedTime();


    @Override
    public void init() {
        gate = hardwareMap.get(Servo.class, "gate");
        gate.setDirection(Servo.Direction.REVERSE);
    }

    @Override
    public void start() {
        gatePos = 0;
        gate.setPosition(gatePos);
        runtime.reset();
    }

    @Override
    public void loop() {
        gatePos = runtime.seconds() / 25;
        gate.setPosition(gatePos);

        telemetry.addData("gate position: ", gate.getPosition());

    }
}
