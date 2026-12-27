// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems.elevator;

import com.ctre.phoenix6.signals.InvertedValue;

/** Add your docs here. */
public class ElevatorConstants {
  public static final int elevatorMotorLeftID = 18;
  public static final InvertedValue leftMotorDirection = InvertedValue.Clockwise_Positive;

  public static final int elevatorMotorRightID = 19;

  public static final double maxHeight = 0.6223;
  public static final double minHeight = 0;

  public static final double currentLimit = 30;

  public static final double maxRPStoStop = 0.1;

  // Rots/M
  public static final double RotsToM = 7.843;

  public static final double kV = 0.8;
  public static final double kA = 1;
  public static final double kG = 1;
  public static final double kP = 1;
  public static final double kI = 0;
  public static final double kD = 0.0001;

  public static final double CRUISE_VELOCITY_R = 0.5;
  public static final double ACCELERATION_R = 1.5;

  public static final ElevatorIO.Gains GAINS =
      new ElevatorIO.Gains(kP, kD, kG, CRUISE_VELOCITY_R, ACCELERATION_R);

  public static final double ELEVATOR_TOLERANCE = 0.1;
}
