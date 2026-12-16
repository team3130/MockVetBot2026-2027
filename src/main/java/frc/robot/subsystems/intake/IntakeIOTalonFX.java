package frc.robot.subsystems.intake;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.InvertedValue;

import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Voltage;

public class IntakeIOTalonFX implements IntakeIO {
    private final TalonFX motor;
    private final StatusSignal <AngularVelocity> intakeVelocity;
    private final StatusSignal <Voltage> intakeVoltage;
    private final StatusSignal <Current> intakeCurrent;
    private final VelocityVoltage velocityVoltageRequest = new VelocityVoltage(0);

    public IntakeIOTalonFX(TalonFX motor, InvertedValue inverted) {
        this.motor = motor;
        intakeVelocity = motor.getVelocity();
        intakeVoltage = motor.getSupplyVoltage();
        intakeCurrent = motor.getStatorCurrent();
        var config = new TalonFXConfiguration();
        config.Slot0.kV = 0.12;
        config.MotorOutput.Inverted = inverted;
    }

    @Override
    public void updateInputs(IntakeIOInputs inputs) {
        var status = BaseStatusSignal.refreshAll(intakeVelocity, intakeVoltage, intakeCurrent);
        if (status.isOK()) {
            inputs.intakeVelocityRadPerSec = intakeVelocity.getValueAsDouble();
            inputs.intakeVoltageVolts = intakeVoltage.getValueAsDouble();
            inputs.intakeCurrentAmps = intakeCurrent.getValueAsDouble();
        } else {
            System.out.println("Failed to update intake inputs: " + status);
        }
    }

    @Override
    public void setIntakeVelocity(double rotationsPerSec) {
        this.motor.setControl(velocityVoltageRequest.withVelocity(rotationsPerSec));
    }


}
