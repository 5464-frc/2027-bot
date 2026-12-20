package first.robot;

import java.io.File;
import java.util.Set;
import java.util.function.DoubleSupplier;
import org.wpilib.command3.Coroutine;
import org.wpilib.command3.Mechanism;
import org.wpilib.math.controller.PIDController;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.system.Filesystem;
import first.robot.constants.SimulationConstants;
import swervelib.commands3.SwerveParser;
import yams.commands3.config.SmartMotorControllerConfig;
import yams.commands3.config.SwerveDriveConfig;
import yams.commands3.swerve.SwerveDrive;
import yams.commands3.swerve.SwerveInputStream;
import yams.core.motorcontrollers.SmartMotorController;
import yams.core.telemetry.enums.TelemetryVerbosity;

/**
 * Implimentations of MotorDaemon, along with the templates thereof
 * Motors
 */
public final class Motors {
  /**
   * Constructs a new motors instance.
   */
  private Motors() {
  }

  public static class Swerve extends MotorDaemon<SwerveDrive> implements CommandFactory {
    private SwerveDriveConfig swerveConfig;
    private SmartMotorControllerConfig motorConfig;
    private SwerveDrive yagslDrive;
    private Mechanism mechanism;
    ServeMotor serveRequests;

    /**
     * Constructs a new swerve instance with the specified parameters.
     *
     * @param m the m parameter
     * @param configPath file path
     */
    public Swerve(Mechanism m, String configPath) {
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
     * directly executes a given packet from a public function, noteably public
     * bypasses the SwerveDaemon, use with caution
     */
    public void handlePacket(Packet<SwerveDrive> p) {
      if (p != null) {
        p.execute(yagslDrive);
      }
    }

    /**
     * @return String
     * boilerplate
     */
    @Override
    public String commandName() {
      return "Swerve Motor Daemon Response / Updates";
    }

    /**
     * @return Set<Mechanism>
     * required to not be Set.empty() for setting default command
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

    /**
     * Periodics.
     */
    public void periodic() {
      handlePacket(new Packets.Swerve.Periodic());
    }

    /**
     * Iterates.
     */
    public void iterate() {
      handlePacket(new Packets.Swerve.Iterate());
    }

    /**
     * @param x forward translation
     * @param y left/right translation
     * @return SwerveInputStream
     */
    public SwerveInputStream getInputStream(DoubleSupplier x, DoubleSupplier y) {
      return SwerveInputStream.of(yagslDrive, x, y);
    }
  }

  public static abstract class YAMS<E> extends MotorDaemon<E> implements CommandFactory {
    private Mechanism mechanism;
    private SmartMotorController motorController;
    private SmartMotorControllerConfig motorControllerConfig;
    ServeMotor serveRequests;
    private E yamsDevice;

    /**
     * constructs E from given motor controller / config.
     *
     * @return the resulting e
     */
    protected abstract E constructMechanism();

    /**
     * Constructs a new yams instance with the specified parameters.
     *
     * @param m the mechanism
     * @param mC motor controller
     * @param mCC motor controller config
     */
    YAMS(Mechanism m, SmartMotorController mC, SmartMotorControllerConfig mCC) {
      mechanism = m;
      motorController = mC;
      motorControllerConfig = mCC;
      yamsDevice = constructMechanism();
    }

    /**
     * @param p
     * directly executes the given packet, no daemon
     */
    public void handlePacket(Packet<E> p) {
      if (p != null && yamsDevice != null) {
        p.execute(constructMechanism());
      }
    }

    /**
     * returns command name
     *
     * @return the resulting string
     */
    @Override
    abstract public String commandName();

    /**
     * can't be empty set if default command
     *
     * @return set containing mechanisms
     */
    @Override
    abstract public Set<Mechanism> commandRequired();

    /**
     * function to be run when command called
     *
     * @param coroutine coroutine
     */
    @Override
    public void commandRun(Coroutine coroutine) {
      handlePacket(serveRequests.getRequest());
    }

    /**
     * periodic -- 20ms
     */
    public abstract void periodic();

    /**
     * iteration -- 1ms (ideally)
     */
    public abstract void iterate();
  }
}
