package first.robot.opmodes;

import java.util.Set;
import org.wpilib.command3.Command;
import org.wpilib.command3.Coroutine;
import org.wpilib.command3.Mechanism;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.command3.button.RobotModeTriggers;
import org.wpilib.driverstation.XboxController;
import org.wpilib.opmode.PeriodicOpMode;
import org.wpilib.opmode.Teleop;
import first.robot.CommandFactory;
import first.robot.Robot;
import first.robot.Packets;
import first.robot.tweakable.InputTweakable;
import yams.commands3.swerve.SwerveInputStream;

@Teleop(name = "Angular Velocity Control")
public class TeleopX extends PeriodicOpMode implements CommandFactory {
  private final Robot robot;
  private final CommandXboxController driverXbox = new CommandXboxController(0);
  private final SwerveInputStream driveStream;

  public TeleopX(Robot robot) {
    XboxController hid = driverXbox.getController();
    driveStream = robot.swerveMechanism.motorDaemon
      .getInputStream(() -> -hid.getLeftY(), () -> -hid.getLeftX())
      .withControllerRotationAxis(() -> -hid.getRightX())
      .withDeadband(0.05)
      .withAllianceRelativeControl();
    RobotModeTriggers.teleop().whileTrue(commandInvoke());
    driverXbox.menu().and(driverXbox.view()).onTrue(new Command() {
      @Override
      public Set<Mechanism> requirements() {
        return Set.of();
      }

      @Override
      public void run(Coroutine coroutine) {
        robot.swerveMechanism.motorDaemon.handlePacket(new Packets.Swerve.Zero());
      }

      @Override
      public String name() {
        return "Zero Odometry";
      }
    });
    this.robot = robot;
  }

  /**
   * @return String
   */
  @Override
  public String commandName() {
    return "Drive Angular Velocity";
  }

  /**
   * @param coroutine
   */
  @Override
  public void commandRun(Coroutine coroutine) {
    while (true) {
      robot.swerveMechanism.motorDaemon.handlePacket(new Packets.Swerve.Drive(driveStream.get()));
      coroutine.yield();
    }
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
