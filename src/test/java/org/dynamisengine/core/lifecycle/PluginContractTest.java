package org.dynamisengine.core.lifecycle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.dynamisengine.core.config.DynamisConfig;
import org.junit.jupiter.api.Test;

class PluginContractTest {
  @Test
  void lifecycleStatesRoundTripThroughEngineTelemetry() {
    var states =
        List.of("CREATED", "INITIALIZING", "RUNNING", "PAUSED", "FAULTED", "STOPPING", "STOPPED");
    assertEquals(
        states, java.util.Arrays.stream(WorldEngineState.values()).map(Enum::name).toList());
    for (var name : states) {
      var state = WorldEngineState.valueOf(name);
      var telemetry = new EngineTelemetry(state, 0, 0, 0, 0, 0, 0, 0);
      assertSame(state, telemetry.state());
    }
  }

  @Test
  void initializationRetainsTypedServicesWithoutRetainingTheMutableMap() {
    Runnable service = () -> {};
    Map<Class<?>, Object> services = new HashMap<>();
    services.put(Runnable.class, service);
    var context = new InitContext(DynamisConfig.empty(), services);
    services.clear();
    assertSame(service, context.service(Runnable.class));
    assertThrows(IllegalArgumentException.class, () -> context.service(CharSequence.class));
    assertThrows(
        ClassCastException.class,
        () -> new InitContext(DynamisConfig.empty(), Map.of(Runnable.class, "wrong type")));
  }

  @Test
  void snapshotKeepsHealthCountsTimingAndTypedDetail() {
    var engine = new EngineTelemetry(WorldEngineState.RUNNING, 3L, 0.5, 5, 4, 6, 10, 100);
    var health = SubsystemHealth.healthy("Input", 3L);
    var detail = SubsystemTelemetry.of(health, 42);
    var snapshot = new WorldTelemetrySnapshot(engine, Map.of("Input", detail), null);
    assertEquals(1, snapshot.healthyCount());
    assertFalse(snapshot.hasIssues());
    assertSame(health, snapshot.subsystem("Input").health());
    assertEquals(42, snapshot.subsystem("Input").detailAs(Integer.class));
    assertEquals(50, snapshot.engine().budgetPercent());
  }
}
