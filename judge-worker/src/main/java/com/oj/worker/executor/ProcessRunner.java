package com.oj.worker.executor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.*;

/**
 * Runs an external process with a hard wall-clock timeout, feeding it a string
 * on stdin and capturing stdout/stderr up to a byte cap. Stream draining runs
 * on dedicated threads to avoid deadlocks when a child fills its pipe buffers.
 */
@Slf4j
@Component
public class ProcessRunner {

    private static final ExecutorService STREAM_POOL =
            Executors.newCachedThreadPool(r -> {
                Thread t = new Thread(r, "proc-stream");
                t.setDaemon(true);
                return t;
            });

    public ProcessResult run(List<String> command, String stdin, long timeoutMs, long maxOutputBytes) {
        long start = System.nanoTime();
        Process process;
        try {
            process = new ProcessBuilder(command).redirectErrorStream(false).start();
        } catch (IOException e) {
            log.error("Failed to start process {}: {}", command, e.getMessage());
            return new ProcessResult(-1, "", "Failed to start process: " + e.getMessage(),
                    false, false, elapsedMs(start));
        }

        Future<CappedOutput> outFuture = STREAM_POOL.submit(() -> drain(process.getInputStream(), maxOutputBytes));
        Future<CappedOutput> errFuture = STREAM_POOL.submit(() -> drain(process.getErrorStream(), maxOutputBytes));

        writeStdin(process, stdin);

        boolean finished;
        try {
            finished = process.waitFor(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
            return new ProcessResult(-1, "", "Interrupted", false, false, elapsedMs(start));
        }

        if (!finished) {
            process.destroyForcibly();
            waitQuietly(process);
            CappedOutput out = get(outFuture);
            return new ProcessResult(-1, out.text(), "", true, out.exceeded(), elapsedMs(start));
        }

        CappedOutput out = get(outFuture);
        CappedOutput err = get(errFuture);
        return new ProcessResult(process.exitValue(), out.text(), err.text(),
                false, out.exceeded() || err.exceeded(), elapsedMs(start));
    }

    private void writeStdin(Process process, String stdin) {
        try (OutputStream os = process.getOutputStream()) {
            if (stdin != null) {
                os.write(stdin.getBytes(StandardCharsets.UTF_8));
            }
            os.flush();
        } catch (IOException ignored) {
            // Child may have exited before consuming all input; not fatal.
        }
    }

    private CappedOutput drain(InputStream in, long maxBytes) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        boolean exceeded = false;
        byte[] chunk = new byte[8192];
        try {
            int read;
            while ((read = in.read(chunk)) != -1) {
                if (buffer.size() < maxBytes) {
                    int allowed = (int) Math.min(read, maxBytes - buffer.size());
                    buffer.write(chunk, 0, allowed);
                    if (allowed < read) exceeded = true;
                } else {
                    exceeded = true;
                }
            }
        } catch (IOException ignored) {
            // Stream closed on process death.
        }
        return new CappedOutput(buffer.toString(StandardCharsets.UTF_8), exceeded);
    }

    private CappedOutput get(Future<CappedOutput> future) {
        try {
            return future.get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            return new CappedOutput("", false);
        }
    }

    private void waitQuietly(Process process) {
        try {
            process.waitFor(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }

    private record CappedOutput(String text, boolean exceeded) {}
}
