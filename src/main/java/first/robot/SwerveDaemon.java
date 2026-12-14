package first.robot;

import java.io.File;
import java.util.LinkedList;
import java.util.Set;
import java.util.function.DoubleSupplier;
import org.wpilib.command3.Coroutine;
import org.wpilib.command3.Mechanism;
import org.wpilib.math.controller.PIDController;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.system.Filesystem;
import first.robot.constants.SimulationConstants;
import first.robot.Packets;
import swervelib.commands3.SwerveParser;
import yams.commands3.config.SmartMotorControllerConfig;
import yams.commands3.config.SwerveDriveConfig;
import yams.commands3.swerve.SwerveDrive;
import yams.commands3.swerve.SwerveInputStream;
import yams.core.telemetry.enums.TelemetryVerbosity;

public class SwerveDaemon extends MotorDaemon<SwerveDrive> implements CommandFactory {
  private SwerveDriveConfig swerveConfig;
  private SwerveDrive yagslDrive;
  private Mechanism mechanism;
  private SmartMotorControllerConfig motorConfig;
  ServeMotor serveRequests;

  public SwerveDaemon(Mechanism m, String configPath) {
    mechanism = m;
    swerveConfig = new SwerveDriveConfig()
      .withStartingPose(new Pose2d(3, 3, Rotation2d.ZERO))
      .withMechanism(m)
      .withTranslationController(new PIDController(4, 4, 0))
      .withRotationController(new PIDController(3, 0, 9))
      .withTelemetry("swerve", TelemetryVerbosity.HIGH);
    motorConfig = new SmartMotorControllerConfig(mechanism).withSimulationPeriod(SimulationConstants.SIMULATION_PERIOD);
    serveRequests = new ServeMotor();
    yagslDrive = SwerveParser.createSwerveDrive(new File(Filesystem.getDeployDirectory(), configPath), swerveConfig, motorConfig);
  }

  /**
   * @param p
   */
  public void handlePacket(Packet<SwerveDrive> p) {
    if (p != null) {
      p.execute(yagslDrive);
    }
  }

  /**
   * @return String
   */
  @Override
  public String commandName() {
    return "Swerve Motor Daemon Response / Updates";
  }

  /**
   * @return Set<Mechanism>
   */
  @Override
  public Set<Mechanism> commandRequired() {
    return Set.of(mechanism);
  }

  /**
   * @param coroutine
   */
  @Override
  public void commandRun(Coroutine coroutine) {
    handlePacket(serveRequests.getRequest());
  }

  // these have to be so specifically scoped because Notifier requires a function which accepts no arguments
  public void periodic() {
    handlePacket(new Packets.Swerve.Periodic());
  }

  public void iterate() {
    handlePacket(new Packets.Swerve.Iterate());
  }

  /**
   * @param x
   * @param y
   * @return SwerveInputStream
   */
  public SwerveInputStream getInputStream(DoubleSupplier x, DoubleSupplier y) {
    return SwerveInputStream.of(yagslDrive, x, y);
  }
}
