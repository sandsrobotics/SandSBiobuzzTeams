package org.firstinspires.ftc.teamcode.team14273.RobotParts.BuzzBot1;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.PIDCoefficients;

import org.firstinspires.ftc.teamcode.team14273.RobotParts.Common.Parts;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.Common.StateMachine;
import org.firstinspires.ftc.teamcode.team14273.Tools.DataTypes.NavigationTarget;
import org.firstinspires.ftc.teamcode.team14273.Tools.DataTypes.Position;
import org.firstinspires.ftc.teamcode.team14273.Tools.DataTypes.PositionTolerance;
import org.firstinspires.ftc.teamcode.team14273.Tools.Functions;


public class BB1_TasksAutoRedAud {

    public static Parts parts;

    public static StateMachine smAutoRedAudShootPreloaded;
    public static StateMachine smAutoRedAudPickupFromCorner;
    public static StateMachine smAutoRedAudCheckForTipOne;
    public static StateMachine smAutoRedAudMoveToRedScore;
    public static StateMachine smAutoRedAudShootToRedScore;
    public static StateMachine smAutoRedAudPickupRedScoreFlower;
    public static StateMachine smAutoRedAudPark;

    public static StateMachine smAutoRedAudOrchestrator;


    public static StateMachine smAutoFarGotoShoot180;
    public static StateMachine smAutoFarGotoShoot90;
    public static StateMachine smAutoFarSpike3;

    public static StateMachine smAutoFarHumanArea;
    public static StateMachine smAutoFarHumanAreaV2;

    public static double autoSpeed = 1.0;
    static PIDCoefficients HighPID = new PIDCoefficients(0.12,0.0012,0.006);  // is 0.03 is PartsTB

    public static void setup(Parts p) {
        parts = p;
    }

    public static void initialize(){
        buildStateMachines();
    }

    static void buildStateMachines() {
        StateMachine task;

        // reminder: X is toward audience, Y is away from red team

        // This robot is fast so it might pass right through a transition point without registering
        // (and then reverse to go back to it)
        // The trick will be to find tolerance parameters and map the navigation points
        // in such a way as to avoid this problem.
        // Or don't use noSlow but make large tolerance values to minimize slowing.
        // Or: (new) use a higher PID in the NavTarget if you don't care about overshoot

        /*
        Auto Red Audience : 1 Tip + Park:
        	1. Start RedAudience.
	        2. Shoot Pre-loaded pollen.
	        3. Move to Red-Park-Zero.

        Auto Red Audience: 2 Tip + Park:
            1. Start RedAudience.
            2. Shoot Pre-Loaded pollen.
            3. Pickup from RedAudCorner.
            4. Check for Tip-One.
            5. Move to RedScoring
            6. Shoot to RedScoring
            7. Pickup from RedScoring Flower
            8. Shoot to RedScoring.
            9. Move to Red-Park-Zero.
        */

        // suggestion:  Make different actions different tasks with an orchestrator task that
        // runs them all and can adjust for time remaining, etc.
        // Do not give the orchestrator task the same group name or it will be stopped by the subtasks.


        Position p_startAutoRedAud          = new Position(62.5, -16.5, 180);
        Position p_shootAutoRedAudPreload   = new Position(56.5, -16.5, 180);

        Position p_parkRedZero              = new Position(-20, -62, 180);
        Position p_nearRedAudCorner         = new Position(63, -47, -90);
        Position p_atRedAudCorner           = new Position(64, -63, -90);
        Position p_atRedAudCornerStrafe     = new Position(54, -63, -90);

        Position p_preCheckForTipOne           = new Position(56, -51.5, -90);
        Position p_checkForTipOne           = new Position(48.5, -38, 155);
        Position p_atRedScore               = new Position(-54.5, -36, 180);

        Position p_nearRedScoreFlower       = new Position(-47.5, -25, 180);
        Position p_atRedScoreFlower         = new Position(-57, -25, 180);
        Position p_atRedScoreFlowerStrafe   = new Position(-57, -21, 180);
        Position p_atRedScoreFlowerStrafe2   = new Position(-51, -21, 180);
        Position p_atRedScoreFlowerStrafe3   = new Position(-40, -33, 130);

        Position p_atRedScorePostFlower   = new Position(-52, -18, 132);

        autoSpeed = 0.75; //1.0; //0.75;  //0.5;  // todo: remember to change this back to 1

        smAutoRedAudPickupFromCorner = new StateMachine("ARAPickupFromCorner");
        task = smAutoRedAudPickupFromCorner;
        task.setGroups("autotest");  // will be killed by
        task.setAutoRestart(false);
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetLow(p_nearRedAudCorner)) );
        task.addWaitFor(() -> !parts.autoDrive.isNavigating);
        task.addRunOnce(BB1_Intake::intakeOn);
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetLow(p_atRedAudCorner)) );
        task.addWaitFor(() -> !parts.autoDrive.isNavigating);
//        task.addDelayOf(750); // Allow pollen to be grabbed.
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetLow(p_atRedAudCornerStrafe)) );
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetLow(p_atRedAudCorner)) );
        task.addWaitFor(() -> !parts.autoDrive.isNavigating);
//        task.addDelayOf(750); // Allow pollen to be grabbed.
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetMedium(p_preCheckForTipOne)) );
        task.addWaitFor(() -> !parts.autoDrive.isNavigating);
//        task.addDelayOf(750); // Allow pollen to be grabbed.

        smAutoRedAudPickupRedScoreFlower = new StateMachine("ARAPickupFromRedScoreFlower");
        task = smAutoRedAudPickupRedScoreFlower;
        task.setGroups("autotest");  // will be killed by
        task.setAutoRestart(false);
        task.addRunOnce(BB1_Intake::flowerDeploy);
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetMedium(p_nearRedScoreFlower)) );
        task.addWaitFor(() -> !parts.autoDrive.isNavigating);
        task.addDelayOf(500); // Allow FlowerDeploy to finish?
        //        task.addRunOnce(BB1_Intake::flowerDeploy);  // isDone?
        task.addRunOnce(BB1_Intake::intakeOn);
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetMedium(p_atRedScoreFlower)) );
        task.addWaitFor(() -> !parts.autoDrive.isNavigating);
        task.addDelayOf(500); // Allow pollen to be grabbed.
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetMedium(p_atRedScoreFlowerStrafe)) );
        task.addDelayOf(500); // Allow pollen to be grabbed.
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetMedium(p_atRedScoreFlowerStrafe2)) );
        task.addDelayOf(500); // Allow pollen to be grabbed.
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetMedium(p_atRedScoreFlowerStrafe3)) );
        task.addDelayOf(500); // Allow pollen to be grabbed.
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetMedium(p_atRedScorePostFlower)) );
        task.addWaitFor(() -> !parts.autoDrive.isNavigating);
        task.addRunOnce(BB1_Intake::flowerStow);
        task.addRunOnce(BB1_Intake::intakeOff);

        // Orchestrator Task!
        smAutoRedAudOrchestrator = new StateMachine("ARAOrch");
        task = smAutoRedAudOrchestrator;
        task.setGroups("orchestrator");  // will be killed by
        task.setAutoRestart(false);
//        task.setEndCriteria( () -> (smAutoRedAudOrchestrator.getRuntime() > 28000) && !BB1_Tasks.smLaunch.isRunning() );   // change to 28? seconds
//        task.setEndCriteriaRunnable( () -> {
//            StateMachine.stopGroups("autotest");
//            parts.autoDrive.stop();  // stop navigating
//            parts.autoDrive.addNavTargets(toTargetTransition(p_parkRedZero));
//        });

        /*
        Auto Red Audience: 2 Tip + Park:
        1. Start RedAudience.
        2. Shoot Pre-Loaded pollen.
        3. Pickup from RedAudCorner.
        4. Check for Tip-One.
        5. Move to RedScoring
        6. Shoot to RedScoring
        7. Pickup from RedScoring Flower
        8. Shoot to RedScoring.
        9. Move to Red-Park-Zero.
        */

        // 1. Start atRedAudience.

        // 2. Shoot Pre-Loaded Pollen.
        task.addRunOnce(() -> {
            BB1_Turret.armTurret(true);
            BB1_Turret.armSpinner(true);
        });
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetMedium(p_shootAutoRedAudPreload)) );
        task.addWaitFor(() -> !parts.autoDrive.isNavigating);
        task.addWaitFor(BB1_Turret::isSpinnerInToleranceV2, 2000);  //added for the fist shot only?
        task.addRunOnce(BB1_Tasks.smLaunch::restart);
        task.addWaitFor(BB1_Tasks.smLaunch::isDone);

        // 3. Pickup from RedAudCorner.
        task.addRunOnce(smAutoRedAudPickupFromCorner::restart);
        task.addWaitFor(smAutoRedAudPickupFromCorner::isDone);

        // TODO:
        // 4. Check for Tip-One.
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetMedium(p_checkForTipOne)) );
        task.addWaitFor(() -> !parts.autoDrive.isNavigating);

        // 5. Move to RedScoring.
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetMedium(p_atRedScore)) );
        task.addWaitFor(() -> !parts.autoDrive.isNavigating);

        // 6. Shoot to RedScoring.
        task.addWaitFor(BB1_Turret::isSpinnerInToleranceV2, 2000);  //added for the fist shot only?
        task.addRunOnce(BB1_Tasks.smLaunch::restart);
        task.addWaitFor(BB1_Tasks.smLaunch::isDone);

        // 7. Pickup from RedScoring Flower
        task.addRunOnce(smAutoRedAudPickupRedScoreFlower::restart);
        task.addWaitFor(smAutoRedAudPickupRedScoreFlower::isDone);

        // 8. Shoot to RedScoring.
        task.addWaitFor(BB1_Turret::isSpinnerInToleranceV2, 2000);  //added for the fist shot only?
        task.addRunOnce(BB1_Tasks.smLaunch::restart);
        task.addWaitFor(BB1_Tasks.smLaunch::isDone);

        // 9. Move to Red-Park-Zero.
        task.addRunOnce(() -> parts.autoDrive.addNavTargets(toTargetMedium(p_parkRedZero)) );
    }

    static NavigationTarget toTargetTransition (Position pos) {
        return toTargetTransition (pos, autoSpeed, 1000, true);   //giving up on noslow for now 5000
    }
    static NavigationTarget toTargetTransition (Position pos, double speed, long time, boolean noSlow) {
        return new NavigationTarget(pos, toleranceHigh, speed, time, noSlow);  // 0.5
    }

    static NavigationTarget toTargetAccurate (Position pos) {
        return toTargetAccurate(pos, autoSpeed, 5000);
    }
    static NavigationTarget toTargetAccurate (Position pos, double speed, long time) {
        return new NavigationTarget(pos, toleranceHigh, speed, time, false);  // 0.5
    }

    static NavigationTarget toTargetMedium (Position pos) {
        return toTargetMedium(pos, autoSpeed, 5000);
    }
    static NavigationTarget toTargetMedium (Position pos, double speed, long time) {
        return new NavigationTarget(pos, toleranceMedium, speed, time, false);
    }

    static NavigationTarget toTargetLow (Position pos) {
        return toTargetLow(pos, autoSpeed, 5000);
    }
    static NavigationTarget toTargetLow (Position pos, double speed, long time) {
        return new NavigationTarget(pos, toleranceLow, speed, time, false);
    }

    static NavigationTarget toTargetLowHighPID (Position pos) {
        return toTargetLowHighPID(pos, autoSpeed, 5000);
    }
    static NavigationTarget toTargetLowHighPID (Position pos, double speed, long time) {
        return new NavigationTarget(pos, toleranceLow, speed, time, false, HighPID);
    }

    static NavigationTarget toTarget (Position pos, PositionTolerance tolerance, double maxSpeed, long timeLimit, boolean noSlow) {
        return new NavigationTarget(pos, tolerance, maxSpeed, timeLimit, noSlow);
    }
    static NavigationTarget toTarget (Position pos, PositionTolerance tolerance, double maxSpeed, long timeLimit,
                                      boolean noSlow, PIDCoefficients PID) {
        return new NavigationTarget(pos, tolerance, maxSpeed, timeLimit, noSlow, PID);
    }
    static NavigationTarget toTarget (Position pos, PositionTolerance tolerance, double maxSpeed, long timeLimit,
                                      boolean noSlow, PIDCoefficients PIDmove, PIDCoefficients PIDrotate) {
        return new NavigationTarget(pos, tolerance, maxSpeed, timeLimit, noSlow, PIDmove, PIDrotate);
    }

    // These could also be stored in BB1_Misc (and in fact they are!)
    static PositionTolerance toleranceImpossible = new PositionTolerance (0.5, 0.5, 250);
    static PositionTolerance toleranceHigh = new PositionTolerance (1.0, 1.0, 250);
    static PositionTolerance toleranceMedium = new PositionTolerance (2.0, 2.0, 125);
    static PositionTolerance toleranceLow = new PositionTolerance (4.0, 5.0, 0);
    //    static PositionTolerance toleranceLow = new PositionTolerance(2.0,6.0,5.0,50);
    static PositionTolerance toleranceTransition = new PositionTolerance(6.0,90.0,0);

    /* The following (which should probably move somewhere more permanent) are intended to
    convert Pedropath Pose coordinates to ftc Position coordinates and vice versa.  */

    static Pose pos2pose (Position pos) {
        return new Pose(pos.Y + 72, 72 - pos.X, Math.toRadians(pos.R - 90));
    }

    static Position pose2pos (Pose pose) {
        return new Position(72 - pose.y(), pose.x() - 72, Functions.normalizeAngle(Math.toDegrees(pose.heading()) + 90));
    }
}
