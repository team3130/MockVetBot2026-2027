package frc.robot.subsystems.elevator;

import edu.wpi.first.wpilibj.RobotState;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.Subsystem;
import frc.robot.util.TunableNumber;
import org.littletonrobotics.junction.AutoLogOutput;
import org.littletonrobotics.junction.Logger;

public class Elevator implements Subsystem {
  private final ElevatorIO io;
  private final ElevatorIOInputsAutoLogged inputs = new ElevatorIOInputsAutoLogged();

  // Editable from the dashboard under /Tuning/Arm/ in tuning mode.
  private final TunableNumber kP = new TunableNumber("Elevator/kP", ElevatorConstants.GAINS.kP());
  private final TunableNumber kD = new TunableNumber("Elevator/kD", ElevatorConstants.GAINS.kD());
  private final TunableNumber kG = new TunableNumber("Elevator/kG", ElevatorConstants.GAINS.kG());
  private final TunableNumber cruiseVelocity =
      new TunableNumber("Elevator/CruiseVelocity", ElevatorConstants.GAINS.cruiseVelocity());
  private final TunableNumber acceleration =
      new TunableNumber("Elevator/Acceleration", ElevatorConstants.GAINS.acceleration());
  // What the motor controller currently has, so gains are only re-sent when one changes.
  private ElevatorIO.Gains appliedGains = ElevatorConstants.GAINS;

  private double goalPos = Double.NaN;

  public Elevator(ElevatorIO io) {
    this.io = io;
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs("Elevator", inputs);

    var gains =
        new ElevatorIO.Gains(
            kP.get(), kD.get(), kG.get(), cruiseVelocity.get(), acceleration.get());
    if (!gains.equals(appliedGains)) {
      io.setGains(gains);
      appliedGains = gains;
    }

    if (RobotState.isDisabled()) {
      goalPos = inputs.positionM;
    }

    if (inputs.currentAmps >= ElevatorConstants.currentLimit
        && inputs.positionM < ElevatorConstants.minHeight + 0.05) {
      inputs.positionM = ElevatorConstants.minHeight;
    }
  }

  public Command goTo(double positionM) {
    return Commands.run(
        () -> {
          goalPos = positionM;
          while (!isAtGoal()) {
            io.setPosition(goalPos);
          }
        });
  }

  public Command setVoltage(double voltage) {
    return Commands.runEnd(
        () -> {
          io.setVoltage(voltage);
        },
        () -> {
          io.setVoltage(0);
        });
  }

  public Command hold() {
    goalPos = inputs.positionM;
    return Commands.run(
        () -> {
          if (Double.isNaN(goalPos)) {
            return;
          }
          if (goalPos < ElevatorConstants.minHeight || goalPos > ElevatorConstants.maxHeight) {
            io.setVoltage(0.0);
          } else {
            io.setPosition(goalPos);
          }
        });
  }

  @AutoLogOutput(key = "Elevator/GoalM")
  public double getGoalPos() {
    return goalPos;
  }

  @AutoLogOutput(key = "Elevator/GetPosition")
  public double getPositionM() {
    return inputs.positionM;
  }

  @AutoLogOutput(key = "Elevator/AtGoal")
  public boolean isAtGoal() {
    return Math.abs(inputs.positionM - goalPos) < ElevatorConstants.ELEVATOR_TOLERANCE;
  }
}
