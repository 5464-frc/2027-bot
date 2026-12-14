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

public class MotorDaemon implements CommandFactory {
  /**
   * RequestType
   * used to determine handling / logging of request in the associated packet.
   */
  public enum RequestType {
    GET,
    POST,
    LOG
  }

  /**
   * Packet
   *
   * contains a function which is run using the yagsl-configured swerve system
   */
  public interface Packet {
    RequestType getRequestType();

    void execute(SwerveDrive sDrive, SwerveDriveConfig sDriveConfig);
  }

  /**
   * ServeMotor
   * functions as a method for getting/sending data to YAGSL & other implimented
   * motor libraries
   * internally contains a packet format, response list, and handler
   */
  final class ServeMotor {
    // ignore this warn because we use implimentation-specific access in the form of "poll"
    private LinkedList<Packet> requestList = new LinkedList<>();

    public void acceptRequest(Packet p) {
      requestList.add(p);
    }

    Packet getRequest() {
      return requestList.poll();
    }
  }

  private SwerveDriveConfig swerveConfig;
  private SwerveDrive yagslDrive;
  private Mechanism mechanism;
  private SmartMotorControllerConfig motorConfig;
  ServeMotor serveRequests;

  public MotorDaemon(Mechanism m, String configPath) {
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

  public void handlePacket(Packet p) {
    if (p != null) {
      p.execute(yagslDrive, swerveConfig);
    }
  }

  @Override
  public String commandName() {
    return "Motor Daemon Response / Updates";
  }

  @Override
  public Set<Mechanism> commandRequired() {
    return Set.of(mechanism);
  }

  @Override
  public void commandRun(Coroutine coroutine) {
    handlePacket(serveRequests.getRequest());
  }

  // these have to be so specifically scoped because Notifier requires a function which accepts no arguments
  public void periodic() {
    handlePacket(new Packets.Periodic());
  }

  public void iterate() {
    handlePacket(new Packets.Iterate());
  }

  public SwerveInputStream getInputStream(DoubleSupplier x, DoubleSupplier y) {
    return SwerveInputStream.of(yagslDrive, x, y);
  }
}
