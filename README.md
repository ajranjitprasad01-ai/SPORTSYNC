# SPORTSYNC

A native Android mobile application for local sports partner discovery, team roster management, match hosting, and real-time communication.

## Core Features
- **Authentication & Sports Profiles:** Email/password login with skill tier, city, and preferred sport tracking.
- **Player & Team Discovery:** Dynamic RecyclerView feeds for connecting with nearby athletes and managing captain-approved team join requests.
- **Automated Team Balancing:** Java snake-draft algorithm weighting players by skill tier (Professional, Intermediate, Beginner) for balanced rosters.
- **Match Hosting & QR Check-In:** Event creation with QR attendance generation and scanning via CameraX and ZXing.
- **Real-Time Chat & WebRTC Calling:** Firestore-synced messaging with peer-to-peer voice and video calling via ZegoCloud.
- **Locker Room Social Feed:** Community photo and video posts rendered with Google Media3 ExoPlayer.

## Tech Stack
- **Client:** Native Android (Java, XML, Material Components)
- **Backend:** Firebase Authentication, Cloud Firestore, Firebase Storage
- **Media & Calling:** ZegoCloud WebRTC SDK, Google Media3 ExoPlayer
- **Scanning:** CameraX API, ZXing
