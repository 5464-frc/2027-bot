package first.robot;

import org.wpilib.command3.Coroutine;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Transform2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import first.robot.MotorDaemon.Packet;
import first.robot.MotorDaemon.RequestType;
import yams.commands3.config.SwerveDriveConfig;
import yams.commands3.swerve.SwerveDrive;

public final class Packets {
  /**
   * Drive
   * contains ChassisVelocities for the swerve drive
   */
  public final static class Drive implements Packet {
    private ChassisVelocities velocity;

    public Drive(ChassisVelocities velocity) {
      this.velocity = velocity;
    }

    @Override
    public void execute(SwerveDrive sDrive, SwerveDriveConfig sDriveConfig) {
      sDrive.setFieldRelativeChassisSpeeds(velocity);
    }

    @Override
    public RequestType getRequestType() {
      return RequestType.POST;
    }
  }

  /**
   * Iterate
   * ran every millisecond
   */
  public final static class Iterate implements Packet {
    @Override
    public void execute(SwerveDrive sDrive, SwerveDriveConfig sDriveConfig) {
      sDrive.simIterate();
    }

    @Override
    public RequestType getRequestType() {
      return RequestType.POST;
    }
  }

  /**
   * Periodic
   * ran every cycle
   */
  public final static class Periodic implements Packet {
    @Override
    public void execute(SwerveDrive sDrive, SwerveDriveConfig sDriveConfig) {
      sDrive.updateTelemetry();
    }

    @Override
    public RequestType getRequestType() {
      return RequestType.POST;
    }
  }

  /**
   * Zero
   * zeros the heading
   */
  public final static class Zero implements Packet {
    @Override
    public void execute(SwerveDrive sDrive, SwerveDriveConfig sDriveConfig) {
      sDrive.zeroOdometryHeading();
    }

    @Override
    public RequestType getRequestType() {
      return RequestType.POST;
    }
  }
}
