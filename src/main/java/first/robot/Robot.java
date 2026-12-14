// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.
package first.robot;

import static org.wpilib.units.Units.Seconds;
import org.wpilib.command3.Scheduler;
import org.wpilib.command3.Trigger;
import org.wpilib.driverstation.DriverStation;
import org.wpilib.epilogue.Epilogue;
import org.wpilib.epilogue.Logged;
import org.wpilib.framework.OpModeRobot;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.system.DataLogManager;
import org.wpilib.system.Notifier;
import first.robot.constants.SimulationConstants;
import first.robot.mechanisms.SwerveMechanism;
import first.robot.tweakable.InputTweakable;
import first.robot.tweakable.SimulationTweakable;
import yams.core.motorcontrollers.simulation.BatterySim;

@Logged
public class Robot extends OpModeRobot {
  // triggers
  SimTrigger sendPacket = new SimTrigger(false, "Send Packet");
  Trigger sendPacketTrigger = new Trigger(sendPacket.call());
  // tweakables
  SimulationTweakable simulationTweakable;
  InputTweakable inputTweakable;
  // mechanisms
  public SwerveMechanism swerveMechanism = new SwerveMechanism();
  // packets
  private final Notifier simulationNotifier = new Notifier(swerveMechanism.motorDaemon::iterate);

  // logging
  /**
   * Constructs a new robot instance.
   */
  public Robot() {
    DataLogManager.start();
    DriverStation.startDataLog(DataLogManager.getLog());

    Scheduler.getDefault().addPeriodic(() -> {
      swerveMechanism.motorDaemon.periodic();
    });
  }

  @Override
  public void simulationInit() {
    simulationTweakable = new SimulationTweakable();
    BatterySim.replaceSOCInterpolation(simulationTweakable.wornBatteryCurve);
    BatterySim.enableDischarge(SimulationConstants.BATTERY_CAPACITY_AH, SimulationConstants.BATTERY_NOMVOLT, SimulationConstants.BATTERY_NOMRES);
    simulationNotifier.startPeriodic(SimulationConstants.SIMULATION_PERIOD.in(Seconds));
    simulationNotifier.setName("Swerve Simulation");
  }

  /**
   * robot periodic code
   */
  @Override
  public void robotPeriodic() {
    Scheduler.getDefault().run();
    Epilogue.update(this);
  }
}
