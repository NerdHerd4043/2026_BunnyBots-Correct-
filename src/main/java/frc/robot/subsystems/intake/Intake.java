package frc.robot.subsystems.intake;

import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.config.LimitSwitchConfig;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class Intake extends SubsystemBase {
    private SparkMax intakeMotor = new SparkMax(IntakeConstants.intakeMotorID, MotorType.kBrushless);

    public Intake() {
        final SparkMaxConfig intakeConfig = new SparkMaxConfig();

        intakeConfig.inverted(false);

        intakeConfig.idleMode(IdleMode.kBrake);

        intakeConfig.smartCurrentLimit(IntakeConstants.currentLimit);

        intakeConfig.limitSwitch.reverseLimitSwitchType(LimitSwitchConfig.Type.kNormallyOpen);

        intakeMotor.configure(intakeConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    }

    public void runIntake(int direction) {
        intakeMotor.set(IntakeConstants.intakeMotorSpeed * direction);
    }

    public void stopIntake() {
        intakeMotor.stopMotor();
    }

    public Command intakeCommand() {
        return this.run(() -> {
            runIntake(1);
        }).finallyDo(() -> {
            stopIntake();
        });
    }

    public Command outtakeCommand() {
        return this.run(() -> {
            runIntake(-1);
        }).finallyDo(() -> {
            stopIntake();
        });
    }
}
