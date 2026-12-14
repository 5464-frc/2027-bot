package first.robot.mechanisms;

import java.util.function.BooleanSupplier;
import org.wpilib.command3.Mechanism;
import org.wpilib.command3.Scheduler;
import org.wpilib.system.Notifier;
import first.robot.SwerveDaemon;

public class SwerveMechanism implements Mechanism {
  public SwerveDaemon motorDaemon = new SwerveDaemon(this, "swerve/base");
  BooleanSupplier pauseDaemon = () -> true;

  public SwerveMechanism() {
    setDefaultCommand(motorDaemon.commandInvoke());
  }
}
