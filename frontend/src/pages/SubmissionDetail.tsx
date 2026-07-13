import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { submissionApi } from "../api/endpoints";
import type { SubmissionDetail } from "../types";
import { VerdictBadge } from "../components/Badge";
import Loader from "../components/Loader";
import { apiError } from "../api/client";
import { formatDate, friendlyMemory, friendlyTime } from "../utils/format";

export default function SubmissionDetailPage() {
  const { id } = useParams<{ id: string }>();
  const [data, setData] = useState<SubmissionDetail | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    submissionApi.detail(Number(id))
      .then(setData)
      .catch((err) => setError(apiError(err)))
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) return <Loader />;
  if (!data) return <p className="text-red-400">{error || "Submission not found."}</p>;

  const s = data.submission;
  return (
    <div className="space-y-4">
      <div className="flex items-center gap-3">
        <h1 className="text-2xl font-bold text-white">Submission #{s.id}</h1>
        <VerdictBadge verdict={s.verdict} />
      </div>
      <div className="card grid grid-cols-2 gap-3 text-sm text-slate-300 sm:grid-cols-4">
        <Info label="Problem" value={
          s.problemSlug
            ? <Link to={`/problems/${s.problemSlug}`} className="link">{s.problemTitle}</Link>
            : String(s.problemId)} />
        <Info label="Language" value={s.language ?? "-"} />
        <Info label="Score" value={String(s.score)} />
        <Info label="Tests" value={`${s.passedTests ?? 0}/${s.totalTests ?? 0}`} />
        <Info label="Time" value={friendlyTime(s.timeUsedMs)} />
        <Info label="Memory" value={friendlyMemory(s.memoryUsedKb)} />
        <Info label="Submitted" value={formatDate(s.createdAt)} />
        <Info label="Judged" value={formatDate(s.judgedAt)} />
      </div>

      {s.compileOutput && (
        <div className="card">
          <h3 className="mb-2 text-sm font-semibold text-white">Compiler output</h3>
          <pre className="whitespace-pre-wrap rounded bg-slate-950 p-3 font-mono text-xs text-red-300">{s.compileOutput}</pre>
        </div>
      )}
      {s.errorMessage && (
        <div className="card">
          <h3 className="mb-2 text-sm font-semibold text-white">Error</h3>
          <pre className="whitespace-pre-wrap rounded bg-slate-950 p-3 font-mono text-xs text-red-300">{s.errorMessage}</pre>
        </div>
      )}

      <div className="card">
        <h3 className="mb-2 text-sm font-semibold text-white">Source code</h3>
        <pre className="overflow-x-auto whitespace-pre rounded bg-slate-950 p-3 font-mono text-xs text-slate-200">{data.sourceCode}</pre>
      </div>
    </div>
  );
}

function Info({ label, value }: { label: string; value: React.ReactNode }) {
  return (
    <div>
      <p className="text-xs uppercase text-slate-500">{label}</p>
      <p className="mt-0.5">{value}</p>
    </div>
  );
}
