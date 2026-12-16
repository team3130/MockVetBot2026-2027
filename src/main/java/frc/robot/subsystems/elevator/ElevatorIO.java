// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.elevator;

import org.littletonrobotics.junction.AutoLog;

/** Add your docs here. */
public interface ElevatorIO {
  @AutoLog
  class ElevatorIOInputs {
    public boolean motorConnected = false;
    public boolean encoderConnected = false;

    public double positionM = 0.0;

    public double velocityMPerSec = 0.0;
    public double appliedVolts = 0.0;
    public double currentAmps = 0.0;
  }

  record Gains(double kP, double kD, double kG, double cruiseVelocity, double acceleration) {}

  default void updateInputs(ElevatorIOInputs inputs) {}

  default void setGains(Gains gains) {}

  default void setPosition(double angleRad) {}

  default void setVoltage(double volts) {}

  default void limitHit() {}

  default boolean isZeroed() {
    return false;
  }
}
