// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.Constants.OperatorConstants;
import frc.robot.commands.CheckAprilTag;
import frc.robot.commands.Drive;
import frc.robot.subsystems.drivebase.DriveConstants;
import frc.robot.subsystems.drivebase.Drivebase;
import frc.robot.subsystems.elevator.Elevator;
import frc.robot.subsystems.intake.Intake;
import frc.robot.subsystems.limelight.Limelight;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;

import cowlib.Util;

public class RobotContainer {
  private final CommandXboxController controller = new CommandXboxController(
      OperatorConstants.kDriverControllerPort);

  Drivebase drivebase = new Drivebase();
  Limelight limelight = new Limelight();
  Intake intake = new Intake();
  Elevator elevator = new Elevator();

  private SendableChooser<Command> autoChooser;

  public RobotContainer() {
    drivebase.setDefaultCommand(
        new Drive(
            drivebase,
            this::getScaledXY,
            () -> scaleRotationAxis(controller.getRightX())));

    autoChooser = AutoBuilder.buildAutoChooser(); // Default auto will be `Commands.none()`
    SmartDashboard.putData("Auto Mode", autoChooser);

    configureNamedCommands();
    configureBindings();
  }

  private double deadband(double input, double deadband) {
    if (Math.abs(input) < deadband) {
      return 0;
    } else {
      return input;
    }
  }

  private double[] getScaledXY() {
    // Array for storing the x/y inputs from the controller
    double[] xy = new double[2];

    // Assigning inputs to array locations. X and Y are switched because the
    // controller is funky.
    xy[0] = deadband(-controller.getLeftY(), DriveConstants.deadband);
    xy[1] = deadband(-controller.getLeftX(), DriveConstants.deadband);

    Util.square2DVector(xy);

    return xy;
  }

  private double scaleRotationAxis(double input) {
    return this.deadband(this.squared(input), DriveConstants.deadband) *
        drivebase.getMaxAngleVelocity() * -0.6 * 0.75;
  }

  private double squared(double input) {
    return Math.copySign(input * input, input);
  }

  private void configureNamedCommands() {
    Trigger cancelAutoAprilTag = new Trigger(() -> anyJoystickInput());

    NamedCommands.registerCommand("Auto Apriltag",
        Commands.sequence(new CheckAprilTag(limelight, drivebase).until(cancelAutoAprilTag)));

    NamedCommands.registerCommand("Elevator Up", Commands.run(() -> {
      elevator.goUp();
    }));
    NamedCommands.registerCommand("Elevator Down", Commands.run(() -> {
      elevator.goDown();
    }));
    NamedCommands.registerCommand("Elevator Stop", Commands.run(() -> {
      elevator.stop();
    }));

    NamedCommands.registerCommand("Intake", intake.intakeCommand());
    NamedCommands.registerCommand("Outtake", intake.outtakeCommand());
  }

  private void configureBindings() {
    Command aprilTagCommand = NamedCommands.getCommand("Auto Apriltag");

    controller.a().whileTrue(aprilTagCommand);

    controller.rightTrigger().whileTrue(elevator.goUpCommand());
    controller.leftTrigger().whileTrue(elevator.goDownCommand());
    controller.povUp().onTrue(Commands.runOnce(() -> {
      elevator.goUp();
    }));

    controller.leftBumper().whileTrue(intake.intakeCommand());
    controller.rightBumper().whileTrue(intake.outtakeCommand());

    controller.b().onTrue(drivebase.resetGyro());

  }

  private boolean anyJoystickInput() {
    return deadband(controller.getLeftY(), DriveConstants.autoCancelThreshold) != 0
        || deadband(controller.getLeftX(), DriveConstants.autoCancelThreshold) != 0
        || deadband(controller.getRightX(), DriveConstants.autoCancelThreshold) != 0;
  }

  public Command getAutonomousCommand() {
    // This, plus some lines above, creates a drop down menu on the dashboard for
    // selecting our auto.
    return this.autoChooser.getSelected();
  }
}
