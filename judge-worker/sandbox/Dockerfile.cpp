# Sandbox image for C++ submissions. Contains g++ and coreutils (timeout).
# Runs as an unprivileged user; the worker adds all runtime isolation flags.
FROM gcc:13-bookworm
RUN useradd -m -u 1000 sandbox
USER sandbox
WORKDIR /box
