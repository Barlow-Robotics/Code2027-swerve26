package frc.robot.subsystems;

import java.io.File;
import java.util.function.DoubleSupplier;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.controller.PIDController;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.wpilibj.Filesystem;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;
import swervelib.parser.SwerveParser;
import yams.mechanisms.config.SwerveDriveConfig;
import yams.mechanisms.swerve.SwerveDrive;
import yams.motorcontrollers.SmartMotorControllerConfig.TelemetryVerbosity;
import yams.telemetry.SwerveDriveTelemetryConfig;

public class SwerveSubsystem extends SubsystemBase {
  private final SwerveDrive drive;

  public SwerveSubsystem() {
    var config = new SwerveDriveConfig()
        .withStartingPose(new Pose2d(3, 3, Rotation2d.kZero))
        .withSubsystem(this)
        .withTranslationController(new PIDController(4, 0, 0))
        .withRotationController(new PIDController(3, 0, 0))
        .withTelemetry("swerve", new SwerveDriveTelemetryConfig(TelemetryVerbosity.HIGH));
    SwerveParser.parse(new File(Filesystem.getDeployDirectory(), "swerve/base"));
    drive = SwerveParser.createSwerveDrive(config);
    SmartDashboard.putData("Field", drive.getField2d());
  }

  public Command driveCommand(DoubleSupplier forward, DoubleSupplier left, DoubleSupplier rotation) {
    return runEnd(() -> {
      if (!DriverStation.isTeleopEnabled()) {
        stop();
        return;
      }
      var speeds = ChassisSpeeds.fromFieldRelativeSpeeds(
          MathUtil.applyDeadband(forward.getAsDouble(), Constants.DEADBAND) * Constants.MAX_SPEED_METERS_PER_SECOND,
          MathUtil.applyDeadband(left.getAsDouble(), Constants.DEADBAND) * Constants.MAX_SPEED_METERS_PER_SECOND,
          MathUtil.applyDeadband(rotation.getAsDouble(), Constants.DEADBAND) * Constants.MAX_ANGULAR_SPEED_RADIANS_PER_SECOND,
          drive.getPose().getRotation());
      drive.setRobotRelativeChassisSpeeds(speeds);
    }, this::stop).withName("Drive");
  }

  public Command zeroHeadingCommand() {
    return runOnce(drive::zeroGyro).withName("Zero heading");
  }

  public void stop() {
    drive.setRobotRelativeChassisSpeeds(new ChassisSpeeds());
  }

  public Pose2d getPose() {
    return drive.getPose();
  }

  @Override
  public void periodic() {
    drive.updateTelemetry();
  }

  @Override
  public void simulationPeriodic() {
    drive.simIterate();
  }
}
