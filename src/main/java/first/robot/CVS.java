package first.robot;

import static org.wpilib.units.Units.Microseconds;
import static org.wpilib.units.Units.Seconds;
import java.util.ArrayList;
import java.util.List;
import org.wpilib.command3.Command;
import org.wpilib.command3.Coroutine;
import org.wpilib.hardware.hal.HALUtil;
import org.wpilib.telemetry.Telemetry;
import yall.VisionCamera;
import yall.VisionSystem;

/**
 * Complete Vision System (CVS)
 *
 * VisionSystem extended to contain Commandv3+SwerveDaemon integration
 */
public class CVS extends VisionSystem implements CommandFactory {
  private Robot parent;

  public CVS(VisionCamera... cameras) {
    super(cameras);
  }

  public CVS withParent(Robot parent) {
    this.parent = parent;
    return this;
  }

  @Override
  public void commandRun(Coroutine coroutine) {
    if (parent == null) {
      Telemetry.log("CVS/latest-orphan", Seconds.convertFrom(HALUtil.getMonotonicTime(), Microseconds));
      return;
    }
    setRobotOrientation(parent.swerveMechanism.motorDaemon.position().getRotation());
    update();
    forEachEstimatedPose(estimate -> parent.swerveMechanism.motorDaemon.addVisionMeasurements(estimate.pose2d(), estimate.timestampSeconds()));
    if (Robot.isSimulation()) {
      updateSimulation(parent.swerveMechanism.motorDaemon.position());
    }
  }

  @Override
  public String commandName() {
    return "Complete Vision System -- Periodic";
  }
}
