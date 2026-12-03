package frc.robot;

import static edu.wpi.first.units.Units.MetersPerSecond;
import static edu.wpi.first.units.Units.RadiansPerSecond;
import static edu.wpi.first.units.Units.RotationsPerSecond;

import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;
import com.ctre.phoenix6.swerve.SwerveRequest;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.filter.SlewRateLimiter;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.button.CommandJoystick;
import edu.wpi.first.wpilibj2.command.button.RobotModeTriggers;
import frc.robot.generated.TunerConstants;
import frc.robot.settings.ControllerSettings;
import frc.robot.settings.DriveSettings;
import frc.robot.subsystems.CommandSwerveDrivetrain;

/**
 * Wires the flight joystick to the swerve drive.
 *
 *   Push stick       -> drive forward/back/sideways
 *   Twist handle     -> turn
 *   Slider on base   -> top speed (if turned on in ControllerSettings)
 *   Trigger (hold)   -> robot-relative driving
 *   Thumb (hold)     -> lock wheels in an X
 *   Button 7         -> reset "forward" (robot facing away from you)
 *
 * Students: change values in the settings folder, not here.
 */
public class RobotContainer {
  // Fastest the hardware can go, from the CTRE generator.
  private final double maxSpeedMps = TunerConstants.kSpeedAt12Volts.in(MetersPerSecond);
  private final double maxTurnRadPerSec =
      RotationsPerSecond.of(DriveSettings.MAX_TURN_RATE_TURNS_PER_SEC).in(RadiansPerSecond);

  private final CommandJoystick joystick = new CommandJoystick(ControllerSettings.JOYSTICK_PORT);
  public final CommandSwerveDrivetrain drivetrain = TunerConstants.createDrivetrain();

  // Smooths out sudden stick moves so the robot doesn't jerk or tip.
  private final SlewRateLimiter forwardLimiter = new SlewRateLimiter(DriveSettings.ACCELERATION_LIMIT);
  private final SlewRateLimiter sidewaysLimiter = new SlewRateLimiter(DriveSettings.ACCELERATION_LIMIT);
  private final SlewRateLimiter turnLimiter = new SlewRateLimiter(DriveSettings.ACCELERATION_LIMIT);

  // Driving "requests" from CTRE's swerve library.
  private final SwerveRequest.FieldCentric fieldRelative = new SwerveRequest.FieldCentric()
      .withDriveRequestType(DriveRequestType.OpenLoopVoltage);
  private final SwerveRequest.RobotCentric robotRelative = new SwerveRequest.RobotCentric()
      .withDriveRequestType(DriveRequestType.OpenLoopVoltage);
  private final SwerveRequest.SwerveDriveBrake lockWheels = new SwerveRequest.SwerveDriveBrake();
  private final SwerveRequest.Idle idle = new SwerveRequest.Idle();

  private final Telemetry logger = new Telemetry(maxSpeedMps);

  public RobotContainer() {
    configureBindings();
  }

  private void configureBindings() {
    // Normal driving: field-relative.
    drivetrain.setDefaultCommand(drivetrain.applyRequest(() -> fieldRelative
        .withVelocityX(forwardSpeed())
        .withVelocityY(sidewaysSpeed())
        .withRotationalRate(turnSpeed())));

    // Hold the trigger: robot-relative.
    joystick.button(ControllerSettings.ROBOT_RELATIVE_BUTTON).whileTrue(
        drivetrain.applyRequest(() -> robotRelative
            .withVelocityX(forwardSpeed())
            .withVelocityY(sidewaysSpeed())
            .withRotationalRate(turnSpeed())));

    // Hold the thumb button: lock wheels.
    joystick.button(ControllerSettings.LOCK_WHEELS_BUTTON).whileTrue(
        drivetrain.applyRequest(() -> lockWheels));

    // Press to make the direction the robot faces "forward".
    joystick.button(ControllerSettings.RESET_FORWARD_BUTTON).onTrue(
        drivetrain.runOnce(drivetrain::seedFieldCentric));

    // Let motors coast to a stop while disabled.
    RobotModeTriggers.disabled().whileTrue(
        drivetrain.applyRequest(() -> idle).ignoringDisable(true));

    drivetrain.registerTelemetry(logger::telemeterize);
  }

  // ---------------- Turning joystick readings into speeds ----------------
  // WPILib: +X is forward, +Y is left, +turn is counterclockwise.
  // Joystick: pushing forward and right read negative, so we flip them.

  private double forwardSpeed() {
    double input = shape(-joystick.getY(), ControllerSettings.STICK_DEADBAND);
    if (ControllerSettings.INVERT_FORWARD) input = -input;
    return forwardLimiter.calculate(input) * maxSpeedMps * speedScale();
  }

  private double sidewaysSpeed() {
    double input = shape(-joystick.getX(), ControllerSettings.STICK_DEADBAND);
    if (ControllerSettings.INVERT_SIDEWAYS) input = -input;
    return sidewaysLimiter.calculate(input) * maxSpeedMps * speedScale();
  }

  private double turnSpeed() {
    double input = shape(-joystick.getTwist(), ControllerSettings.TWIST_DEADBAND);
    if (ControllerSettings.INVERT_TURN) input = -input;
    return turnLimiter.calculate(input) * maxTurnRadPerSec * DriveSettings.TURN_LIMIT;
  }

  /** Top-speed fraction, from the slider or from DriveSettings. */
  private double speedScale() {
    if (!ControllerSettings.USE_THROTTLE_SLIDER) {
      return DriveSettings.SPEED_LIMIT;
    }
    // Slider reads -1 when pushed forward and +1 when pulled back.
    double slider = (1.0 - joystick.getThrottle()) / 2.0; // 0 (back) to 1 (forward)
    double min = ControllerSettings.SLIDER_MIN_SPEED;
    return (min + (1.0 - min) * slider) * DriveSettings.SPEED_LIMIT;
  }

  /** Ignore small movements, then square the input for finer low-speed control. */
  private static double shape(double input, double deadband) {
    double value = MathUtil.applyDeadband(input, deadband);
    return Math.copySign(value * value, value);
  }

  public Command getAutonomousCommand() {
    // Keep the generator's auto here if you want it; this does nothing.
    return Commands.none();
  }
}
