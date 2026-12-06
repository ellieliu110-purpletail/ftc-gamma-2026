package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorControllerEx;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "GammaSoftware", group = "Gamma")
public class GammaSoftware extends LinearOpMode {
    private DcMotor frontLeftMotor;
    private DcMotor backLeftMotor;
    private DcMotor frontRightMotor;
    private DcMotor backRightMotor;
    private DcMotor intakeMotor;
    private DcMotor intakeMotor2;
    private DcMotorEx launcherMotor;
    private DcMotorEx launcherMotor2;
    private double launcherVelocity = 900; // Target velocity in ticks/sec

    // PID
    int mode = 0;
    private static final String[] NAMES = {"TARGET", "P", "I", "D", "F"};
    private static final double[] STEPS = {20, 0.0002, 0.00005, 0.00002, 0.00002};
    private double Launcher_P;
    private double Launcher_I;
    private double Launcher_D;
    private double Launcher_F;
    private boolean aWas, upWas, downWas, leftWas, rightWas, xWas;

    private void initializeMotors() {
        launcherMotor = hardwareMap.get(DcMotorEx.class, "launcherMotor");
        launcherMotor2 = hardwareMap.get(DcMotorEx.class, "launcherMotor2");
        intakeMotor = hardwareMap.dcMotor.get("intakeMotor");
        intakeMotor2 = hardwareMap.dcMotor.get("intakeMotor2");
        launcherMotor.setDirection(DcMotor.Direction.FORWARD);
        launcherMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        launcherMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        intakeMotor.setDirection(DcMotor.Direction.FORWARD);
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        intakeMotor2.setDirection(DcMotor.Direction.REVERSE);
        intakeMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        frontLeftMotor = hardwareMap.dcMotor.get("frontLeftMotor");
        backLeftMotor = hardwareMap.dcMotor.get("backLeftMotor");
        frontRightMotor = hardwareMap.dcMotor.get("frontRightMotor");
        backRightMotor = hardwareMap.dcMotor.get("backRightMotor");

        // Reverse the left side
        frontLeftMotor.setDirection(DcMotor.Direction.FORWARD);
        backLeftMotor.setDirection(DcMotor.Direction.REVERSE);
        frontRightMotor.setDirection(DcMotor.Direction.FORWARD);
        backRightMotor.setDirection(DcMotor.Direction.FORWARD);

        // Stop immediately when power is zero
        frontLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

    }

    private void doDriving() {
        // Forward/backward
        double y = 0;
        if (Math.abs(gamepad2.left_stick_y) > 0.1) {
            y = -gamepad2.left_stick_y;
        } else {
            y = gamepad2.right_trigger - gamepad2.left_trigger;
        }

        // Strafe left/right
        double x = gamepad2.left_stick_x;

        // Rotate
        double rx = gamepad2.right_stick_x;

        // Prevent any motor power from exceeding 1.0
        double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);

        // Calculate motor powers
        double frontLeftPower = (y + x + rx) / denominator;
        double backLeftPower = (y - x + rx) / denominator;
        double frontRightPower = (y - x - rx) / denominator;
        double backRightPower = (y + x - rx) / denominator;

        frontLeftMotor.setPower(frontLeftPower);
        backLeftMotor.setPower(backLeftPower);
        frontRightMotor.setPower(frontRightPower);
        backRightMotor.setPower(backRightPower);

        // get a reference to the motor controller and cast it as an extended functionality controller.
        // we assume it's a REV Robotics Control Hub or REV Robotics Expansion Hub (which supports the extended controller functions).
        DcMotorControllerEx motorControllerEx = (DcMotorControllerEx)launcherMotor.getController();

        // get the port number of our configured motor.
        int motorIndex = ((DcMotorEx)launcherMotor).getPortNumber();
        // change coefficients.
        PIDCoefficients pidNew = new PIDCoefficients(Launcher_P, Launcher_I, Launcher_D);
        //motorControllerEx.setPIDCoefficients(motorIndex, DcMotor.RunMode.RUN_USING_ENCODER, pidNew);

        // re-read coefficients and verify change.
        PIDCoefficients pidModified = motorControllerEx.getPIDCoefficients(motorIndex, DcMotor.RunMode.RUN_USING_ENCODER);

        telemetry.addData("Front Left", frontLeftPower);
        telemetry.addData("Back Left", backLeftPower);
        telemetry.addData("Front Right", frontRightPower);
        telemetry.addData("Back Right", backRightPower);
        telemetry.addData("Tokyo drift", x);
        telemetry.addData("Launcher Target Velocity", launcherVelocity);
        telemetry.addData("Launcher Actual Velocity", launcherMotor.getVelocity());
        telemetry.addData("P,I,D (modified)", "%.04f, %.04f, %.04f",
                pidModified.p, pidModified.i, pidModified.d);
    }

    private void doIntake() {
        // Right trigger moves ball in, left trigger moves ball out
        double inSpeed = gamepad1.right_trigger - gamepad1.left_trigger;
        intakeMotor.setPower(inSpeed);
        if (inSpeed > 0.1) {
            telemetry.addData("Working!", "Working_Right_Trigger");
        } else if (inSpeed < -0.1) {
            telemetry.addData("Working!", "Working_Left_Trigger");
        }

        if (gamepad1.left_bumper) {
            intakeMotor2.setPower(1);
        } else if (gamepad1.right_bumper){
            intakeMotor2.setPower(-1);
        } else {
            intakeMotor2.setPower(0.0);
        }

        // A moves launcher at target velocity
        if (gamepad1.a || gamepad2.a) {
            launcherMotor.setVelocity(launcherVelocity);
            launcherMotor2.setVelocity(-launcherVelocity * 2.5);
            telemetry.addData("Motor", "Working_A");
        } else if (gamepad1.b || gamepad2.b) {
            launcherMotor.setVelocity(-launcherVelocity);
            launcherMotor2.setVelocity(launcherVelocity * 2.5);
        } else {
            launcherMotor.setVelocity(0.0);
            launcherMotor2.setVelocity(0.0);
        }

    }

    @Override public void runOpMode() throws InterruptedException {
        // Initialize hardware ONCE
        initializeMotors();
        telemetry.addLine("Ready!");
        telemetry.update();
        waitForStart();
        while (opModeIsActive()) {
            changeVPID();
            doDriving();
            doIntake();
            telemetry.update();
        }

    }

    private void changeVPID(){
        if (gamepad1.dpadRightWasPressed()){
            mode ++;
            if (mode > 4){
                mode = 0;
            }
        }

        if (gamepad1.dpadRightWasPressed()){
            mode --;
            if (mode < 0){
                mode = 4;
            }
        }

        if (gamepad1.dpadUpWasPressed()){
            // Velocity
            if (mode == 0) {
                launcherVelocity += STEPS[0];

                if (launcherVelocity > 2000){
                    launcherVelocity = 2000;
                }
            }
            // P
            if (mode == 1){
                Launcher_P += STEPS[mode];
            }
            if (mode == 2){
                Launcher_I += STEPS[mode];
            }
            if (mode == 3){
                Launcher_D += STEPS[mode];
            }
            if (mode == 4){
                Launcher_F += STEPS[mode];
            }
        } if (gamepad1.dpadDownWasPressed()) {
            // Velocity
            if (mode == 0) {
                launcherVelocity -= STEPS[0];

                if (launcherVelocity < 0) {
                    launcherVelocity = 0;
                }
            }
            if (mode == 1){
                Launcher_P -= STEPS[mode];
            }
            if (mode == 2){
                Launcher_I -= STEPS[mode];
            }
            if (mode == 3){
                Launcher_D -= STEPS[mode];
            }
            if (mode == 4){
                Launcher_F -= STEPS[mode];
            }
        }

        telemetry.addData("Mode:", NAMES[mode]);
    }
}

// OPERATOR:
// INTAKE: right trigger, REVERSE: left trigger,  can change if clicked half way
// INTAKE 2: right bumper, REVERSE: left bumper, cannot change if clicked half way
// LAUNCHER: press a to launch, REVERSE: b
// FLOWER: hold x, release x
// VELOCITY: dpad up to increase by 20, dpad down to decrease by 20

// DRIVER:
// FORWARD: right trigger, BACKWARDS: left trigger,  can change if clicked half way
// TURNING: right joystick, LEFT: left, RIGHT: right
// STRAFE, "WEIRD TURN": left joystick, LEFT: left, RIGHT: right
