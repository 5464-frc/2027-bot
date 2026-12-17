package first.robot.mechanisms;

import java.util.function.BooleanSupplier;
import org.wpilib.command3.Mechanism;
import first.robot.Motors;

public class SwerveMechanism implements Mechanism {
  public Motors.Swerve motorDaemon = new Motors.Swerve(this, "swerve/base");
  BooleanSupplier pauseDaemon = () -> true;

  public SwerveMechanism() {
    setDefaultCommand(motorDaemon.commandInvoke());
  }
}
