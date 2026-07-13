import { FormEvent, useCallback, useEffect, useState } from "react";
import { problemApi, adminApi } from "../../api/endpoints";
import type { ProblemSummary, ProblemDetail, TestCase } from "../../types";
import Loader from "../../components/Loader";
import { DifficultyBadge } from "../../components/Badge";
import { apiError } from "../../api/client";

const EMPTY_FORM = {
  title: "", difficulty: "EASY", statement: "", inputFormat: "", outputFormat: "",
  constraints: "", explanation: "", timeLimitMs: 2000, memoryLimitMb: 256,
  tags: "", published: true,
};

export default function AdminProblems() {
  const [problems, setProblems] = useState<ProblemSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [msg, setMsg] = useState("");
  const [form, setForm] = useState({ ...EMPTY_FORM });
  const [editingId, setEditingId] = useState<number | null>(null);
  const [manage, setManage] = useState<ProblemDetail | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const res = await problemApi.list({ page: 0, size: 100 });
      setProblems(res.content);
    } catch (e) {
      setError(apiError(e));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  const buildPayload = () => ({
    title: form.title,
    statement: form.statement,
    inputFormat: form.inputFormat || undefined,
    outputFormat: form.outputFormat || undefined,
    constraints: form.constraints || undefined,
    explanation: form.explanation || undefined,
    difficulty: form.difficulty,
    timeLimitMs: Number(form.timeLimitMs),
    memoryLimitMb: Number(form.memoryLimitMb),
    tags: form.tags ? form.tags.split(",").map((t) => t.trim()).filter(Boolean) : [],
    published: form.published,
  });

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    setError(""); setMsg("");
    try {
      if (editingId) {
        await adminApi.updateProblem(editingId, buildPayload());
        setMsg("Problem updated.");
      } else {
        await adminApi.createProblem(buildPayload());
        setMsg("Problem created.");
      }
      setForm({ ...EMPTY_FORM });
      setEditingId(null);
      await load();
    } catch (e2) {
      setError(apiError(e2));
    }
  };

  const startEdit = async (p: ProblemSummary) => {
    const detail = await problemApi.get(p.slug);
    setEditingId(detail.id);
    setForm({
      title: detail.title, difficulty: detail.difficulty, statement: detail.statement,
      inputFormat: detail.inputFormat ?? "", outputFormat: detail.outputFormat ?? "",
      constraints: detail.constraints ?? "", explanation: detail.explanation ?? "",
      timeLimitMs: detail.timeLimitMs, memoryLimitMb: detail.memoryLimitMb,
      tags: detail.tags.join(", "), published: detail.published,
    });
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const remove = async (p: ProblemSummary) => {
    if (!confirm(`Delete problem "${p.title}"?`)) return;
    try {
      await adminApi.deleteProblem(p.id);
      await load();
    } catch (e) { setError(apiError(e)); }
  };

  return (
    <div className="space-y-5">
      {error && <p className="rounded-lg bg-red-500/10 px-3 py-2 text-sm text-red-400">{error}</p>}
      {msg && <p className="rounded-lg bg-emerald-500/10 px-3 py-2 text-sm text-emerald-400">{msg}</p>}

      <form className="card space-y-3" onSubmit={submit}>
        <h2 className="text-lg font-semibold text-white">{editingId ? "Edit problem" : "Create problem"}</h2>
        <div className="grid gap-3 sm:grid-cols-2">
          <input className="input" placeholder="Title" value={form.title}
            onChange={(e) => setForm({ ...form, title: e.target.value })} required />
          <select className="input" value={form.difficulty}
            onChange={(e) => setForm({ ...form, difficulty: e.target.value })}>
            <option value="EASY">Easy</option>
            <option value="MEDIUM">Medium</option>
            <option value="HARD">Hard</option>
          </select>
        </div>
        <textarea className="input" rows={4} placeholder="Statement" value={form.statement}
          onChange={(e) => setForm({ ...form, statement: e.target.value })} required />
        <div className="grid gap-3 sm:grid-cols-2">
          <textarea className="input" rows={2} placeholder="Input format" value={form.inputFormat}
            onChange={(e) => setForm({ ...form, inputFormat: e.target.value })} />
          <textarea className="input" rows={2} placeholder="Output format" value={form.outputFormat}
            onChange={(e) => setForm({ ...form, outputFormat: e.target.value })} />
        </div>
        <textarea className="input" rows={2} placeholder="Constraints" value={form.constraints}
          onChange={(e) => setForm({ ...form, constraints: e.target.value })} />
        <div className="grid gap-3 sm:grid-cols-3">
          <input className="input" type="number" placeholder="Time limit (ms)" value={form.timeLimitMs}
            onChange={(e) => setForm({ ...form, timeLimitMs: Number(e.target.value) })} />
          <input className="input" type="number" placeholder="Memory limit (MB)" value={form.memoryLimitMb}
            onChange={(e) => setForm({ ...form, memoryLimitMb: Number(e.target.value) })} />
          <input className="input" placeholder="Tags (comma separated)" value={form.tags}
            onChange={(e) => setForm({ ...form, tags: e.target.value })} />
        </div>
        <label className="flex items-center gap-2 text-sm text-slate-300">
          <input type="checkbox" checked={form.published}
            onChange={(e) => setForm({ ...form, published: e.target.checked })} />
          Published
        </label>
        <div className="flex gap-2">
          <button className="btn-primary">{editingId ? "Save changes" : "Create problem"}</button>
          {editingId && (
            <button type="button" className="btn-ghost"
              onClick={() => { setEditingId(null); setForm({ ...EMPTY_FORM }); }}>Cancel</button>
          )}
        </div>
      </form>

      {loading ? <Loader /> : (
        <div className="overflow-x-auto rounded-xl border border-slate-800">
          <table className="min-w-full divide-y divide-slate-800">
            <thead className="bg-slate-900/60 text-left text-xs uppercase tracking-wide text-slate-400">
              <tr>
                <th className="table-cell">Title</th>
                <th className="table-cell">Difficulty</th>
                <th className="table-cell">Status</th>
                <th className="table-cell text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {problems.map((p) => (
                <tr key={p.id} className="hover:bg-slate-900/40">
                  <td className="table-cell font-medium text-white">{p.title}</td>
                  <td className="table-cell"><DifficultyBadge difficulty={p.difficulty} /></td>
                  <td className="table-cell">
                    <span className={`badge ${p.published ? "bg-emerald-500/15 text-emerald-400" : "bg-slate-700 text-slate-300"}`}>
                      {p.published ? "Published" : "Draft"}
                    </span>
                  </td>
                  <td className="table-cell">
                    <div className="flex justify-end gap-2">
                      <button className="btn-ghost" onClick={() => startEdit(p)}>Edit</button>
                      <button className="btn-ghost" onClick={() => problemApi.get(p.slug).then(setManage)}>
                        Test cases
                      </button>
                      <button className="btn-danger" onClick={() => remove(p)}>Delete</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {manage && <TestCaseManager problem={manage} onClose={() => setManage(null)} />}
    </div>
  );
}

function TestCaseManager({ problem, onClose }: { problem: ProblemDetail; onClose: () => void }) {
  const [cases, setCases] = useState<TestCase[]>([]);
  const [error, setError] = useState("");
  const [nc, setNc] = useState<TestCase>({ input: "", expectedOutput: "", points: 0, isSample: false });
  const [file, setFile] = useState<File | null>(null);
  const [replace, setReplace] = useState(false);

  const load = useCallback(async () => {
    try { setCases(await adminApi.listTestCases(problem.id)); }
    catch (e) { setError(apiError(e)); }
  }, [problem.id]);

  useEffect(() => { load(); }, [load]);

  const add = async () => {
    try { await adminApi.addTestCase(problem.id, nc); setNc({ input: "", expectedOutput: "", points: 0, isSample: false }); await load(); }
    catch (e) { setError(apiError(e)); }
  };
  const del = async (id?: number) => {
    if (!id) return;
    try { await adminApi.deleteTestCase(problem.id, id); await load(); } catch (e) { setError(apiError(e)); }
  };
  const upload = async () => {
    if (!file) return;
    try { await adminApi.uploadTestCases(problem.id, file, replace); setFile(null); await load(); }
    catch (e) { setError(apiError(e)); }
  };

  return (
    <div className="fixed inset-0 z-30 flex items-start justify-center overflow-y-auto bg-black/60 p-4">
      <div className="card w-full max-w-3xl space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-semibold text-white">Test cases · {problem.title}</h2>
          <button className="btn-ghost" onClick={onClose}>Close</button>
        </div>
        {error && <p className="rounded-lg bg-red-500/10 px-3 py-2 text-sm text-red-400">{error}</p>}

        <div className="rounded-lg border border-slate-800 p-3">
          <h3 className="mb-2 text-sm font-semibold text-white">Bulk upload</h3>
          <p className="mb-2 text-xs text-slate-500">
            Format: cases separated by a line <code>---</code>, input and expected output separated by <code>===</code>.
          </p>
          <input type="file" onChange={(e) => setFile(e.target.files?.[0] ?? null)} className="text-sm text-slate-300" />
          <label className="ml-3 text-sm text-slate-300">
            <input type="checkbox" checked={replace} onChange={(e) => setReplace(e.target.checked)} /> Replace existing
          </label>
          <button className="btn-secondary ml-3" onClick={upload} disabled={!file}>Upload</button>
        </div>

        <div className="rounded-lg border border-slate-800 p-3">
          <h3 className="mb-2 text-sm font-semibold text-white">Add single test case</h3>
          <div className="grid gap-2 sm:grid-cols-2">
            <textarea className="input" rows={3} placeholder="Input" value={nc.input}
              onChange={(e) => setNc({ ...nc, input: e.target.value })} />
            <textarea className="input" rows={3} placeholder="Expected output" value={nc.expectedOutput}
              onChange={(e) => setNc({ ...nc, expectedOutput: e.target.value })} />
          </div>
          <button className="btn-primary mt-2" onClick={add}>Add</button>
        </div>

        <div className="max-h-64 overflow-y-auto rounded-lg border border-slate-800">
          <table className="min-w-full divide-y divide-slate-800 text-sm">
            <thead className="bg-slate-900/60 text-left text-xs uppercase text-slate-400">
              <tr><th className="table-cell">#</th><th className="table-cell">Input</th><th className="table-cell">Output</th><th className="table-cell"></th></tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {cases.map((c, i) => (
                <tr key={c.id}>
                  <td className="table-cell text-slate-400">{i + 1}</td>
                  <td className="table-cell font-mono text-xs text-slate-300">{c.input.slice(0, 40)}</td>
                  <td className="table-cell font-mono text-xs text-slate-300">{c.expectedOutput.slice(0, 40)}</td>
                  <td className="table-cell text-right"><button className="btn-danger" onClick={() => del(c.id)}>Delete</button></td>
                </tr>
              ))}
              {cases.length === 0 && <tr><td className="table-cell text-slate-400" colSpan={4}>No test cases yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
