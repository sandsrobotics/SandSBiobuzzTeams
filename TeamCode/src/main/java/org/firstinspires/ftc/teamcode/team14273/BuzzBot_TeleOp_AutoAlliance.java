package org.firstinspires.ftc.teamcode.team14273;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.team14273.RobotParts.BuzzBot1.BB1_Intake;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.BuzzBot1.BB1_Misc;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.BuzzBot1.BB1_Turret;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.BuzzBot1.PartsBB1;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.Common.ButtonMgr;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.Common.Parts;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.Common.TelemetryMgr;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.Common.TelemetryMgr.Category;
import org.firstinspires.ftc.teamcode.team14273.Tools.DataTypes.Position;

@TeleOp(name = "0 BuzzBot TeleOp Auto Alliance", group = "14273")
//@Disabled
public class BuzzBot_TeleOp_AutoAlliance extends LinearOpMode {

    public Parts parts;

    boolean teamRed = BB1_Misc.isAllianceRed();

    @Override
    public void runOpMode() {

        parts = new PartsBB1(this);

        parts.useODO = false;
        parts.usePinpoint = true;
        parts.useLimeLight = false; //true; //false
        parts.useIMU = false;
        parts.useSlamra = false;
        parts.useNeoMatrix = false;
        parts.useAprilTag = false;
        parts.useDrivetrainEncoders = true;
        parts.reverseDrive = false;
        parts.useDistanceSensors = false;
        parts.fieldStartPosition = new Position(0,0,180);  // center, facing back wall
            // reminder: Y goes away from red.
        parts.speedMaximum = 1;
//        DSAprilTag.USE_WEBCAM = true;
        parts.useForzaControls = false;
        BB1_Misc.modeDemo = false;
        BB1_Misc.useLedLightShow = false;

        BB1_Misc.setTeleOp();

        settingsOverride();

        parts.setup();
        settingsOverrideParts();
        parts.preInit();

        TelemetryMgr.setDebugLevel(10);
        TelemetryMgr.enableAllCategories();
        TelemetryMgr.disableEXTCategories();
        TelemetryMgr.disableCategories(Category.AUTODRIVE, Category.USERDRIVE, Category.IMU);
//        parts.opMode.telemetry.setMsTransmissionInterval(11);

        /* Init Loop */
        while (!isStarted()) {
            TelemetryMgr.message(Category.MANDATORY, "Press Play to start");
            TelemetryMgr.message(Category.MANDATORY, "Heading", (parts.positionMgr.headingOnly==null) ? "(null)" : parts.positionMgr.headingOnly.toString(2));
            TelemetryMgr.message(Category.MANDATORY, "(Press UP) Team", teamRed ? "Red" : "Blue");
            TelemetryMgr.message(Category.MANDATORY, "(Press X) Drive",  parts.useForzaControls ? "Forza" : "Arcade");
            TelemetryMgr.message(Category.MANDATORY, "(Press B) SlowShoot", BB1_Turret.slowForTest ? "True" : "False");
            TelemetryMgr.message(Category.MANDATORY, "(Press DOWN) Center Position");
            TelemetryMgr.message(Category.MANDATORY, "(Press LEFT) Audience R/B Position");
            TelemetryMgr.message(Category.MANDATORY, "(Press RIGHT) Far R/B Position");
            parts.initLoop();
            if (parts.buttonMgr.getState(1, ButtonMgr.Buttons.dpad_up, ButtonMgr.State.wasTapped)) {
                teamRed = !teamRed;
                if (teamRed) BB1_Misc.setAllianceRed(); else BB1_Misc.setAllianceBlue();
            }
            if (parts.buttonMgr.getState(1, ButtonMgr.Buttons.x, ButtonMgr.State.wasPressed))
                parts.useForzaControls = !parts.useForzaControls;
            if (parts.buttonMgr.getState(1, ButtonMgr.Buttons.b, ButtonMgr.State.wasPressed))
                BB1_Turret.slowForTest = !BB1_Turret.slowForTest;
            if (parts.buttonMgr.getState(1, ButtonMgr.Buttons.dpad_down, ButtonMgr.State.wasPressed))
                parts.pinpoint.setPosition(parts.fieldStartPosition);
            if (parts.buttonMgr.getState(1, ButtonMgr.Buttons.dpad_left, ButtonMgr.State.wasPressed)) {
                parts.pinpoint.setPosition(BB1_Misc.redOrBlue(BB1_Misc.fieldStartPositionRedAudience));
                BB1_Misc.setSideAudience();
            }
            if (parts.buttonMgr.getState(1, ButtonMgr.Buttons.dpad_right, ButtonMgr.State.wasPressed)) {
                parts.pinpoint.setPosition(BB1_Misc.redOrBlue(BB1_Misc.fieldStartPositionRedFar));
                BB1_Misc.setSideFar();
            }

            sleep(20);
        }

        if (teamRed) BB1_Misc.setAllianceRed();
        else BB1_Misc.setAllianceBlue();

        parts.preRun();

        // automate things that were manual:
        //   set drive speed to full, arm turret parts, turn on intake
        if (!BB1_Misc.modeDemo) BB1_Misc.fullSpeed(true);    // driver won't have to press right bumper
        BB1_Turret.armTurret(true);
        BB1_Turret.armSpinner(true);
        BB1_Intake.intakeRunning = false;
//        BB1_Tasks.smIntakeOn.restart();

        /* Run Loop */
        if (opModeIsActive()) {
            while (opModeIsActive()) {
                parts.runLoop();
            }
        }

        parts.stop();
    }

    public void settingsOverride() {
        // team color?  better to hold from autonomous?
//        teamRed = true;
//        if (teamRed) BB1_Misc.setAllianceBlue(); else BB1_Misc.setAllianceRed();
    }

    public void settingsOverrideParts() {
        // This is for overrides to parts.xxx; won't work until parts.setup() has created all the sub-parts
//        parts.drivetrain.accelControl = true;
//        parts.drivetrain.accelControlRamp = 125;
    }
}

//public Position turretPosition() {
//    return new Position(positionTracker.getOverridePosition()).transformPosition(new Position(-2,0,0));
//}