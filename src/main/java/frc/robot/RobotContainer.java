package frc.robot;

import edu.wpi.first.wpilibj2.command.button.CommandJoystick;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.subsystems.SwerveSubsystem;

public class RobotContainer {
  private final SwerveSubsystem swerve = new SwerveSubsystem();

  public RobotContainer() {
    configureBindings();
  }

  private void configureBindings() {
    switch (Constants.DRIVER_CONTROLLER) {
      case XBOX -> configureXboxBindings();
      case JOYSTICK -> configureJoystickBindings();
    }
  }

  private void configureXboxBindings() {
    var driver = new CommandXboxController(Constants.DRIVER_PORT);
    swerve.setDefaultCommand(swerve.driveCommand(
        () -> -driver.getLeftY(), () -> -driver.getLeftX(), () -> -driver.getRightX()));
    driver.start().onTrue(swerve.zeroHeadingCommand());
  }

  private void configureJoystickBindings() {
    var driver = new CommandJoystick(Constants.DRIVER_PORT);
    swerve.setDefaultCommand(swerve.driveCommand(
        () -> -driver.getHID().getRawAxis(Constants.JOYSTICK_FORWARD_AXIS),
        () -> -driver.getHID().getRawAxis(Constants.JOYSTICK_STRAFE_AXIS),
        () -> -driver.getHID().getRawAxis(Constants.JOYSTICK_ROTATION_AXIS)));
    driver.button(Constants.JOYSTICK_ZERO_HEADING_BUTTON).onTrue(swerve.zeroHeadingCommand());
  }

  public void stop() {
    swerve.stop();
  }
}
