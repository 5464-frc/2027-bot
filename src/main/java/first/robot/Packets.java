package first.robot;

import org.wpilib.command3.Coroutine;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Transform2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import first.robot.MotorDaemon.Packet;
import yams.commands3.config.SwerveDriveConfig;
import yams.commands3.swerve.SwerveDrive;

public final class Packets {
  public final static class Swerve {
    /**
     * Drive
     * contains ChassisVelocities for the swerve drive
     */
    public final static class Drive implements Packet<SwerveDrive> {
      private ChassisVelocities velocity;

      public Drive(ChassisVelocities velocity) {
        this.velocity = velocity;
      }

      @Override
      public void execute(SwerveDrive sDrive) {
        sDrive.setFieldRelativeChassisSpeeds(velocity);
      }
    }

    /**
     * Iterate
     * ran every millisecond
     */
    public final static class Iterate implements Packet<SwerveDrive> {
      @Override
      public void execute(SwerveDrive sDrive) {
        sDrive.simIterate();
      }
    }

    /**
     * Periodic
     * ran every cycle
     */
    public final static class Periodic implements Packet<SwerveDrive> {
      @Override
      public void execute(SwerveDrive sDrive) {
        sDrive.updateTelemetry();
      }
    }

    /**
     * Zero
     * zeros the heading
     */
    public final static class Zero implements Packet<SwerveDrive> {
      @Override
      public void execute(SwerveDrive sDrive) {
        sDrive.zeroOdometryHeading();
      }
    }
  }
}
