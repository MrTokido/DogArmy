# Dog Army Commander (NeoForge 1.21.1)

Keys (rebindable under Controls > Dog Army):
- Z  sit all your tamed wolves
- X  stand all up
- C  attack whatever you're looking at (crosshair, or the nearest mob in a cone in front of you);
     if nothing is there, the pack charges to the spot you're looking at
- V  recall dogs to you

Affects only wolves you own within 64 blocks. Never targets players or your own pets.

## Build
Needs JDK 21. Add a Gradle wrapper (copy gradlew, gradlew.bat and the gradle/ folder from the NeoForge MDK,
or run `gradle wrapper` with Gradle 8.10+ installed), then:

    ./gradlew build        -> build/libs/dogarmy-1.0.0.jar
    ./gradlew runClient    -> test in a dev client

Drop the jar into mods/. Install on both client and server for multiplayer.
