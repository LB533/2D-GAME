# Build the game
FROM eclipse-temurin:17-jdk AS build

WORKDIR /app
COPY . .

RUN chmod +x gradlew \
    && ./gradlew --no-daemon core:test lwjgl3:dist

# Run the game
FROM eclipse-temurin:17-jre

WORKDIR /app

# Libraries required by LWJGL/GLFW for Linux graphics && Sounds
RUN apt-get update && apt-get install -y --no-install-recommends \
    libasound2t64  \
    libasound2-plugins \
    libpulse0 \
    libx11-6 \
    libxext6 \
    libxrender1 \
    libxtst6 \
    libxi6 \
    libgl1 \
    libglx0 \
    libxrandr2 \
    libxinerama1 \
    libxcursor1 \
    libxxf86vm1 \
    && rm -rf /var/lib/apt/lists/*

COPY --from=build /app/lwjgl3/build/libs/ /app/libs/

# Start the runnable JAR
CMD ["sh", "-c", "set -- /app/libs/*.jar; if [ ! -f \"$1\" ]; then echo 'ERROR: No JAR found in /app/libs'; exit 1; fi; exec java -jar \"$1\""]
