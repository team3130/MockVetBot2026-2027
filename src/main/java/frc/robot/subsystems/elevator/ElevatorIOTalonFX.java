package frc.robot.subsystems.elevator;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.MotionMagicConfigs;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.ParentDevice;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.GravityTypeValue;
import com.ctre.phoenix6.signals.MotorAlignmentValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Voltage;

public class ElevatorIOTalonFX implements ElevatorIO {
  // Protected so the sim subclass can hand these devices to its sim model.
  protected final TalonFX motorLeft = new TalonFX(ElevatorConstants.elevatorMotorLeftID);

  protected final TalonFX motoRight = new TalonFX(ElevatorConstants.elevatorMotorRightID);

  private final MotionMagicVoltage positionRequest = new MotionMagicVoltage(0.0);
  private final VoltageOut voltageRequest = new VoltageOut(0.0).withEnableFOC(true);

  private final StatusSignal<Angle> position;
  private final StatusSignal<AngularVelocity> velocity;
  private final StatusSignal<Voltage> appliedVolts;
  private final StatusSignal<Current> current;

  public ElevatorIOTalonFX() {
    TalonFXConfiguration config = new TalonFXConfiguration();
    config.MotorOutput.NeutralMode = NeutralModeValue.Brake;
    config.MotorOutput.Inverted = ElevatorConstants.leftMotorDirection;

    config.Slot0 = slot0For(ElevatorConstants.GAINS);
    config.MotionMagic = motionMagicFor(ElevatorConstants.GAINS);

    config.SoftwareLimitSwitch.ForwardSoftLimitEnable = true;
    config.SoftwareLimitSwitch.ForwardSoftLimitThreshold =
        ElevatorConstants.maxHeight * ElevatorConstants.RotsToM;

    motoRight.setControl(new Follower(motorLeft.getDeviceID(), MotorAlignmentValue.Opposed));

    // false skips the refresh Phoenix normally does on lookup. Right after startup the first status
    // frame may not have arrived, and that refresh would log a CAN error. updateInputs refreshes
    // every loop anyway.
    position = motorLeft.getPosition(false);
    velocity = motorLeft.getVelocity(false);
    appliedVolts = motorLeft.getMotorVoltage(false);
    current = motorLeft.getStatorCurrent(false);

    BaseStatusSignal.setUpdateFrequencyForAll(50.0, position, velocity, appliedVolts, current);
    // Turns off every status frame not given an explicit rate above.
    ParentDevice.optimizeBusUtilizationForAll(motorLeft);
  }

  @Override
  public void updateInputs(ElevatorIOInputs inputs) {
    inputs.positionM = position.getValueAsDouble() * ElevatorConstants.RotsToM;
    inputs.velocityMPerSec = velocity.getValueAsDouble() * ElevatorConstants.RotsToM;
    inputs.appliedVolts = appliedVolts.getValueAsDouble();
    inputs.currentAmps = current.getValueAsDouble();
  }

  @Override
  public void setGains(Gains gains) {
    motorLeft.getConfigurator().apply(slot0For(gains));
    motorLeft.getConfigurator().apply(motionMagicFor(gains));
  }

  private static Slot0Configs slot0For(Gains gains) {
    return new Slot0Configs()
        .withGravityType(GravityTypeValue.Elevator_Static)
        .withKG(gains.kG())
        .withKV(ElevatorConstants.kV)
        .withKA(ElevatorConstants.kA)
        .withKP(gains.kP())
        .withKD(gains.kD());
  }

  private static MotionMagicConfigs motionMagicFor(Gains gains) {
    return new MotionMagicConfigs()
        .withMotionMagicCruiseVelocity(gains.cruiseVelocity())
        .withMotionMagicAcceleration(gains.acceleration());
  }

  @Override
  public void setPosition(double positionM) {
    motorLeft.setControl(positionRequest.withPosition(positionM * ElevatorConstants.RotsToM));
  }

  @Override
  public void setVoltage(double volts) {
    motorLeft.setControl(voltageRequest.withOutput(volts));
  }

  @Override
  public void limitHit() {
    motorLeft.setPosition(ElevatorConstants.minHeight * ElevatorConstants.RotsToM);
  }

  @Override
  public boolean isZeroed() {
    if (velocity.getValueAsDouble() < ElevatorConstants.maxRPStoStop
        && current.getValueAsDouble() > ElevatorConstants.currentLimit) {
      return true;
    } else {
      return false;
    }
  }
}
