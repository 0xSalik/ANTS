# Project A.N.T.S. (Autonomous Network of Telepathic Swarms)

**Current Status: Prototype / Proof of Concept**

## Overview

Project A.N.T.S. is a disaster resilience communication system designed to transform civilian smartphones into a decentralized, resilient intelligence array for search and rescue operations. The system is designed to operate entirely offline, without requiring cellular or internet connectivity.

**Note:** This repository contains the **prototype implementation** of the Project A.N.T.S. architecture. It currently features a functional Wi-Fi Direct mesh network for text and payload transmission. Advanced features such as Semantic Compression (AI-driven voice vectors) and Passive Biological Sensing (CSI respiration detection) are part of the proposed architecture and are currently in research/development phases.

### Key Innovation (Proposed)

The full vision of the system achieves a paradigm shift from traditional data transmission to semantic transmission, leveraging Edge AI and Small Language Models (SLMs) to compress human speech into ultra-lightweight vector embeddings. This approach aims to achieve approximately 99.9% bandwidth reduction compared to standard audio codecs.

## Features & Capabilities

### Current Prototype Features

- **Wi-Fi Direct Mesh Networking**: Functional peer-to-peer network formation without external infrastructure.
- **Dynamic Topology**: Nodes can join and leave the network dynamically.
- **Text/Payload Transmission**: Basic message routing between connected nodes.
- **Neighbor Discovery**: Automatic detection of nearby A.N.T.S. enabled devices.
- **Network Visualization**: Basic UI for monitoring connections.

### Proposed Architecture Features (In Development)

- **Semantic Communication**: Conversion of speech to 16-byte vector embeddings using on-device SLMs.
- **Bio-Mimetic Routing**: Ant-colony inspired pheromone routing protocols for battery optimization.
- **Passive Biological Sensing**: Detection of human respiration patterns through Wi-Fi CSI analysis.
- **Multilingual Reconstruction**: Generative AI-based message reconstruction in target languages.

## Team

- **Team Lead**: Salik Khan (CSE-24-23)
- **Member**: Adnan Firdous (CSE-24-56)
- **Member**: Saliq Bashir (CSE-24-32)

**Submission**: VBYLD 2026 Hackathon - Disaster Mitigation & Resilience Theme

## System Architecture

### Three-Layer Architecture

1. **Communication Layer (Semantic Compression)** - _Proposed_

   - On-device quantized Small Language Model processes speech
   - Extracts semantic intent and converts to 16-byte hexadecimal vector
   - **Current Status**: Text-based payload transmission implemented.

2. **Network Layer (Bio-Mimetic Routing)** - _Partially Implemented_

   - **Current Status**: Basic flooding and neighbor-aware forwarding.
   - **Future**: Probabilistic forwarding based on digital pheromones to conserve battery.

3. **Detection Layer (Passive Biological Sensing)** - _Research Phase_
   - Wi-Fi hardware repurposed as bi-static radar for respiration detection.
   - **Current Status**: Service definitions and permission handling only.

## Technical Stack

### Android Application

- **Language**: Kotlin
- **Minimum SDK**: Android 8.0 (API 26)
- **Target SDK**: Android 14 (API 34)
- **Build System**: Gradle 8.x with Kotlin DSL

### AI/ML Components (Planned)

- **Framework**: TensorFlow Lite
- **Models**: Quantized Microsoft Phi-3 or Google Gemma 2B
- **Signal Processing**: Custom CNN-LSTM for CSI analysis

### Networking

- **Mesh Formation**: Android Wi-Fi Direct (Implemented), Bluetooth Low Energy (BLE)
- **Routing Protocol**: Custom gossip protocol (Prototype)

## Prerequisites

### Development Environment

- **Operating System**: Windows 10/11, macOS 10.14+, or Linux
- **Java Development Kit**: JDK 17 or higher
- **Android Studio**: Hedgehog (2023.1.1) or newer
- **Gradle**: 8.0 or higher (included via wrapper)

### Hardware Requirements

- **Development Machine**:

  - 8GB RAM minimum (16GB recommended)
  - Multi-core processor

- **Test Devices**:
  - Minimum 2 Android smartphones running Android 8.0+ (API 26+)
  - Wi-Fi Direct support required
  - **Note**: Emulator support is limited for Wi-Fi Direct features. Physical devices are required for mesh testing.

## Installation

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/ProjectANTS.git
cd ProjectANTS
```

### 2. Open in Android Studio

1. Launch Android Studio
2. Select "Open an Existing Project"
3. Navigate to the cloned `ProjectANTS` directory
4. Click "OK" and wait for Gradle sync to complete

### 3. Configure SDK

1. Open `File > Project Structure > SDK Location`
2. Ensure Android SDK path is correctly set
3. Verify Android SDK Platform 34 is installed

## Building the Application

### Debug Build

Build debug APK from command line:

```bash
./gradlew assembleDebug
```

Output location: `app/build/outputs/apk/debug/app-debug.apk`

## Running the Application

### On Physical Device (Recommended)

Physical devices are required for mesh networking testing.

1. **Enable Developer Options & USB Debugging** on your device.
2. **Deploy Application**:
   ```bash
   ./gradlew installDebug
   ```
3. **Launch Application**:
   - Open app from device launcher
   - Grant required permissions (Location, Nearby Devices)

### Mesh Network Testing

Minimum 2 physical devices required:

1. Install application on all test devices
2. Launch app on each device
3. Grant all permissions
4. Enable "Mesh Mode" in settings
5. Devices will auto-discover via Wi-Fi Direct
6. Use the chat interface to send text payloads between devices

## Configuration

### Application Permissions

The app requires the following permissions (automatically requested):

- `ACCESS_FINE_LOCATION`: Required for Wi-Fi Direct peer discovery
- `NEARBY_WIFI_DEVICES`: Android 13+ Wi-Fi Direct permission
- `ACCESS_WIFI_STATE`, `CHANGE_WIFI_STATE`: For mesh network management

## Usage

### Basic Communication Flow (Prototype)

1. **Initialize Mesh Network**:

   - Open app and enable "Mesh Mode"
   - Wait for nearby devices to appear in discovery list
   - Mesh network forms automatically

2. **Send Message**:
   - Use the text input field to type a message
   - Tap send
   - Message routes through the connected Wi-Fi Direct group
   - Recipient receives the text payload

### Future Capabilities (Not yet active)

- **Semantic Voice Input**: Microphone input for AI vectorization is currently disabled/placeholder.
- **CSI Sensing**: Biological sensing modules are not active in this build.

## Project Structure

```
ProjectANTS/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/           # Kotlin source files
│   │   │   ├── res/            # Resources (layouts, values, drawables)
│   │   │   └── AndroidManifest.xml
│   │   ├── test/               # Unit tests
│   │   └── androidTest/        # Instrumentation tests
│   ├── build.gradle.kts        # App-level build configuration
├── gradle/
│   └── libs.versions.toml      # Centralized dependency versions
├── build.gradle.kts            # Project-level build configuration
├── settings.gradle.kts         # Project settings
├── README.md                   # This file
├── LICENSE                     # License terms
└── TECHNICAL_DESIGN.md         # Detailed technical architecture
```

## Contributing

This project is currently restricted to authorized team members only. For collaboration inquiries, contact the team lead.

## License

This project is licensed under a proprietary restrictive license. See LICENSE file for complete terms. Commercial and personal use prohibited without explicit written permission from the authors.

---

**Disclaimer**: This is a research prototype. Performance characteristics depend on environmental conditions and device capabilities.
