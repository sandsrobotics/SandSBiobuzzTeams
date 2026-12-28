package org.firstinspires.ftc.teamcode.team14273.RobotParts.BuzzBot1;

import org.firstinspires.ftc.teamcode.team14273.RobotParts.Common.Parts;
import org.firstinspires.ftc.teamcode.team14273.RobotParts.Common.Position.Pinpoint;
import org.firstinspires.ftc.teamcode.team14273.Tools.i2c.GoBildaPinpointDriver;

public class PinpointBB1 extends Pinpoint {

    public PinpointBB1(Parts parts) {
        super(parts);
    }

    @Override
    public void pinpointSettings() {
        deviceName = "odo";
        xDirection = GoBildaPinpointDriver.EncoderDirection.FORWARD;
        yDirection = GoBildaPinpointDriver.EncoderDirection.FORWARD;
        resolution = 19.89436789f;
        //offsets are taken care of with parts.pinpointRobotOffset
    }
}
