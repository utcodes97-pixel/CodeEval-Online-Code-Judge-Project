import { useCallback, useEffect, useRef, useState } from "react";
import { Link, useParams, useSearchParams } from "react-router-dom";
import { problemApi, languageApi, submissionApi } from "../api/endpoints";
import type { ProblemDetail as Problem, Language, Submission } from "../types";
import { DifficultyBadge, VerdictBadge } from "../components/Badge";
import CodeEditor from "../components/CodeEditor";
import Loader from "../components/Loader";
import { apiError } from "../api/client";
import { useAuth } from "../context/AuthContext";
import { STARTER_CODE, draftKey } from "../utils/templates";
import { friendlyMemory, friendlyTime } from "../utils/format";

const POLL_MS = 1500;
const MAX_POLLS = 40;

export default function ProblemDetail() {
  const { slug } = useParams<{ slug: string }>();
  const [searchParams] = useSearchParams();
  const contestId = searchParams.get("contestId");
  const { isAuthenticated } = useAuth();

  const [problem, setProblem] = useState<Problem | null>(null);
  const [languages, setLanguages] = useState<Language[]>([]);
  const [langCode, setLangCode] = useState("cpp");
  const [code, setCode] = useState(STARTER_CODE.cpp);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState<Submission | null>(null);
  const pollRef = useRef<number | null>(null);

  useEffect(() => {
    (async () => {
      try {
        const [p, langs] = await Promise.all([problemApi.get(slug!), languageApi.list()]);
        setProblem(p);
        setLanguages(langs);
      } catch (err) {
        setError(apiError(err));
      } finally {
        setLoading(false);
      }
    })();
    return () => { if (pollRef.current) window.clearInterval(pollRef.current); };
  }, [slug]);

  // Load saved draft (or starter) whenever the language or problem changes.
  useEffect(() => {
    if (!problem) return;
    const saved = localStorage.getItem(draftKey(problem.id, langCode));
    setCode(saved ?? STARTER_CODE[langCode] ?? "");
  }, [problem, langCode]);

  // Auto-save draft.
  const onCodeChange = useCallback((value: string) => {
    setCode(value);
    if (problem) localStorage.setItem(draftKey(problem.id, langCode), value);
  }, [problem, langCode]);

  const currentLanguage = languages.find((l) => l.code === langCode);

  const poll = useCallback((submissionId: number) => {
    let count = 0;
    if (pollRef.current) window.clearInterval(pollRef.current);
    pollRef.current = window.setInterval(async () => {
      count += 1;
      try {
        const s = await submissionApi.status(submissionId);
        setResult(s);
        if ((s.verdict !== "PENDING" && s.verdict !== "JUDGING") || count >= MAX_POLLS) {
          if (pollRef.current) window.clearInterval(pollRef.current);
        }
      } catch {
        if (pollRef.current) window.clearInterval(pollRef.current);
      }
    }, POLL_MS);
  }, []);

  const onSubmit = async () => {
    if (!problem || !currentLanguage) return;
    setSubmitting(true);
    setError("");
    setResult(null);
    try {
      const sub = await submissionApi.submit({
        problemId: problem.id,
        languageId: currentLanguage.id,
        contestId: contestId ? Number(contestId) : undefined,
        sourceCode: code,
      });
      setResult(sub);
      poll(sub.id);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <Loader />;
  if (!problem) return <p className="text-red-400">{error || "Problem not found."}</p>;

  return (
    <div className="grid gap-6 lg:grid-cols-2">
      {/* ---- Statement ---- */}
      <div className="space-y-4">
        <div className="flex items-center gap-3">
          <h1 className="text-2xl font-bold text-white">{problem.title}</h1>
          <DifficultyBadge difficulty={problem.difficulty} />
        </div>
        <div className="flex flex-wrap gap-1">
          {problem.tags.map((t) => <span key={t} className="badge bg-slate-800 text-slate-300">{t}</span>)}
        </div>
        <div className="text-xs text-slate-400">
          Time limit: {problem.timeLimitMs} ms · Memory limit: {problem.memoryLimitMb} MB · Acceptance: {problem.acceptanceRate.toFixed(1)}%
        </div>

        <Section title="Statement" body={problem.statement} />
        {problem.inputFormat && <Section title="Input Format" body={problem.inputFormat} />}
        {problem.outputFormat && <Section title="Output Format" body={problem.outputFormat} />}
        {problem.constraints && <Section title="Constraints" body={problem.constraints} />}

        {problem.samples.map((s, i) => (
          <div key={i} className="card">
            <h3 className="mb-2 text-sm font-semibold text-white">Example {i + 1}</h3>
            <div className="grid gap-3 sm:grid-cols-2">
              <div>
                <p className="mb-1 text-xs uppercase text-slate-500">Input</p>
                <pre className="whitespace-pre-wrap rounded bg-slate-950 p-3 font-mono text-xs text-slate-200">{s.input}</pre>
              </div>
              <div>
                <p className="mb-1 text-xs uppercase text-slate-500">Output</p>
                <pre className="whitespace-pre-wrap rounded bg-slate-950 p-3 font-mono text-xs text-slate-200">{s.output}</pre>
              </div>
            </div>
            {s.explanation && <p className="mt-2 text-sm text-slate-400">{s.explanation}</p>}
          </div>
        ))}
        {problem.explanation && <Section title="Explanation" body={problem.explanation} />}
      </div>

      {/* ---- Editor ---- */}
      <div className="space-y-3">
        <div className="flex items-center justify-between">
          <select className="input max-w-[180px]" value={langCode} onChange={(e) => setLangCode(e.target.value)}>
            {languages.map((l) => <option key={l.id} value={l.code}>{l.name}</option>)}
          </select>
          <div className="flex gap-2">
            <button className="btn-ghost" onClick={() => onCodeChange(STARTER_CODE[langCode] ?? "")}>
              Reset
            </button>
            {isAuthenticated ? (
              <button className="btn-primary" onClick={onSubmit} disabled={submitting}>
                {submitting ? "Submitting..." : "Submit"}
              </button>
            ) : (
              <Link to="/login" className="btn-primary">Login to submit</Link>
            )}
          </div>
        </div>

        <CodeEditor value={code} language={langCode} onChange={onCodeChange} />

        {error && <p className="rounded-lg bg-red-500/10 px-3 py-2 text-sm text-red-400">{error}</p>}

        {result && (
          <div className="card space-y-2">
            <div className="flex items-center justify-between">
              <span className="text-sm text-slate-400">Verdict</span>
              <VerdictBadge verdict={result.verdict} />
            </div>
            <div className="grid grid-cols-3 gap-2 text-sm text-slate-300">
              <div>Tests: {result.passedTests ?? 0}/{result.totalTests ?? 0}</div>
              <div>Time: {friendlyTime(result.timeUsedMs)}</div>
              <div>Memory: {friendlyMemory(result.memoryUsedKb)}</div>
            </div>
            {result.compileOutput && (
              <pre className="whitespace-pre-wrap rounded bg-slate-950 p-3 font-mono text-xs text-red-300">{result.compileOutput}</pre>
            )}
            {result.errorMessage && (
              <pre className="whitespace-pre-wrap rounded bg-slate-950 p-3 font-mono text-xs text-red-300">{result.errorMessage}</pre>
            )}
            <Link to={`/submissions/${result.id}`} className="link text-sm">View submission detail →</Link>
          </div>
        )}
      </div>
    </div>
  );
}

function Section({ title, body }: { title: string; body: string }) {
  return (
    <div className="card">
      <h3 className="mb-2 text-sm font-semibold text-white">{title}</h3>
      <p className="whitespace-pre-wrap text-sm leading-relaxed text-slate-300">{body}</p>
    </div>
  );
}
