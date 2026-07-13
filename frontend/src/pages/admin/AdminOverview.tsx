import { useEffect, useState } from "react";
import { adminApi } from "../../api/endpoints";
import type { PlatformStats } from "../../types";
import Loader from "../../components/Loader";
import { apiError } from "../../api/client";

export default function AdminOverview() {
  const [stats, setStats] = useState<PlatformStats | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    adminApi.stats().then(setStats).catch((e) => setError(apiError(e))).finally(() => setLoading(false));
  }, []);

  if (loading) return <Loader />;
  if (!stats) return <p className="text-red-400">{error}</p>;

  return (
    <div className="space-y-4">
      <div className="grid gap-4 sm:grid-cols-3 lg:grid-cols-6">
        <Stat label="Users" value={stats.totalUsers} />
        <Stat label="Problems" value={stats.totalProblems} />
        <Stat label="Published" value={stats.publishedProblems} />
        <Stat label="Contests" value={stats.totalContests} />
        <Stat label="Submissions" value={stats.totalSubmissions} />
        <Stat label="Acceptance" value={`${stats.overallAcceptanceRate}%`} />
      </div>
      <div className="card">
        <h3 className="mb-3 text-sm font-semibold text-white">Submissions by verdict</h3>
        <div className="grid gap-2 sm:grid-cols-2 lg:grid-cols-3">
          {Object.entries(stats.submissionsByVerdict).map(([k, v]) => (
            <div key={k} className="flex items-center justify-between rounded-lg bg-slate-900 px-3 py-2 text-sm">
              <span className="text-slate-400">{k.replace(/_/g, " ")}</span>
              <span className="font-semibold text-white">{v}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

function Stat({ label, value }: { label: string; value: string | number }) {
  return (
    <div className="card text-center">
      <p className="text-xs uppercase text-slate-500">{label}</p>
      <p className="mt-1 text-xl font-bold text-white">{value}</p>
    </div>
  );
}
