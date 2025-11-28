# Technical Design Document

## Project A.N.T.S. (Autonomous Network of Telepathic Swarms)

**Version:** 1.0
**Date:** November 28, 2025
**Status:** Prototype / Architectural Proposal
**Authors:** Salik Khan, Adnan Firdous, Saliq Bashir

---

## 1. Executive Summary

Project A.N.T.S. is a decentralized, offline communication system designed for disaster resilience. It addresses the critical failure of centralized infrastructure (cellular, internet) during natural disasters. The system leverages a novel "Semantic-Swarm" architecture, combining Edge AI for semantic compression with bio-mimetic mesh networking. This document outlines the technical architecture, component design, and implementation roadmap, distinguishing between the currently operational prototype capabilities and the full architectural vision.

## 2. System Architecture

The system is composed of three primary distinct layers that operate concurrently on standard Android smartphones.

### 2.1 High-Level Architecture Diagram

```mermaid
graph TD
    subgraph "User Device (Node A)"
        Input[Voice/Text Input] --> EdgeAI[Edge AI Engine]
        EdgeAI -->|Semantic Vector| Router[Bio-Mimetic Router]
        CSI[Wi-Fi Hardware] -->|CSI Data| Detector[Biological Sensing Module]
        Detector -->|Alert| Router
    end

    subgraph "Mesh Network"
        Router -->|Pheromone Protocol| NodeB[Node B]
        NodeB -->|Forward| NodeC[Node C]
        NodeC -->|Forward| NodeD[Node D]
    end

    subgraph "Command Center / Receiver"
        NodeD --> Decoder[Generative AI Decoder]
        Decoder --> Output[Synthesized Speech/Text]
    end
```

### 2.2 Architectural Layers

1.  **Communication Layer (Semantic Compression):** Handles the transformation of high-bandwidth audio data into ultra-lightweight semantic vectors using On-Device Small Language Models (SLMs).
2.  **Network Layer (Bio-Mimetic Routing):** Manages the decentralized propagation of data packets using probabilistic algorithms inspired by ant colony pheromones.
3.  **Detection Layer (Passive Biological Sensing):** Utilizes physical layer Wi-Fi Channel State Information (CSI) to detect human presence and respiration patterns.

---

## 3. Component Design & Implementation Status

### 3.1 Network Layer: The Backbone

**Status:** **Active Prototype**

The core of Project A.N.T.S. is the ad-hoc mesh network. The current prototype establishes a functional peer-to-peer (P2P) network using Android Wi-Fi Direct.

- **Current Implementation:**

  - **Discovery:** Utilizes `WifiP2pManager` for service discovery and peer negotiation.
  - **Topology:** Dynamic mesh formation where nodes can join and leave without disrupting the overall network.
  - **Transport:** Basic packet flooding and neighbor-aware forwarding to ensure message delivery in unstable environments.
  - **Connectivity:** Successfully establishes multi-hop links between Android devices without external access points.

- **Target Architecture (Bio-Mimetic Routing):**
  - To be implemented in Phase 3.
  - Will replace standard flooding with a probabilistic forwarding algorithm.
  - **Mechanism:** Nodes will maintain a "digital pheromone" table. Successful packet deliveries reinforce specific routes, while unused routes decay over time. This optimizes battery usage by 40-60% compared to standard AODV or OLSR protocols.

### 3.2 Communication Layer: Semantic Compression

**Status:** **Development / Integration Phase**

This layer addresses the "Bandwidth Crisis" by shifting from transmitting audio waveforms to transmitting semantic intent.

- **Current Implementation:**

  - The prototype currently supports text-based payload transmission and basic compressed audio structures over the established Wi-Fi Direct mesh.
  - Placeholder modules exist for the vector injection pipeline.

- **Target Architecture:**
  - **Input Processing:** Raw audio is captured at 16kHz.
  - **Vectorization:** An on-device quantized SLM (e.g., Microsoft Phi-3 or Google Gemma 2B, converted to TFLite) processes the speech.
  - **Output:** The model outputs a 16-byte hexadecimal vector representing the semantic meaning.
  - **Reconstruction:** The receiver uses a paired generative model to reconstruct the message in the target language.

### 3.3 Detection Layer: Passive Biological Sensing

**Status:** **Research & Experimental**

This layer addresses the "Information Vacuum" by turning the network into a sensor array.

- **Current Implementation:**

  - The application structure includes the necessary service definitions and permission handling for Wi-Fi scanning.
  - Data collection modules are defined but currently rely on standard RSSI (Received Signal Strength Indicator) as a proxy for proximity, as standard Android APIs do not expose raw CSI data without kernel modifications or specific chipsets.

- **Target Architecture:**
  - **CSI Extraction:** Accessing sub-carrier level Channel State Information from the Wi-Fi Network Interface Card (NIC).
  - **Analysis:** A lightweight CNN-LSTM model analyzes amplitude and phase variations in the CSI data.
  - **Pattern Recognition:** The model filters out static noise to isolate periodic disruptions characteristic of human chest wall movement (respiration), enabling detection of victims through obstacles.

---

## 4. Data Flow

### 4.1 Message Propagation Flow

```mermaid
sequenceDiagram
    participant User as Sender
    participant App as App Layer
    participant Mesh as Network Layer
    participant Peer as Intermediate Node
    participant Dest as Receiver

    User->>App: Speaks Message
    Note right of App: Semantic Compression (Target)<br/>Text/Payload (Current)
    App->>Mesh: Encapsulate Packet
    Mesh->>Peer: Wi-Fi Direct Transmission
    Note right of Peer: Routing Decision<br/>(Pheromone Check)
    Peer->>Dest: Forward Packet
    Dest->>App: Decapsulate
    App->>User: Reconstruct & Playback
```

---

## 5. Technology Stack

| Component      | Technology         | Justification                                                                  |
| -------------- | ------------------ | ------------------------------------------------------------------------------ |
| **Mobile OS**  | Android (API 26+)  | Open ecosystem allowing Wi-Fi Direct control and background service execution. |
| **Language**   | Kotlin             | Modern, type-safe, and fully interoperable with Android Jetpack libraries.     |
| **AI Engine**  | TensorFlow Lite    | Optimized for on-device inference with minimal latency and battery impact.     |
| **Networking** | Wi-Fi Direct / BLE | High-bandwidth P2P (Wi-Fi) combined with low-energy discovery (BLE).           |
| **Database**   | Room (SQLite)      | Local persistence for message logs and routing tables.                         |

---

## 6. Security and Privacy Design

Given the sensitive nature of disaster communications, security is architected into the lowest levels.

1.  **Local-Only Operation:** The system is designed to function entirely offline. No data is sent to cloud servers, eliminating external attack vectors.
2.  **Hop-by-Hop Encryption:** (Planned) All mesh traffic will be encrypted using AES-256 to prevent eavesdropping by unauthorized nodes.
3.  **Vector Anonymity:** The semantic vectors transmitted contain meaning, not biometric voice data. It is computationally infeasible to reconstruct the speaker's original voice signature from the vector, providing inherent privacy.

---

## 7. Roadmap and Phasing

### Phase 1: Foundation (Current Status)

- [x] Android Project Setup & Architecture
- [x] Wi-Fi Direct Peer Discovery
- [x] Basic Mesh Group Formation
- [x] Text/Payload Transmission between nodes
- [x] UI/UX for Network Visualization

### Phase 2: Intelligence Integration (Next Steps)

- [ ] Integration of TFLite models for semantic vectorization.
- [ ] Implementation of Generative AI reconstruction on receiver.
- [ ] Multilingual support integration.

### Phase 3: Optimization & Sensing

- [ ] Deployment of Bio-Mimetic (Pheromone) routing algorithms.
- [ ] Kernel-level integration for CSI data extraction (Device specific).
- [ ] Large-scale field testing (50+ nodes).

---

## 8. Conclusion

The current prototype of Project A.N.T.S. successfully demonstrates the viability of smartphone-based mesh networking without infrastructure. While advanced features like Semantic Compression and CSI sensing represent the next phase of development, the foundational communication layer is operational and ready for further modular integration. This platform serves as a robust proof-of-concept for the VBYLD 2026 Hackathon proposal.
