package frc.robot;

public final class Constants {
  private Constants() {}
  public enum DriverControllerType { XBOX, JOYSTICK }

  // Change to JOYSTICK for a flight stick, then rebuild/restart or deploy.
  public static final DriverControllerType DRIVER_CONTROLLER = DriverControllerType.XBOX;
  public static final int DRIVER_PORT = 0;

  // Common flight-stick mapping. Check the axis/button numbers in Driver Station.
  public static final int JOYSTICK_FORWARD_AXIS = 1;
  public static final int JOYSTICK_STRAFE_AXIS = 0;
  public static final int JOYSTICK_ROTATION_AXIS = 2;
  public static final int JOYSTICK_ZERO_HEADING_BUTTON = 2;
  public static final double DEADBAND = 0.08;
  public static final double MAX_SPEED_METERS_PER_SECOND = 1.0;
  public static final double MAX_ANGULAR_SPEED_RADIANS_PER_SECOND = Math.PI;
}
