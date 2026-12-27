package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.intake.Intake;

public class Blow extends Command {
  private final Intake intake;

  public Blow(Intake intake) {
    this.intake = intake;
    addRequirements(intake);
  }

  @Override
  public void initialize() {
    intake.blow();
  }

  @Override
  public void execute() {
    // No additional execution logic needed for this command
  }

  @Override
  public void end(boolean interrupted) {
    // Stop the intake when the command ends
    intake.stop();
  }

  @Override
  public boolean isFinished() {
    return false; // This command runs until interrupted
  }
}
