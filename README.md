# SensorChecker

A small native Android app that reads the device's orientation (compass direction / azimuth)
from the hardware sensors and lets you save readings to a local database.

Built as a technical assignment to demonstrate working with the `SensorManager` API,
local persistence, and a clean separation between UI and logic.

## Features

- Reads the device orientation in real time using the rotation vector sensor.
- Shows the current compass direction (e.g. "South-East") and azimuth in degrees.
- Save the current value to a local database, or clear the saved history.
- The saved list updates reactively the moment a reading is saved or cleared.

## Tech stack

- **Kotlin** as the programming language.
- **Jetpack Compose** for the UI (declarative, state-based).
- **Room** for data persistence.
- **MVVM** architecture.
- Minimum SDK 23 (Android 6.0), to support the widest range of devices.

## Architecture

The app follows an MVVM structure with a one-way data flow — state flows down to the UI,
and user events flow up to the ViewModel.

- **`model/`** — pure, stateless functions: read the sensor, calculate the azimuth, map it to a compass direction.
- **`data/`** — A Database, Azimuth Entity and DAO from Room.
- **`repositories/`** — single point that the ViewModel talks to; has access to the database and the sensor.
- **`viewmodel/`** — exposes the azimuth as state and the saved history.

## How to build and run

1. Open the project in Android Studio.
2. Let Gradle sync and download dependencies.
3. Run on a **physical device** — the rotation vector sensor probably doesn't work on most emulators.
4. Move/rotate the device to see the compass direction update; use **Save Orientation** to store a reading.