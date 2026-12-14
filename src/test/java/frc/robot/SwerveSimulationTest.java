package frc.robot;

import static org.junit.jupiter.api.Assertions.*;
import edu.wpi.first.hal.HAL;
import edu.wpi.first.wpilibj.simulation.DriverStationSim;
import edu.wpi.first.wpilibj.simulation.SimHooks;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import frc.robot.subsystems.SwerveSubsystem;
import org.junit.jupiter.api.Test;

class SwerveSimulationTest {
  @Test
  void driveMovesAndCancellationStopsRequest() {
    assertTrue(HAL.initialize(500, 0));
    SimHooks.pauseTiming();
    DriverStationSim.setDsAttached(true);
    DriverStationSim.setAutonomous(false);
    DriverStationSim.setEnabled(true);
    DriverStationSim.notifyNewData();
    var swerve = new SwerveSubsystem();
    var scheduler = CommandScheduler.getInstance();
    double startX = swerve.getPose().getX();
    var command = swerve.driveCommand(() -> 0.5, () -> 0.0, () -> 0.0);
    scheduler.schedule(command);
    for (int i = 0; i < 150; i++) {
      DriverStationSim.notifyNewData();
      scheduler.run();
      SimHooks.stepTiming(0.02);
    }
    assertTrue(Double.isFinite(swerve.getPose().getX()));
    assertTrue(swerve.getPose().getX() > startX + 0.1, "Forward input should move simulated robot");
    command.cancel();
    assertFalse(command.isScheduled());
    double stoppedX = swerve.getPose().getX();
    for (int i = 0; i < 100; i++) {
      scheduler.run();
      SimHooks.stepTiming(0.02);
    }
    assertTrue(Math.abs(swerve.getPose().getX() - stoppedX) < 0.3, "Robot should settle after cancellation");
    DriverStationSim.setEnabled(false);
    DriverStationSim.notifyNewData();
    scheduler.unregisterAllSubsystems();
    SimHooks.resumeTiming();
  }
}
