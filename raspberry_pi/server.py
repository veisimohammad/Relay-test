#!/usr/bin/env python3
"""
PiLamp — 4-Lamp WebSocket Relay Server for Raspberry Pi 3

Controls a 4-channel relay module over WebSocket (no HTTP/REST).
Install dependencies on Raspberry Pi OS:
    sudo apt update && sudo apt install -y python3-websockets python3-gpiozero

Run:
    python3 server.py
"""

import asyncio
import json
import logging
import signal
from typing import Dict, Set

import websockets
from gpiozero import OutputDevice

# ==============================================================================
# Hardware Configuration
# ==============================================================================

# Most 4-channel relay modules for Raspberry Pi are active-low (LOW turns relay ON).
# Change to True if your relay board is active-high.
ACTIVE_HIGH: bool = False

# Network configuration
HOST: str = "0.0.0.0"
PORT: int = 8765

# Lamp ID -> BCM GPIO pin number
LAMP_PINS: Dict[int, int] = {
    1: 17,  # Physical pin 11
    2: 27,  # Physical pin 13
    3: 22,  # Physical pin 15
    4: 23,  # Physical pin 16
}

# ==============================================================================
# Logging
# ==============================================================================

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(message)s",
)
logger = logging.getLogger("pilamp")

# ==============================================================================
# Relay Controller & Client Registry
# ==============================================================================

relays: Dict[int, OutputDevice] = {}
connected_clients: Set[object] = set()


def init_relays() -> None:
    """Initialize all 4 relay channels in the OFF state."""
    for lamp_id, bcm_pin in LAMP_PINS.items():
        relays[lamp_id] = OutputDevice(
            pin=bcm_pin,
            active_high=ACTIVE_HIGH,
            initial_value=False,
        )
    mode = "active-high" if ACTIVE_HIGH else "active-low"
    logger.info("Initialized %d relays (%s): %s", len(relays), mode, LAMP_PINS)


def cleanup_relays() -> None:
    """Turn all lamps OFF and release GPIO resources safely."""
    for lamp_id, device in relays.items():
        try:
            device.off()
            device.close()
        except Exception as exc:
            logger.warning("Error cleaning up lamp %d: %s", lamp_id, exc)
    relays.clear()
    logger.info("All relays turned off and GPIO pins released.")


def build_state_payload() -> str:
    """Serialize the authoritative lamp state directly from GPIO outputs."""
    lamps_state = {str(lamp_id): bool(device.is_active) for lamp_id, device in sorted(relays.items())}
    return json.dumps({"type": "state", "lamps": lamps_state}, separators=(",", ":"))


async def send_safe(websocket: object, message: str) -> None:
    """Send a message to one client, ignoring disconnect errors."""
    try:
        await websocket.send(message)  # type: ignore[attr-defined]
    except Exception:
        pass


async def broadcast_state() -> None:
    """Broadcast the current state to every connected client."""
    if not connected_clients:
        return
    payload = build_state_payload()
    await asyncio.gather(*(send_safe(ws, payload) for ws in list(connected_clients)))


def is_valid_lamp_id(value: object) -> bool:
    """Return True if value is a strict int (not bool) matching a configured lamp."""
    return isinstance(value, int) and not isinstance(value, bool) and value in relays


def process_command(raw_message: object) -> bool:
    """
    Parse and apply an incoming JSON command.
    Returns True if a valid command was executed and state should be broadcast.
    Invalid or malformed messages are silently ignored.
    """
    if not isinstance(raw_message, str):
        return False

    try:
        data = json.loads(raw_message)
    except json.JSONDecodeError:
        logger.debug("Ignored invalid JSON message.")
        return False

    if not isinstance(data, dict):
        return False

    msg_type = data.get("type")

    if msg_type == "toggle":
        lamp_id = data.get("id")
        if not is_valid_lamp_id(lamp_id):
            return False
        device = relays[lamp_id]  # type: ignore[index]
        device.toggle()
        logger.info("Lamp %d toggled -> %s", lamp_id, "ON" if device.is_active else "OFF")
        return True

    if msg_type == "set":
        lamp_id = data.get("id")
        turn_on = data.get("on")
        if not is_valid_lamp_id(lamp_id) or not isinstance(turn_on, bool):
            return False
        device = relays[lamp_id]  # type: ignore[index]
        device.on() if turn_on else device.off()
        logger.info("Lamp %d set -> %s", lamp_id, "ON" if device.is_active else "OFF")
        return True

    if msg_type == "all":
        turn_on = data.get("on")
        if not isinstance(turn_on, bool):
            return False
        for device in relays.values():
            device.on() if turn_on else device.off()
        logger.info("All lamps set -> %s", "ON" if turn_on else "OFF")
        return True

    return False


# ==============================================================================
# WebSocket Connection Handler
# ==============================================================================

async def handle_client(websocket: object, *_args: object) -> None:
    """
    Handle a single WebSocket client connection.
    Accepts optional extra args for compatibility across python3-websockets versions.
    """
    remote = getattr(websocket, "remote_address", "unknown")
    connected_clients.add(websocket)
    logger.info("Client connected: %s (total: %d)", remote, len(connected_clients))

    try:
        # Immediately send the authoritative state on connect
        await send_safe(websocket, build_state_payload())

        async for message in websocket:  # type: ignore[attr-defined]
            if process_command(message):
                await broadcast_state()
    except websockets.exceptions.ConnectionClosed:
        pass
    except Exception as exc:
        logger.warning("Unexpected client error (%s): %s", remote, exc)
    finally:
        connected_clients.discard(websocket)
        logger.info("Client disconnected: %s (total: %d)", remote, len(connected_clients))


# ==============================================================================
# Entrypoint
# ==============================================================================

async def main() -> None:
    init_relays()
    stop_event = asyncio.Event()

    loop = asyncio.get_running_loop()
    for sig in (signal.SIGINT, signal.SIGTERM):
        try:
            loop.add_signal_handler(sig, stop_event.set)
        except NotImplementedError:
            pass

    try:
        async with websockets.serve(handle_client, HOST, PORT, ping_interval=20, ping_timeout=10):
            logger.info("PiLamp WebSocket server listening on ws://%s:%d", HOST, PORT)
            await stop_event.wait()
    finally:
        cleanup_relays()


if __name__ == "__main__":
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        pass
