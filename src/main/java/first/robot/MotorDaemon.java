package first.robot;

import java.util.LinkedList;

public class MotorDaemon<G> {
  protected MotorDaemon() {
    // intentionally empty; MotorDaemon shouldn't be directly initalized
  }

  /**
   * Packet
   * primary way of interfacing with any given MotorDaemon.
   * G is typically of type Swerve or X
   */
  public interface Packet<G> {
    void execute(G res);
  }

  final class ServeMotor {
    private LinkedList<Packet<G>> requestList = new LinkedList<>();

    public void acceptRequest(Packet<G> p) {
      requestList.add(p);
    }

    Packet<G> getRequest() {
      return requestList.poll();
    }
  }
}
