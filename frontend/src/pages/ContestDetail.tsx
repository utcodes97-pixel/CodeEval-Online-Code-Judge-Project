import { useEffect, useState, useCallback } from "react";
import { Link, useParams } from "react-router-dom";
import { contestApi } from "../api/endpoints";
import type { ContestDetail } from "../types";
import { DifficultyBadge } from "../components/Badge";
import Loader from "../components/Loader";
import { formatDate } from "../utils/format";
import { apiError } from "../api/client";
import { useAuth } from "../context/AuthContext";

export default function ContestDetailPage() {
  const { slug } = useParams<{ slug: string }>();
  const { isAuthenticated } = useAuth();
  const [contest, setContest] = useState<ContestDetail | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  const load = useCallback(async () => {
    try {
      setContest(await contestApi.get(slug!));
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }, [slug]);

  useEffect(() => { load(); }, [load]);

  const register = async () => {
    if (!contest) return;
    setError(""); setMessage("");
    try {
      await contestApi.register(contest.id);
      setMessage("You are registered for this contest!");
      await load();
    } catch (err) {
      setError(apiError(err));
    }
  };

  if (loading) return <Loader />;
  if (!contest) return <p className="text-red-400">{error || "Contest not found."}</p>;

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-white">{contest.title}</h1>
          <p className="mt-1 text-sm text-slate-400">
            {formatDate(contest.startTime)} — {formatDate(contest.endTime)} · Status:{" "}
            <span className="font-medium text-brand-300">{contest.status}</span>
          </p>
        </div>
        <div className="flex gap-2">
          <Link to={`/contests/${contest.id}/leaderboard`} className="btn-secondary">Leaderboard</Link>
          {isAuthenticated && !contest.registered && contest.status !== "FINISHED" && (
            <button className="btn-primary" onClick={register}>Register</button>
          )}
          {contest.registered && <span className="badge bg-emerald-500/15 text-emerald-400">Registered</span>}
        </div>
      </div>

      {message && <p className="rounded-lg bg-emerald-500/10 px-3 py-2 text-sm text-emerald-400">{message}</p>}
      {error && <p className="rounded-lg bg-red-500/10 px-3 py-2 text-sm text-red-400">{error}</p>}
      {contest.description && <div className="card whitespace-pre-wrap text-sm text-slate-300">{contest.description}</div>}

      <div className="card">
        <h2 className="mb-3 text-lg font-semibold text-white">Problems</h2>
        {contest.problems.length === 0 ? (
          <p className="text-sm text-slate-400">
            {contest.status === "UPCOMING" ? "Problems will be revealed when the contest starts." : "No problems added."}
          </p>
        ) : (
          <div className="divide-y divide-slate-800">
            {contest.problems.map((p) => (
              <div key={p.problemId} className="flex items-center justify-between py-3">
                <div className="flex items-center gap-3">
                  <span className="grid h-8 w-8 place-items-center rounded-lg bg-slate-800 font-mono text-sm text-white">
                    {p.label}
                  </span>
                  <Link to={`/problems/${p.slug}?contestId=${contest.id}`} className="text-brand-400 hover:underline">
                    {p.title}
                  </Link>
                  <DifficultyBadge difficulty={p.difficulty} />
                </div>
                <span className="text-sm text-slate-400">{p.points} pts</span>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
