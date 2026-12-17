package first.robot.opmodes;

import org.wpilib.opmode.PeriodicOpMode;
import org.wpilib.opmode.Utility;
import first.robot.Robot;

@Utility(name = "Demo")
public class UtilityDemo extends PeriodicOpMode {
  private final Robot robot;

  public UtilityDemo(Robot robot) {
    this.robot = robot;
  }

  @Override
  public void disabledPeriodic() {
    /* Called on every robot period while the robot is disabled. */
  }

  @Override
  public void start() {
    /* Called once when the robot is enabled. */
  }

  @Override
  public void periodic() {
    /* Called on every robot period while the robot is enabled. */
  }

  @Override
  public void end() {
    /* Called when the robot is disabled (after previously being enabled). */
  }

  @Override
  public void close() {
    /* Called when the opmode is de-selected / no additional methods will be called. */
  }
}
