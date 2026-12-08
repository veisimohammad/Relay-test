# PiLamp — Raspberry Pi 3 Server & Wiring Guide

## 1. Install Dependencies

```bash
sudo apt install python3-websockets python3-gpiozero
```

## 2. Run the Server

```bash
python3 server.py
```

The server listens on `ws://<raspberry-pi-ip>:8765`. Find your Raspberry Pi's IP address with:

```bash
hostname -I
```

## 3. Relay Module Wiring (4-Channel Active-Low)

| Relay Pin | Raspberry Pi 3 Pin (Physical) | BCM GPIO | Notes |
| --- | --- | --- | --- |
| `VCC` | Pin 2 or Pin 4 | — | 5V power (use an external 5V PSU for heavy relays with JD-VCC jumper removed) |
| `GND` | Pin 6 | — | Common ground |
| `IN1` (Lamp 1) | Pin 11 | **GPIO 17** | Active-low (`ACTIVE_HIGH = False`) |
| `IN2` (Lamp 2) | Pin 13 | **GPIO 27** | Active-low (`ACTIVE_HIGH = False`) |
| `IN3` (Lamp 3) | Pin 15 | **GPIO 22** | Active-low (`ACTIVE_HIGH = False`) |
| `IN4` (Lamp 4) | Pin 16 | **GPIO 23** | Active-low (`ACTIVE_HIGH = False`) |

For each lamp's AC circuit, connect the **live (phase)** wire through the relay's `COM` (Common) and `NO` (Normally Open) terminals so lamps stay OFF when the relay is unpowered.

## 4. WebSocket JSON Protocol (Port `8765`)

- **Server → Client** (sent on connect and broadcast on every change):
  ```json
  {"type":"state","lamps":{"1":true,"2":false,"3":false,"4":false}}
  ```
- **Client → Server**:
  ```json
  {"type":"toggle","id":1}
  {"type":"set","id":1,"on":true}
  {"type":"all","on":false}
  ```

## 5. 220V Mains Electricity Safety Warning

> **DANGER — HIGH VOLTAGE (220V AC):** Working with 220V mains electricity can cause fatal electric shock, severe burns, or fire.
> - **Always disconnect power at the circuit breaker** and verify with a voltage tester before touching or modifying any AC wiring.
> - Switch the **live (phase)** conductor only, never just the neutral.
> - Use a relay module rated above your lamps' voltage and current (typically 10A / 250V AC with optocoupler isolation).
> - House the relay board and all exposed mains terminals inside an **insulated, non-conductive enclosure**. Never touch the underside of the relay PCB while powered.
> - If you are not qualified or confident working with mains wiring, hire a licensed electrician.
