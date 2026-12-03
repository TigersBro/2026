package frc.robot.settings;

/**
 * DRIVE SETTINGS — safe to edit!
 * Change a number, save, deploy. Test on blocks first.
 */
public final class DriveSettings {

  // How fast the robot can go, as a fraction of full speed.
  // With the throttle slider on, this is the speed at slider-all-the-way-forward.
  // 0.5 = half speed (good for practice), 1.0 = full speed.
  // Safe range: 0.2 to 1.0
  public static final double SPEED_LIMIT = 0.5;

  // Fastest the robot can spin in place, in full turns per second.
  // Safe range: 0.25 to 1.5
  public static final double MAX_TURN_RATE_TURNS_PER_SEC = 0.75;

  // Fraction of that turn rate the driver can use.
  // Safe range: 0.2 to 1.0
  public static final double TURN_LIMIT = 0.5;

  // How quickly the robot speeds up. Lower = smoother, less tipping.
  // Units: "full stick per second". 3 = full speed in 1/3 second.
  // Safe range: 1 to 10
  public static final double ACCELERATION_LIMIT = 3;

  // Above this current (amps), the wheels start slipping on carpet.
  // Used in TunerConstants.java. Safe range: 40 to 120
  public static final double SLIP_CURRENT_AMPS = 80;

  // Most current each drive motor may pull from the battery (amps).
  // Lower this if the robot browns out. Safe range: 30 to 60
  public static final double DRIVE_SUPPLY_LIMIT_AMPS = 40;

  private DriveSettings() {}
}
