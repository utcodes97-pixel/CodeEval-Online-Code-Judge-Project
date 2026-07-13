import { useEffect, useState, useCallback } from "react";
import { useParams } from "react-router-dom";
import { leaderboardApi } from "../api/endpoints";
import type { LeaderboardRow } from "../types";
import Loader from "../components/Loader";
import Pagination from "../components/Pagination";
import { formatDate } from "../utils/format";
import { apiError } from "../api/client";

export default function Leaderboard() {
  const { contestId } = useParams<{ contestId: string }>();
  const [rows, setRows] = useState<LeaderboardRow[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const res = await leaderboardApi.contest(Number(contestId), { page, size: 50 });
      setRows(res.content);
      setTotalPages(res.totalPages);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }, [contestId, page]);

  useEffect(() => { load(); }, [load]);

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-white">Leaderboard</h1>
        <button className="btn-ghost" onClick={load}>Refresh</button>
      </div>
      {error && <p className="rounded-lg bg-red-500/10 px-3 py-2 text-sm text-red-400">{error}</p>}
      {loading ? <Loader /> : (
        <div className="overflow-x-auto rounded-xl border border-slate-800">
          <table className="min-w-full divide-y divide-slate-800">
            <thead className="bg-slate-900/60 text-left text-xs uppercase tracking-wide text-slate-400">
              <tr>
                <th className="table-cell">Rank</th>
                <th className="table-cell">User</th>
                <th className="table-cell text-right">Solved</th>
                <th className="table-cell text-right">Score</th>
                <th className="table-cell text-right">Penalty</th>
                <th className="table-cell">Last AC</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {rows.length === 0 && (
                <tr><td className="table-cell text-slate-400" colSpan={6}>No standings yet.</td></tr>
              )}
              {rows.map((r) => (
                <tr key={r.userId} className="hover:bg-slate-900/40">
                  <td className="table-cell font-semibold text-white">#{r.rank}</td>
                  <td className="table-cell text-brand-400">{r.username}</td>
                  <td className="table-cell text-right text-slate-300">{r.problemsSolved}</td>
                  <td className="table-cell text-right text-slate-300">{r.totalScore}</td>
                  <td className="table-cell text-right text-slate-300">{r.penaltyMinutes}</td>
                  <td className="table-cell text-slate-400">{formatDate(r.lastAcceptedAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <Pagination page={page} totalPages={totalPages} onChange={setPage} />
    </div>
  );
}
