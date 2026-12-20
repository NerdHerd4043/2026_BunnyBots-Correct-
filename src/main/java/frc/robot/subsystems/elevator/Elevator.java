package frc.robot.subsystems.elevator;

import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;

import edu.wpi.first.epilogue.Logged;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

@Logged
public class Elevator extends SubsystemBase {
    private SparkMax leftMotor = new SparkMax(ElevatorConstants.leftElevatorMotorID, MotorType.kBrushless);
    private SparkMax rightMotor = new SparkMax(ElevatorConstants.rightElevatorMotorID, MotorType.kBrushless);

    public Elevator() {
        final SparkMaxConfig leftMotorConfig = new SparkMaxConfig();
        final SparkMaxConfig rightMotorConfig = new SparkMaxConfig();

        leftMotorConfig.idleMode(IdleMode.kBrake);
        rightMotorConfig.idleMode(IdleMode.kBrake);

        rightMotorConfig.inverted(true);

        leftMotorConfig.follow(rightMotor, true);

        leftMotorConfig.smartCurrentLimit(ElevatorConstants.currentLimit);
        rightMotorConfig.smartCurrentLimit(ElevatorConstants.currentLimit);

        leftMotor.configure(leftMotorConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        rightMotor.configure(rightMotorConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    }

    public void stop() {
        rightMotor.stopMotor();
    }

    public void goUp() {
        rightMotor.set(ElevatorConstants.speed);

    }

    public void goDown() {
        rightMotor.set(-ElevatorConstants.speed);

    }

    public Command goUpCommand() {
        return this.run(() -> {
            goUp();
        }).finallyDo(() -> {
            stop();
        });

    }

    public Command goDownCommand() {
        return this.run(() -> {
            goDown();
        }).finallyDo(() -> {
            stop();
        });

    }

}
