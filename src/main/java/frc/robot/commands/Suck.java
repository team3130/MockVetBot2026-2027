package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.intake.Intake;

public class Suck extends Command {
  private final Intake intakeLeft;
  private final Intake intakeRight;

  public Suck(Intake intakeLeft, Intake intakeRight) {
    this.intakeLeft = intakeLeft;
    this.intakeRight = intakeRight;
    addRequirements(intakeLeft, intakeRight);
  }

  @Override
  public void initialize() {
    intakeLeft.suck();
    intakeRight.suck();
  }

  @Override
  public void execute() {
    // No additional execution logic needed for this command
  }

  @Override
  public void end(boolean interrupted) {
    // Stop the intake when the command ends
    intakeLeft.stop();
    intakeRight.stop();
  }

  @Override
  public boolean isFinished() {
    return false; // This command runs until interrupted
  }
}
