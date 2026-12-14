package first.robot;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import yams.commands3.swerve.SwerveDrive;

public class MotorDaemon<G> {
  /**
   * Packet
   * primary way of interfacing with any given MotorDaemon.
   */
  public interface Packet<G> {
    void execute(G res);
  }

  final class ServeMotor {
    // ignore this warn because we use implimentation-specific access in the form of "poll"
    private LinkedList<Packet<G>> requestList = new LinkedList<>();

    public void acceptRequest(Packet<G> p) {
      requestList.add(p);
    }

    Packet<G> getRequest() {
      return requestList.poll();
    }
  }
}
