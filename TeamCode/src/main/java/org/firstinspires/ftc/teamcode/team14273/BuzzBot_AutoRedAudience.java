package org.firstinspires.ftc.teamcode.team14273;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.team14273.RobotParts.BuzzBot1.BB1_Misc;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.BuzzBot1.BB1_TasksAutoRedAud;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.BuzzBot1.BB1_Turret;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.BuzzBot1.PartsBB1;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.Common.ButtonMgr;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.Common.Parts;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.Common.TelemetryMgr;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.Common.TelemetryMgr.Category;

@Autonomous(name = "1 BuzzBot Auto Red Audience", group = "14273")
public class BuzzBot_AutoRedAudience extends  LinearOpMode {

    public Parts parts;

    boolean teamRed = true;
    boolean startAudience = true;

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
//        LK: the field start position is stored in BB1_Misc; let's edit it there and not cause confusion
//        parts.fieldStartPosition = new Position(63, -16, 180);  // p_startAutoRedAudience.
        // reminder: Y goes away from red, x toward audience
        parts.speedMaximum = 1;
//        DSAprilTag.USE_WEBCAM = true;
        parts.useForzaControls = false;
        BB1_Misc.modeDemo = false;
        BB1_Misc.useLedLightShow = false;

        BB1_Misc.setAuto();

        settingsOverride();

        if (teamRed) BB1_Misc.setAllianceRed(); else BB1_Misc.setAllianceBlue();
        if (startAudience) BB1_Misc.setSideAudience(); else BB1_Misc.setSideFar();
        parts.fieldStartPosition = BB1_Misc.fieldStartPosition;

        parts.setup();
        settingsOverrideParts();
        parts.pinpoint.pinpointFieldStart = BB1_Misc.fieldStartPosition;
        parts.drivetrain.accelControl = false;
        parts.preInit();

//        parts.controls.controlMode=100;  // use this for special auto-testing controls (if needed)

        TelemetryMgr.setDebugLevel(10);
        TelemetryMgr.enableAllCategories();
        TelemetryMgr.disableEXTCategories();

        /* Init Loop */
        while (!isStarted()) {
            TelemetryMgr.message(Category.MANDATORY, "Press Play to start");
            TelemetryMgr.message(Category.MANDATORY, "Heading", (parts.positionMgr.headingOnly==null) ? "(null)" : parts.positionMgr.headingOnly.toString(2));
            TelemetryMgr.message(Category.MANDATORY, "(Press UP) Team,", teamRed ? "Red" : "Blue");
            TelemetryMgr.message(Category.MANDATORY, "(Press Down) Audience/Score,", startAudience ? "Audience" : "Score");

            parts.initLoop();
            if (parts.buttonMgr.getState(1, ButtonMgr.Buttons.dpad_up, ButtonMgr.State.wasTapped)) {
                teamRed = !teamRed;
                if (teamRed) BB1_Misc.setAllianceRed(); else BB1_Misc.setAllianceBlue();
                parts.fieldStartPosition = BB1_Misc.fieldStartPosition;
                parts.pinpoint.pinpointFieldStart = BB1_Misc.fieldStartPosition;
                parts.pinpoint.preRun();
            }
            if (parts.buttonMgr.getState(1, ButtonMgr.Buttons.dpad_down, ButtonMgr.State.wasTapped)) {
                startAudience = !startAudience;
                if (startAudience) BB1_Misc.setSideAudience(); else BB1_Misc.setSideFar();
                parts.fieldStartPosition = BB1_Misc.fieldStartPosition;
                parts.pinpoint.pinpointFieldStart = BB1_Misc.fieldStartPosition;
                parts.pinpoint.preRun();
            }

            sleep(20);
        }

        parts.preRun();

        BB1_Turret.armTurret(false);
        BB1_Turret.armSpinner(false);

        if (startAudience) BB1_TasksAutoRedAud.smAutoRedAudOrchestrator.restart();
        // TODO
        //  else BB1_TasksAutoRedScore.smAutoRedOrchestrator.restart();

        /* Run Loop */
        if (opModeIsActive()) {
            while (opModeIsActive()) {
                parts.autoRunLoop();
            }
        }
        parts.stop();
    }

    public void settingsOverride(){
        teamRed = true;
        startAudience = true;
    }

    public void settingsOverrideParts() {
        // This is for overrides to parts.xxx; won't work until parts.setup() has created all the sub-parts
//        parts.drivetrain.accelControl = true;
//        parts.drivetrain.accelControlRamp = 125;
    }
}