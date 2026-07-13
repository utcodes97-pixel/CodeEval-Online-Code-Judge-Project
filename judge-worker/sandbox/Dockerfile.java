# Sandbox image for Java submissions (JDK 21).
FROM eclipse-temurin:21-jdk-jammy
RUN useradd -m -u 1000 sandbox
USER sandbox
WORKDIR /box
