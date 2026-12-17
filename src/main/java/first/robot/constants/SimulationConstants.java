package first.robot.constants;

import static org.wpilib.units.Units.MilliOhms;
import static org.wpilib.units.Units.Milliseconds;
import static org.wpilib.units.Units.Volts;
import org.wpilib.units.measure.Resistance;
import org.wpilib.units.measure.Time;
import org.wpilib.units.measure.Voltage;

public final class SimulationConstants {
  public final static double BATTERY_CAPACITY_AH = 18;
  public final static Voltage BATTERY_NOMVOLT = Volts.of(11);
  public final static Resistance BATTERY_NOMRES = MilliOhms.of(20);
  public final static Time SIMULATION_PERIOD = Milliseconds.of(1);
}
