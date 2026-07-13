import { useEffect, useState, useCallback } from "react";
import { Link } from "react-router-dom";
import { submissionApi } from "../api/endpoints";
import type { Submission } from "../types";
import { VerdictBadge } from "../components/Badge";
import Loader from "../components/Loader";
import Pagination from "../components/Pagination";
import { formatDate, friendlyMemory, friendlyTime } from "../utils/format";
import { apiError } from "../api/client";

export default function Submissions() {
  const [items, setItems] = useState<Submission[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const res = await submissionApi.mine({ page, size: 20 });
      setItems(res.content);
      setTotalPages(res.totalPages);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }, [page]);

  useEffect(() => { load(); }, [load]);

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold text-white">My Submissions</h1>
      {error && <p className="rounded-lg bg-red-500/10 px-3 py-2 text-sm text-red-400">{error}</p>}
      {loading ? <Loader /> : (
        <div className="overflow-x-auto rounded-xl border border-slate-800">
          <table className="min-w-full divide-y divide-slate-800">
            <thead className="bg-slate-900/60 text-left text-xs uppercase tracking-wide text-slate-400">
              <tr>
                <th className="table-cell">Problem</th>
                <th className="table-cell">Language</th>
                <th className="table-cell">Verdict</th>
                <th className="table-cell">Time</th>
                <th className="table-cell">Memory</th>
                <th className="table-cell">When</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {items.length === 0 && (
                <tr><td className="table-cell text-slate-400" colSpan={6}>No submissions yet.</td></tr>
              )}
              {items.map((s) => (
                <tr key={s.id} className="hover:bg-slate-900/40">
                  <td className="table-cell">
                    <Link to={`/submissions/${s.id}`} className="text-brand-400 hover:underline">
                      #{s.id} {s.problemTitle ?? `Problem ${s.problemId}`}
                    </Link>
                  </td>
                  <td className="table-cell text-slate-300">{s.language ?? "-"}</td>
                  <td className="table-cell"><VerdictBadge verdict={s.verdict} /></td>
                  <td className="table-cell text-slate-300">{friendlyTime(s.timeUsedMs)}</td>
                  <td className="table-cell text-slate-300">{friendlyMemory(s.memoryUsedKb)}</td>
                  <td className="table-cell text-slate-400">{formatDate(s.createdAt)}</td>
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
