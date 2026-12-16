package frc.robot.subsystems.intake;

import com.ctre.phoenix6.hardware.TalonFX;

public class IntakeIOTalonFX implements IntakeIO {
    private final TalonFX leader;
    private final TalonFX follower;

    public IntakeIOTalonFX(TalonFX leader, TalonFX follower) {
        this.leader = leader;
        this.follower = follower;
    }

    @Override
    public void updateInputs(IntakeIOInputs inputs) {
        leader.updateInputs(inputs);
        follower.updateInputs(inputs);
    }

    @Override
    public void setIntakeVelocity(double rotationsPerSec) {
        leader.setIntakeVelocity(rotationsPerSec);
        follower.setIntakeVelocity(rotationsPerSec);
    }
}
