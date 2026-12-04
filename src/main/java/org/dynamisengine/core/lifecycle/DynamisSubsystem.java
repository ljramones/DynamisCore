package org.dynamisengine.core.lifecycle;

import java.util.Optional;
import java.util.Set;

/** Lifecycle contract implemented by every Dynamis subsystem. */
public interface DynamisSubsystem {
  /** Returns the subsystem names which must initialize first. */
  default Set<String> dependencies() {
    return Set.of();
  }

  /** Starts active operation once every subsystem has initialized. */
  default void start() throws DynamisInitException {}

  /** Stops active operation in reverse dependency order before shutdown. */
  default void stop() throws DynamisShutdownException {}

  /** Returns the current health, including after a lifecycle failure. */
  SubsystemHealth health();

  /** Captures optional subsystem-specific detail for the current telemetry snapshot. */
  default Optional<Object> captureTelemetry() {
    return Optional.empty();
  }

  /**
   * Called once at engine startup.
   *
   * @param ctx initialization context
   */
  void initialize(InitContext ctx) throws DynamisInitException;

  /**
   * Called on every engine tick.
   *
   * @param ctx tick context
   */
  void tick(TickContext ctx) throws DynamisTickException;

  /**
   * Releases resources after active operation has stopped.
   *
   * @throws DynamisShutdownException if resources could not be released
   */
  void shutdown() throws DynamisShutdownException;

  /**
   * Provides the default subsystem name for logging and registration.
   *
   * @return subsystem display name
   */
  default String subsystemName() {
    return getClass().getSimpleName();
  }
}
