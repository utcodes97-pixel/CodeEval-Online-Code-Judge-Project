import { useEffect, useState, useCallback } from "react";
import { Link } from "react-router-dom";
import { contestApi } from "../api/endpoints";
import type { ContestSummary } from "../types";
import Loader from "../components/Loader";
import Pagination from "../components/Pagination";
import { formatDate } from "../utils/format";
import { apiError } from "../api/client";

const statusClass: Record<string, string> = {
  RUNNING: "bg-emerald-500/15 text-emerald-400",
  UPCOMING: "bg-brand-500/15 text-brand-300",
  FINISHED: "bg-slate-600/30 text-slate-300",
};

export default function Contests() {
  const [items, setItems] = useState<ContestSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const res = await contestApi.list({ page, size: 12 });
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
      <h1 className="text-2xl font-bold text-white">Contests</h1>
      {error && <p className="rounded-lg bg-red-500/10 px-3 py-2 text-sm text-red-400">{error}</p>}
      {loading ? <Loader /> : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {items.length === 0 && <p className="text-slate-400">No contests available.</p>}
          {items.map((c) => (
            <Link to={`/contests/${c.slug}`} key={c.id} className="card transition-transform hover:-translate-y-1">
              <div className="flex items-center justify-between">
                <span className={`badge ${statusClass[c.status]}`}>{c.status}</span>
                <span className="text-xs text-slate-500">{c.problemCount} problems</span>
              </div>
              <h3 className="mt-3 text-lg font-semibold text-white">{c.title}</h3>
              {c.description && <p className="mt-1 line-clamp-2 text-sm text-slate-400">{c.description}</p>}
              <div className="mt-4 space-y-1 text-xs text-slate-400">
                <div>Starts: {formatDate(c.startTime)}</div>
                <div>Ends: {formatDate(c.endTime)}</div>
                <div>{c.participantCount} participants</div>
              </div>
            </Link>
          ))}
        </div>
      )}
      <Pagination page={page} totalPages={totalPages} onChange={setPage} />
    </div>
  );
}
