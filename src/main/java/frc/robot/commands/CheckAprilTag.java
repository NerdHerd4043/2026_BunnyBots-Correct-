package frc.robot.commands;

import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.LimelightHelpers;
import frc.robot.subsystems.drivebase.Drivebase;
import frc.robot.subsystems.elevator.Elevator;
import frc.robot.subsystems.limelight.Limelight;
import frc.robot.subsystems.limelight.LimelightConstants;

public class CheckAprilTag extends Command {
    final Limelight limeLight;

    private Drivebase drivebase;
    private Elevator elevator;

    /*
     * This is the PID loop array
     * 
     * Index 0 is for rotation control
     * Index 1 is for left and right movment (X) control
     * Index 2 is for forward movment (Y) control
     */
    private PIDController[] PIDVector = {
            new PIDController(LimelightConstants.RotkP, LimelightConstants.RotkI, LimelightConstants.RotkD),
            new PIDController(LimelightConstants.XkP, LimelightConstants.XkI, LimelightConstants.XkD),
            new PIDController(LimelightConstants.YkP, LimelightConstants.YkI, LimelightConstants.YkD)
    };

    public CheckAprilTag(Limelight limeLight, Drivebase drivebase, Elevator elevator) {
        this.limeLight = limeLight;

        this.drivebase = drivebase;
        this.elevator = elevator;

        addRequirements(this.limeLight);

        for (int i = 0; i < 3; i++) {
            PIDVector[i].disableContinuousInput();
            PIDVector[i].setSetpoint(0.0);
        }

    }

    @Override
    public void execute() {

        // Also for if I have the time or if needed for proper alinment

        // RawFiducial fisucialsRight[] =
        // LimelightHelpers.getRawFiducials("limelight-right");
        // RawFiducial fisucialsLeft[] =
        // LimelightHelpers.getRawFiducials("limelight-left");

        // double ambiguity = fisucialsRight[0].ambiguity;

        // do we have mr. target
        if (LimelightHelpers.getTV("limelight-right")) {
            Pose3d pos = LimelightHelpers.getTargetPose3d_RobotSpace("limelight-right");

            drivebase.robotOrientedDrive(getXSpeed(pos), 0, 0);

            System.out.println(getXSpeed(pos));

        } else if (LimelightHelpers.getTV("limelight-left")) {
            Pose3d pos = LimelightHelpers.getTargetPose3d_RobotSpace("limelight-left");

            drivebase.robotOrientedDrive(getXSpeed(pos), 0, 0);

            System.out.println(getXSpeed(pos));

        } else {
            stopRobot();

        }
    }

    @Override
    public boolean isFinished() {
        return !LimelightHelpers.getTV("limelight-right") && !LimelightHelpers.getTV("limelight-left");
    }

    @Override
    public void end(boolean interrupted) {
        stopRobot();
    }

    private void stopRobot() {
        drivebase.robotOrientedDrive(0.0, 0.0, 0.0);
    }

    private double getTurningSpeed(Pose3d pos) {
        double limeLightTX = pos.getRotation().getY();

        SmartDashboard.putNumber("Rotation of Robot to Apriltag", limeLightTX);

        // angles are good yes :D
        if (limeLightTX >= 0 + LimelightConstants.turningDeadband) {
            // Rotate robot right
            return -LimelightConstants.turningSpeed;

            // For if I have time to get PID stuff working

            // return PIDArray[0].calculate(limeLightTX);

        } else if (limeLightTX <= 0 - LimelightConstants.turningDeadband) {
            // Rotate robot left
            return LimelightConstants.turningSpeed;

            // For if I have time to get PID stuff working

            // return PIDArray[0].calculate(limeLightTX);

        }
        // Stop turning
        return 0.0;
    }

    private double getYSpeed(Pose3d pos) {
        double disRobotToAprilTagY = pos.getX();

        SmartDashboard.putNumber("Distence From Robot to April Tag Y", disRobotToAprilTagY);

        if (disRobotToAprilTagY > 0 + LimelightConstants.yMovingDeadband) {
            // Move the robot left
            return -LimelightConstants.movingSpeed;

            // For if I have time to get PID stuff working

            // return PIDArray[1].calculate(disRobotToAprilTagX);

        } else if (disRobotToAprilTagY < 0 - LimelightConstants.yMovingDeadband) {
            // Move the robot right
            return LimelightConstants.movingSpeed;

            // For if I have time to get PID stuff working

            // return PIDArray[1].calculate(disRobotToAprilTagX);

        }

        return 0.0;

    }

    private double getXSpeed(Pose3d pos) {
        double disRobotToAprilTag = -pos.getY();

        System.out.println(disRobotToAprilTag);

        if (disRobotToAprilTag <= LimelightConstants.raiseElevatorDis) {

        }

        if (disRobotToAprilTag > 0 + LimelightConstants.xMovingDeadband) {
            // Move the robot forword
            return LimelightConstants.movingSpeed;

            // For if I have time to get PID stuff working

            // return PIDArray[2].calculate(disRobotToAprilTagY);

        }

        return 0.0;

    }
}
