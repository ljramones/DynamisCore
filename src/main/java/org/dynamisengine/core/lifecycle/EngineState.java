package org.dynamisengine.core.lifecycle;

/**
 * Application-visible lifecycle state of the engine.
 *
 * <p>The engine publishes these states through its lifecycle telemetry.
 */
public enum EngineState {
  /** Builder constructed, nothing started. */
  CREATED,
  /** Subsystems starting, bootstrapper running. */
  INITIALIZING,
  /** Tick loop active, application receiving update() calls. */
  RUNNING,
  /** Tick loop suspended. Application notified via onPause/onResume. */
  PAUSED,
  /** Non-recoverable error. Awaiting shutdown. */
  FAULTED,
  /** Shutdown in progress, subsystems closing. */
  STOPPING,
  /** All resources released. Terminal. */
  STOPPED
}
