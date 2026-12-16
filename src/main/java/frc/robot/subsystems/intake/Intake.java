package frc.robot.subsystems.intake;

import edu.wpi.first.wpilibj2.command.Subsystem;

public class Intake implements Subsystem {
    private final IntakeIO io;
   private final double suckSpeed = 40; //placeholder in rotations per second
   private final double spitSpeed = -10; //placeholder in rotations per second

    Intake(IntakeIO io){
        this.io = io;
    }

    public void suck() {
        io.setIntakeVelocity(suckSpeed);
    }

    public void spit() {
        io.setIntakeVelocity(spitSpeed);
    }
}
