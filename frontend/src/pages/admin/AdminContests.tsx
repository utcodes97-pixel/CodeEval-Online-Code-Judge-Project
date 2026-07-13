import { FormEvent, useCallback, useEffect, useState } from "react";
import { contestApi, adminApi } from "../../api/endpoints";
import type { ContestSummary, ContestDetail } from "../../types";
import Loader from "../../components/Loader";
import { formatDate } from "../../utils/format";
import { apiError } from "../../api/client";

const EMPTY = { title: "", description: "", startTime: "", endTime: "", penaltyMinutes: 20, published: true };

export default function AdminContests() {
  const [contests, setContests] = useState<ContestSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [msg, setMsg] = useState("");
  const [form, setForm] = useState({ ...EMPTY });
  const [manage, setManage] = useState<ContestDetail | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    try { setContests((await contestApi.list({ page: 0, size: 100 })).content); }
    catch (e) { setError(apiError(e)); }
    finally { setLoading(false); }
  }, []);

  useEffect(() => { load(); }, [load]);

  const create = async (e: FormEvent) => {
    e.preventDefault();
    setError(""); setMsg("");
    try {
      await adminApi.createContest({
        title: form.title,
        description: form.description || undefined,
        startTime: new Date(form.startTime).toISOString(),
        endTime: new Date(form.endTime).toISOString(),
        penaltyMinutes: Number(form.penaltyMinutes),
        published: form.published,
      });
      setForm({ ...EMPTY });
      setMsg("Contest created.");
      await load();
    } catch (e2) { setError(apiError(e2)); }
  };

  const remove = async (c: ContestSummary) => {
    if (!confirm(`Delete contest "${c.title}"?`)) return;
    try { await adminApi.deleteContest(c.id); await load(); } catch (e) { setError(apiError(e)); }
  };

  return (
    <div className="space-y-5">
      {error && <p className="rounded-lg bg-red-500/10 px-3 py-2 text-sm text-red-400">{error}</p>}
      {msg && <p className="rounded-lg bg-emerald-500/10 px-3 py-2 text-sm text-emerald-400">{msg}</p>}

      <form className="card space-y-3" onSubmit={create}>
        <h2 className="text-lg font-semibold text-white">Create contest</h2>
        <input className="input" placeholder="Title" value={form.title}
          onChange={(e) => setForm({ ...form, title: e.target.value })} required />
        <textarea className="input" rows={2} placeholder="Description" value={form.description}
          onChange={(e) => setForm({ ...form, description: e.target.value })} />
        <div className="grid gap-3 sm:grid-cols-3">
          <div>
            <label className="label">Start time</label>
            <input className="input" type="datetime-local" value={form.startTime}
              onChange={(e) => setForm({ ...form, startTime: e.target.value })} required />
          </div>
          <div>
            <label className="label">End time</label>
            <input className="input" type="datetime-local" value={form.endTime}
              onChange={(e) => setForm({ ...form, endTime: e.target.value })} required />
          </div>
          <div>
            <label className="label">Penalty (min)</label>
            <input className="input" type="number" value={form.penaltyMinutes}
              onChange={(e) => setForm({ ...form, penaltyMinutes: Number(e.target.value) })} />
          </div>
        </div>
        <label className="flex items-center gap-2 text-sm text-slate-300">
          <input type="checkbox" checked={form.published}
            onChange={(e) => setForm({ ...form, published: e.target.checked })} /> Published
        </label>
        <button className="btn-primary">Create contest</button>
      </form>

      {loading ? <Loader /> : (
        <div className="overflow-x-auto rounded-xl border border-slate-800">
          <table className="min-w-full divide-y divide-slate-800">
            <thead className="bg-slate-900/60 text-left text-xs uppercase tracking-wide text-slate-400">
              <tr>
                <th className="table-cell">Title</th>
                <th className="table-cell">Window</th>
                <th className="table-cell">Status</th>
                <th className="table-cell text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {contests.map((c) => (
                <tr key={c.id} className="hover:bg-slate-900/40">
                  <td className="table-cell font-medium text-white">{c.title}</td>
                  <td className="table-cell text-xs text-slate-400">{formatDate(c.startTime)} → {formatDate(c.endTime)}</td>
                  <td className="table-cell text-slate-300">{c.status}</td>
                  <td className="table-cell">
                    <div className="flex justify-end gap-2">
                      <button className="btn-ghost" onClick={() => contestApi.get(c.slug).then(setManage)}>Problems</button>
                      <button className="btn-danger" onClick={() => remove(c)}>Delete</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {manage && <ContestProblemManager contest={manage} onClose={() => setManage(null)} />}
    </div>
  );
}

function ContestProblemManager({ contest, onClose }: { contest: ContestDetail; onClose: () => void }) {
  const [detail, setDetail] = useState<ContestDetail>(contest);
  const [error, setError] = useState("");
  const [form, setForm] = useState({ problemId: "", label: "", points: 100 });

  const reload = useCallback(async () => {
    try { setDetail(await contestApi.get(contest.slug)); } catch (e) { setError(apiError(e)); }
  }, [contest.slug]);

  const add = async () => {
    setError("");
    try {
      await adminApi.addContestProblem(contest.id, {
        problemId: Number(form.problemId), label: form.label, points: Number(form.points),
      });
      setForm({ problemId: "", label: "", points: 100 });
      await reload();
    } catch (e) { setError(apiError(e)); }
  };

  const remove = async (problemId: number) => {
    try { await adminApi.removeContestProblem(contest.id, problemId); await reload(); }
    catch (e) { setError(apiError(e)); }
  };

  return (
    <div className="fixed inset-0 z-30 flex items-start justify-center overflow-y-auto bg-black/60 p-4">
      <div className="card w-full max-w-2xl space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-semibold text-white">Problems · {detail.title}</h2>
          <button className="btn-ghost" onClick={onClose}>Close</button>
        </div>
        {error && <p className="rounded-lg bg-red-500/10 px-3 py-2 text-sm text-red-400">{error}</p>}

        <div className="grid gap-2 sm:grid-cols-4">
          <input className="input" placeholder="Problem ID" value={form.problemId}
            onChange={(e) => setForm({ ...form, problemId: e.target.value })} />
          <input className="input" placeholder="Label (A)" value={form.label}
            onChange={(e) => setForm({ ...form, label: e.target.value })} />
          <input className="input" type="number" placeholder="Points" value={form.points}
            onChange={(e) => setForm({ ...form, points: Number(e.target.value) })} />
          <button className="btn-primary" onClick={add}>Add</button>
        </div>

        <div className="divide-y divide-slate-800">
          {detail.problems.map((p) => (
            <div key={p.problemId} className="flex items-center justify-between py-2 text-sm">
              <span className="text-slate-300">
                <span className="font-mono text-white">{p.label}</span> · {p.title} · {p.points} pts
              </span>
              <button className="btn-danger" onClick={() => remove(p.problemId)}>Remove</button>
            </div>
          ))}
          {detail.problems.length === 0 && <p className="py-2 text-sm text-slate-400">No problems added.</p>}
        </div>
      </div>
    </div>
  );
}
