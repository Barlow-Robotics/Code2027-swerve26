# Code2027-swerve26

A small **WPILib 2026 / roboRIO** Java swerve project for preseason chassis work.
The name refers to our 2027 preseason; the toolchain is deliberately 2026.

## Project guide

Open [docs/index.html](docs/index.html) in your browser for the code flow, controller
mappings, field-relative driving, calibration concepts, and simulation setup.

For real hardware, follow [the module encoder calibration procedure](docs/calibration.html):
check direction, restart, align forward, negate the measured angle, then verify
the corrected CANcoder readings. Includes a printable four-module worksheet.

## Open and run

1. Open this top-level folder in **2026 WPILib VS Code**.
2. Run **WPILib: Build Robot Code** from the command palette.
3. Run **WPILib: Simulate Robot Code** and choose the simulation GUI.
4. Assign your selected controller to port 0 (Xbox is the default; see below).
5. Enable Teleoperated. Use the controls listed below.
6. Connect Elastic to `localhost`. Add `/SmartDashboard/Field` as a Field widget;
   YAMS also publishes drivetrain telemetry under its `swerve` name.

Driving uses field coordinates: forward is field +X, left is field +Y.
There is no alliance flipping. Forward and sideways input each scale to 1 m/s; turning scales to pi rad/s.
Diagonal input can request about 1.41 m/s total.
The default drive command runs only in enabled teleop and sends zero speeds when
interrupted. There is no autonomous routine, PathPlanner, or vision integration yet.

Command line (with WPILib 2026's Java 17 selected):

```powershell
.\gradlew.bat build
.\gradlew.bat simulateJava
```

## Choose Xbox or joystick

In `Constants.java`, set `DRIVER_CONTROLLER` to `DriverControllerType.XBOX` or
`DriverControllerType.JOYSTICK`, then rebuild and restart simulation (or deploy).
Both use port 0, the same speed limits, and the same field-relative drive command.
An F310 in XInput mode uses the Xbox setting.

| Action | Xbox | Flight joystick |
| --- | --- | --- |
| Forward/back | Left-stick Y | Y axis (1) |
| Left/right | Left-stick X | X axis (0) |
| Rotate | Right-stick X | Twist axis (2) |
| Zero heading | Start | Button 2 |

Joystick models differ. Check axis numbers in the Driver Station / Sim GUI and
adjust the `JOYSTICK_*` constants if needed. The default assumes forward, left,
and counterclockwise input produce negative raw values, which the bindings negate.
Only the selected controller's bindings are created. Switching is a code setting,
not a live dashboard change.

## Read the code in this order

- `Robot.java`: runs the command scheduler; stops the drivetrain when disabled.
- `RobotContainer.java`: constructs the subsystem/controller and binds controls.
- `subsystems/SwerveSubsystem.java`: owns the drivetrain, drive command and stop behavior.
- `Constants.java`: controller port, deadband and initial driving speed limits.
- `src/main/deploy/swerve/base/`: YAGSL hardware description and motor gains.

YAGSL reads the JSON and constructs a YAMS `SwerveDrive`. Our command converts
joystick values to chassis velocities. YAMS handles module control and odometry.
`periodic()` updates telemetry; `simulationPeriodic()` advances physics.

## Hardware configuration is provisional

This project is ready for software/simulation work, **not a verified chassis configuration**.
Confirm the following before deploying/enabling on the actual robot:

| Item | Starting value | Status |
| --- | --- | --- |
| Team | 4572 | Copied from existing preseason project |
| Drive motor | Kraken X60 | Expected, verify |
| Steering motor | Kraken X60 | Assumed from mentor report; previous example said X44 |
| Encoder | CANcoder | Expected, verify |
| Gyro | Pigeon2, CAN ID 13 | Placeholder for desktop simulation; actual gyro unknown |
| Drive ratio | 6.75:1 | Copied from existing example, not verified |
| Steering ratio | 12.8:1 | Copied from existing example, not verified |
| Wheel diameter | 4 inches | Copied from existing example, not verified |
| Module locations | See each module JSON, inches | Copied, measure actual chassis |
| CAN IDs / inversion | See each module JSON | Copied, verify in Phoenix Tuner |
| Absolute offsets | 0 degrees | Must measure/calibrate |
| Motor gains | Upstream sample values | Must tune for this chassis |

No WCP module model is inferred from these values. The old example's conflicting
PathPlanner gearing was not copied. All hardware settings live in the YAGSL JSON;
update the gyro type/ID there rather than adding a cast to a specific gyro in Java.

## Pinned baseline

- WPILib / GradleRIO 2026.2.1; Java 17; Gradle 8.11
- YAGSL 2026.10.03; YAMS 2026.9.16
- Build scaffolding, vendor manifests and sample gains from the upstream YAGSL
  `2026.10.03` tag: https://github.com/Yet-Another-Software-Suite/YAGSL/tree/2026.10.03
- The vendordep JSON files pin the versions; do not install the current 2027
  `yagsl_commands2.json` in this project.

Some vendor libraries are required by YAGSL even though this chassis uses CTRE.
They are dependencies, not additional robot features.

This is a separate local Git repository. No remote has been configured or published.

## Verification

The initial bootstrap passes `gradlew build` including a native desktop simulation
test that commands forward motion and verifies settling after command cancellation.
The hardware configuration has not been tested on a physical chassis.

