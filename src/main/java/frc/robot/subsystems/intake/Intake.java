package frc.robot.subsystems.intake;

import com.ctre.phoenix6.signals.InvertedValue;

import edu.wpi.first.wpilibj2.command.Subsystem;
import frc.robot.Constants.Mode;
import frc.robot.Constants;

public class Intake implements Subsystem {
  private final IntakeIO leftIntake;
  private final IntakeIO rightIntake;
  private final double suckSpeed = 40; // placeholder in rotations per second
  private final double blowSpeed = -10; // placeholder in rotations per second
  public static final InvertedValue leftDirection = InvertedValue.Clockwise_Positive;
  public static final InvertedValue rightDirection = InvertedValue.CounterClockwise_Positive;

  public Intake(Mode mode) {
    switch (mode) {
      case REAL:
        leftIntake = new IntakeIOTalonFX(Constants.CANRIO.leftIntake, leftDirection);
        rightIntake = new IntakeIOTalonFX(Constants.CANRIO.rightIntake, rightDirection);
        break;
      case SIM:
        leftIntake = new IntakeIOSim();
        rightIntake = new IntakeIOSim();
        break;
      case REPLAY:
      default:
        leftIntake = new IntakeIOReplay();
        rightIntake = new IntakeIOReplay();
        break;
    }
  }

  public void suck() {
    leftIntake.setIntakeVelocity(suckSpeed);
    rightIntake.setIntakeVelocity(suckSpeed);
  }

  public void blow() {
    leftIntake.setIntakeVelocity(blowSpeed);
    rightIntake.setIntakeVelocity(blowSpeed);
  }

  public void stop() {
    leftIntake.setIntakeVelocity(0);
    rightIntake.setIntakeVelocity(0);
  }
}
