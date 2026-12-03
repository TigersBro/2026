package frc.robot.settings;

/**
 * CONTROLLER SETTINGS — safe to edit!
 * Written for a flight joystick with a twist handle and a throttle slider
 * (like the Logitech Extreme 3D Pro). Change a number, save, deploy.
 *
 * To find a button's number: plug in the joystick, open the FRC Driver
 * Station, go to the USB tab, and press the button. It lights up there.
 */
public final class ControllerSettings {

  // USB port shown in the Driver Station's USB tab (usually 0).
  public static final int JOYSTICK_PORT = 0;

  // Stick movement smaller than this is ignored (stops the robot creeping).
  // Raise it if the robot drifts when nobody is touching the stick.
  // Safe range: 0.05 to 0.20
  public static final double STICK_DEADBAND = 0.10;

  // Same idea for twisting the handle. Twist is usually sloppier, so it's bigger.
  // Safe range: 0.10 to 0.30
  public static final double TWIST_DEADBAND = 0.15;

  // true = the slider on the base sets top speed (slider forward = fastest).
  // false = slider is ignored and DriveSettings.SPEED_LIMIT is always used.
  public static final boolean USE_THROTTLE_SLIDER = true;

  // Even with the slider all the way back, allow at least this much speed.
  // Safe range: 0.1 to 0.5
  public static final double SLIDER_MIN_SPEED = 0.25;

  // ---------------- Buttons ----------------
  // Press with the robot facing AWAY from you to reset which way is "forward".
  public static final int RESET_FORWARD_BUTTON = 7;

  // Hold to point wheels in an X so other robots can't push you.
  public static final int LOCK_WHEELS_BUTTON = 2; // thumb button

  // Hold to drive robot-relative (forward = the way the robot faces).
  public static final int ROBOT_RELATIVE_BUTTON = 1; // trigger

  // ---------------- Direction flips ----------------
  // Flip one of these if the robot goes the wrong way for that motion.
  public static final boolean INVERT_FORWARD = false;
  public static final boolean INVERT_SIDEWAYS = false;
  public static final boolean INVERT_TURN = false;

  private ControllerSettings() {}
}
