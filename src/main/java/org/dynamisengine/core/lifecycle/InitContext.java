package org.dynamisengine.core.lifecycle;

import java.util.Map;
import java.util.Objects;
import org.dynamisengine.core.config.DynamisConfig;

/**
 * Configuration and services made available to subsystems during initialization. The orchestrator
 * registers each service under the interface its consumers use.
 *
 * @param config runtime configuration
 * @param services interface-to-instance bindings for this world
 */
public record InitContext(DynamisConfig config, Map<Class<?>, Object> services) {
  /** Creates an initialization context without world services. */
  public static InitContext of(DynamisConfig config) {
    return new InitContext(config, Map.of());
  }

  /** Validates and snapshots the service bindings. */
  public InitContext {
    Objects.requireNonNull(config, "config must not be null");
    services = Map.copyOf(services);
    services.forEach(Class::cast);
  }

  /**
   * Returns the instance registered under the requested interface.
   *
   * @param type registered service interface
   * @param <T> service type
   * @return registered instance
   * @throws IllegalArgumentException when the world has no such binding
   */
  public <T> T service(Class<T> type) {
    Object value = services.get(type);
    if (value == null) {
      throw new IllegalArgumentException("Missing world service " + type.getName());
    }
    return type.cast(value);
  }
}
