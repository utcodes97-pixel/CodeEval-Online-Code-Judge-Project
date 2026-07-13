# Future Improvements

- **cgroups-based metering**: measure precise CPU time and peak memory per run (e.g. via
  `runc`/cgroup v2 stats or a `nsjail`/`isolate` sandbox) instead of wall-clock + OOM signal.
- **Real-time updates**: push verdicts via WebSocket/SSE instead of client polling.
- **Rating system**: implement Elo/Glicko rating updates at contest finalization with a
  `rating_history` table and a rating graph on the dashboard.
- **Special judges / checkers**: support custom checkers and interactive problems.
- **Partial scoring & subtasks**: group test cases into subtasks with dependencies.
- **Plagiarism detection**: MOSS-style similarity checks on submissions.
- **More languages**: Go, Rust, JavaScript, C# via additional sandbox images.
- **Email delivery**: real transactional email for password reset & verification.
- **Rate limiting**: per-user submission throttling (Redis token bucket).
- **Observability**: distributed tracing, Grafana dashboards from Prometheus metrics.
- **Firecracker/gVisor**: stronger isolation than Docker for hostile multi-tenant loads.
- **Editorials & discussions**: per-problem editorial content and comment threads.
- **CI/CD**: GitHub Actions pipeline (build, test, image publish, deploy).
