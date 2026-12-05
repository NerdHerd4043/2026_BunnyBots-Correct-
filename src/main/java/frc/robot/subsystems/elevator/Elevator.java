package frc.robot.subsystems.elevator;

import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLimitSwitch;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.LimitSwitchConfig;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.epilogue.Logged;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

@Logged
public class Elevator extends SubsystemBase {
    private SparkMax leftMotor = new SparkMax(ElevatorConstants.leftElevatorMotorID, MotorType.kBrushless);
    private SparkMax rightMotor = new SparkMax(ElevatorConstants.rightElevatorMotorID, MotorType.kBrushless);

    // private SparkLimitSwitch bottomLimitSwitch;
    // private SparkLimitSwitch topLimitSwitch;

    public Elevator(SparkLimitSwitch topLimitSwitch) {
        final SparkMaxConfig leftMotorConfig = new SparkMaxConfig();
        final SparkMaxConfig rightMotorConfig = new SparkMaxConfig();

        rightMotorConfig.inverted(false);

        leftMotorConfig.follow(rightMotor, true);

        leftMotorConfig.smartCurrentLimit(ElevatorConstants.currentLimit);
        rightMotorConfig.smartCurrentLimit(ElevatorConstants.currentLimit);

        // rightMotorConfig.limitSwitch.reverseLimitSwitchType(LimitSwitchConfig.Type.kNormallyOpen);

        leftMotor.configure(leftMotorConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
        rightMotor.configure(rightMotorConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

        // this.bottomLimitSwitch = rightMotor.getReverseLimitSwitch();
        // this.topLimitSwitch = topLimitSwitch;

    }

    private void stop() {
        rightMotor.stopMotor();
    }

    private void goUp() {
        // if (!topLimitSwitch.isPressed()) {
        rightMotor.set(ElevatorConstants.speed);
        // } else {
        stop();
        // }
    }

    private void goDown() {
        // if (!bottomLimitSwitch.isPressed()) {
        rightMotor.set(-ElevatorConstants.speed);
        // } else {
        stop();
        // }
    }

    public Command goUpCommand() {
        return this.runOnce(() -> {
            goUp();
        }).finallyDo(() -> {
            stop();
        });

    }

    public Command goDownCommand() {
        return this.runOnce(() -> {
            goDown();
        }).finallyDo(() -> {
            stop();
        });

    }

    public void goValueCommand(Double metters) {
        Command upDownCommand = Commands.either(runOnce(() -> goUp()), runOnce(() -> goDown()), () -> metters > 0);

        Commands.sequence(upDownCommand, Commands.waitSeconds(0), runOnce(() -> stop()));

    }

}
