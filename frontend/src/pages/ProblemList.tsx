import { useEffect, useState, useCallback } from "react";
import { Link } from "react-router-dom";
import { problemApi } from "../api/endpoints";
import type { ProblemSummary, Tag } from "../types";
import { DifficultyBadge } from "../components/Badge";
import Loader from "../components/Loader";
import Pagination from "../components/Pagination";
import { apiError } from "../api/client";

export default function ProblemList() {
  const [problems, setProblems] = useState<ProblemSummary[]>([]);
  const [tags, setTags] = useState<Tag[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const [search, setSearch] = useState("");
  const [difficulty, setDifficulty] = useState("");
  const [tag, setTag] = useState("");

  const load = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const res = await problemApi.list({
        search: search || undefined,
        difficulty: difficulty || undefined,
        tag: tag || undefined,
        page,
        size: 20,
      });
      setProblems(res.content);
      setTotalPages(res.totalPages);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  }, [search, difficulty, tag, page]);

  useEffect(() => { load(); }, [load]);
  useEffect(() => { problemApi.tags().then(setTags).catch(() => undefined); }, []);

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-white">Problems</h1>
      </div>

      <div className="card grid gap-3 sm:grid-cols-4">
        <input
          className="input sm:col-span-2"
          placeholder="Search by title..."
          value={search}
          onChange={(e) => { setPage(0); setSearch(e.target.value); }}
        />
        <select className="input" value={difficulty}
          onChange={(e) => { setPage(0); setDifficulty(e.target.value); }}>
          <option value="">All difficulties</option>
          <option value="EASY">Easy</option>
          <option value="MEDIUM">Medium</option>
          <option value="HARD">Hard</option>
        </select>
        <select className="input" value={tag} onChange={(e) => { setPage(0); setTag(e.target.value); }}>
          <option value="">All tags</option>
          {tags.map((t) => <option key={t.id} value={t.slug}>{t.name}</option>)}
        </select>
      </div>

      {error && <p className="rounded-lg bg-red-500/10 px-3 py-2 text-sm text-red-400">{error}</p>}

      {loading ? (
        <Loader />
      ) : (
        <div className="overflow-x-auto rounded-xl border border-slate-800">
          <table className="min-w-full divide-y divide-slate-800">
            <thead className="bg-slate-900/60 text-left text-xs uppercase tracking-wide text-slate-400">
              <tr>
                <th className="table-cell">Title</th>
                <th className="table-cell">Difficulty</th>
                <th className="table-cell">Tags</th>
                <th className="table-cell text-right">Acceptance</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {problems.length === 0 && (
                <tr><td className="table-cell text-slate-400" colSpan={4}>No problems found.</td></tr>
              )}
              {problems.map((p) => (
                <tr key={p.id} className="hover:bg-slate-900/40">
                  <td className="table-cell">
                    <Link to={`/problems/${p.slug}`} className="font-medium text-brand-400 hover:underline">
                      {p.title}
                    </Link>
                    {!p.published && <span className="badge ml-2 bg-slate-700 text-slate-300">draft</span>}
                  </td>
                  <td className="table-cell"><DifficultyBadge difficulty={p.difficulty} /></td>
                  <td className="table-cell">
                    <div className="flex flex-wrap gap-1">
                      {p.tags.map((t) => (
                        <span key={t} className="badge bg-slate-800 text-slate-300">{t}</span>
                      ))}
                    </div>
                  </td>
                  <td className="table-cell text-right text-slate-300">
                    {p.acceptanceRate.toFixed(1)}%
                    <span className="ml-1 text-xs text-slate-500">({p.acceptedSubmissions}/{p.totalSubmissions})</span>
                  </td>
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
