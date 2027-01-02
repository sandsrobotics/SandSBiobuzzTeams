package org.firstinspires.ftc.teamcode.team14273.RobotParts.BuzzBot1;

import org.firstinspires.ftc.teamcode.team14273.RobotParts.Common.Parts;
import org.firstinspires.ftc.teamcode.team14273.Tools.DataTypes.Position;
import org.firstinspires.ftc.teamcode.team14273.Tools.DataTypes.PositionTolerance;

public class BB1_Misc {

   /* Public OpMode members. */
   public static Parts parts;

   public static final Position targetRedAudience = new Position(12, -12, 0.0); //y 70.5
   public static final Position targetBlueAudience = new Position(12, 12, 0.0);
   public static final Position targetRedFar = new Position(-12, -12, 0.0); //y 70.5
   public static final Position targetBlueFar = new Position(-12, 12, 0.0);

   public static double speedSlow = 0.25;
   public static double speedNormal = 0.5;
   public static double speedFast = 1.0;
   public static float speedFactor = (float)speedNormal;  // this is float on purpose so drivedata overload is correct!

   public static final Position fieldStartPositionRedFar = new Position(-62.5, -16.5, 0);
//   public static final Position fieldStartPositionRedAudience = new Position(63.5, -16, 180);  // todo: update this
   public static final Position fieldStartPositionRedAudience = new Position(62.5, -16.5, 180);
//   public static Position fieldStartPositionRed = fieldStartPositionRedAudience.clone();
//   public static Position fieldStartPosition = fieldStartPositionRed.clone();


   public static boolean modeDemo = false;
   public static boolean useLedLightShow = false;
   public static double demoTeamSpeedFast = 1.0;
   public static double demoTeamSpeedSlow = 0.5;
   public static double demoGuestSpeed = 0.5; //0.3;

   static boolean modeTeleOp = true;
   static boolean allianceRed = true;
   static boolean sideAudience = true;
   public static Position targetCurrent = targetRedAudience;
   public static boolean servosInit = false;
   public static boolean noPosition = true;
   public static boolean controlsFullSpeed = false;
   public static Position currentPosition = new Position();
   public static Position fieldStartPosition = fieldStartPositionRedAudience.clone();

   public static PositionTolerance toleranceImpossible = new PositionTolerance (0.5, 0.5, 250);
   public static PositionTolerance toleranceHigh = new PositionTolerance (1.0, 1.0, 250);
   public static PositionTolerance toleranceMedium = new PositionTolerance (2.0, 2.0, 125);
   public static PositionTolerance toleranceLow = new PositionTolerance(2.0,6.0,5.0,50);
   public static PositionTolerance toleranceTransition = new PositionTolerance(4.0,90.0,0);

   public static void setup(Parts p) {
      parts = p;
   }

   public static void setTeleOp() { modeTeleOp = true; }
   public static void setAuto() { modeTeleOp = false; }
   public static boolean isTeleOp() { return modeTeleOp; }
   public static boolean isAuto() { return !modeTeleOp; }

   public static void setAllianceRed() {
      allianceRed = true;
      targetCurrent = isSideAudience() ? targetRedAudience : targetRedFar;
      fieldStartPosition = isSideAudience() ? fieldStartPositionRedAudience : fieldStartPositionRedFar;
   }
   public static void setAllianceBlue() {
      allianceRed = false;
      targetCurrent = isSideAudience() ? targetBlueAudience : targetBlueFar;
      fieldStartPosition = isSideAudience() ?  redOrBlue(fieldStartPositionRedAudience) :  redOrBlue(fieldStartPositionRedFar);
   }
   public static void setSideAudience() {
      sideAudience = true;
      fieldStartPosition = redOrBlue(fieldStartPositionRedAudience);
      targetCurrent = isAllianceRed() ? targetRedAudience : targetBlueAudience;
   }
   public static void setSideFar() {
      sideAudience = false;
      fieldStartPosition = redOrBlue(fieldStartPositionRedFar);
      targetCurrent = isAllianceRed() ? targetRedFar : targetBlueFar;
   }

   public static void setTargetAudience() {
      targetCurrent = isAllianceRed() ? targetRedAudience : targetBlueAudience;
   }
   public static void setTargetFar() {
      targetCurrent = isAllianceRed() ? targetRedFar : targetBlueFar;
   }
   public static boolean isTargetAudience() {
      return targetCurrent == targetRedAudience || targetCurrent == targetBlueAudience;
   }

   public static boolean isAllianceBlue() { return !allianceRed; }
   public static boolean isAllianceRed() { return allianceRed; }
   public static boolean isSideAudience() { return sideAudience; }
   public static boolean isSideFar() { return !sideAudience; }

   public static Position redOrBlue (double X, double Y, double R) {
      if (BB1_Misc.isAllianceRed()) {
         return new Position(X, Y, R);
      }
      else {
         // Field is rotationally symmetric, so no need for red/blue except apriltags!
         // If doing separate red/blue, then x is same, y and angle are reversed.
         // --However: flowers will then be different!
         // Need t make a choice in how this will be handled.
         // --One COA is rotationally symettric, but manipulate the apriltag positions.
         return new Position(X, -Y, -R);
      }
   }
   public static Position redOrBlue (Position pos) {
      if (BB1_Misc.isAllianceRed()) {
         return pos.clone();
      }
      else {
         return new Position(pos.X, -pos.Y, -pos.R);
      }
   }

   public static void fullSpeed(boolean goFast) {
      controlsFullSpeed = goFast;
      if (controlsFullSpeed) speedFactor = (float)speedFast;
      else speedFactor = (float)speedNormal;
      parts.userDrive.setSpeedMaximum(speedFactor);
   }

   public enum rgbIndicatorColor {
      Off (0.0),
      Red (0.279),
      Orange (0.333),
      Yellow (0.388),
      Sage (0.444),
      Green (0.500),
      Azure (0.555),
      Blue (0.611),
      Indigo (0.666),
      Violet (0.715), //(0.722),
      White (1.0);

      final double color;

      rgbIndicatorColor(double color) {
         this.color = color;
      }
   }
}