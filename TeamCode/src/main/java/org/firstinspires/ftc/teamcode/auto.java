package org.firstinspires.ftc.teamcode;
import androidx.annotation.NonNull;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

@Autonomous(name = "fart", group = "Gamma")
public class auto extends LinearOpMode
{
    private DcMotor frontLeftMotor;
    private DcMotor backLeftMotor;
    private DcMotor frontRightMotor;
    private DcMotor backRightMotor;
    private DcMotorEx launcherMotor;
    private DcMotor intakeMotor;
    private DcMotor intakeMotor2;
    private void initializeMotors()
    {
        launcherMotor = hardwareMap.get(DcMotorEx.class, "launcherMotor");
        launcherMotor.setDirection(DcMotor.Direction.FORWARD);
        launcherMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        launcherMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        intakeMotor = hardwareMap.dcMotor.get("intakeMotor");
        intakeMotor2 = hardwareMap.dcMotor.get("intakeMotor2");

        frontLeftMotor = hardwareMap.dcMotor.get("frontLeftMotor");
        backLeftMotor = hardwareMap.dcMotor.get("backLeftMotor");
        frontRightMotor = hardwareMap.dcMotor.get("frontRightMotor");
        backRightMotor = hardwareMap.dcMotor.get("backRightMotor");

        // Reverse the left side maybe
//        frontLeftMotor.setDirection(DcMotor.Direction.REVERSE);
        frontLeftMotor.setDirection(DcMotor.Direction.FORWARD);
        backLeftMotor.setDirection(DcMotor.Direction.FORWARD);
        frontRightMotor.setDirection(DcMotor.Direction.FORWARD);
        backRightMotor.setDirection(DcMotor.Direction.FORWARD);

        // Stop immediately when power is zero
        frontLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }
    public double getPos(@NonNull DcMotor motor) {
        return 360 * (motor.getCurrentPosition() / 537.6);
    }
    public void move(double y, double x, double rx, int time) {
        // while not out of time be in time
        while (opModeIsActive() && System.currentTimeMillis() < System.currentTimeMillis() + time) {
            double max = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
            frontLeftMotor.setPower((y + x + rx) / max);
            backLeftMotor.setPower((y - x + rx) / max);
            frontRightMotor.setPower((y - x - rx) / max);
            backRightMotor.setPower((y + x - rx) / max);

            telemetry.addData("frontLeftMotor", getPos(frontLeftMotor));
            telemetry.addData("back LeftMotor", getPos(backLeftMotor));
            telemetry.addData("frontrightMoto", getPos(frontRightMotor));
            telemetry.addData("backrightMotor", getPos(backRightMotor));
            telemetry.update();
            idle();
        }
        // stop moving
        frontLeftMotor.setPower(0);
        backLeftMotor.setPower(0);
        frontRightMotor.setPower(0);
        backRightMotor.setPower(0);
    }
    @Override public void runOpMode() throws InterruptedException {
        initializeMotors();
        telemetry.addLine("Ready!");
        telemetry.update();
        waitForStart();

        launcherMotor.setVelocity(900.0);
        move(0, -0.5, 0, 1000);
        intakeMotor.setPower(1);
        intakeMotor2.setPower(1);
        move(0,0 ,0, 1000);
        move(0,0.5,0, 1000);
    }

}
