import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid,
} from "recharts";
import { dashboardApi } from "../api/endpoints";
import type { DashboardData } from "../types";
import Loader from "../components/Loader";
import { VerdictBadge } from "../components/Badge";
import { formatDate } from "../utils/format";
import { apiError } from "../api/client";

export default function Dashboard() {
  const [data, setData] = useState<DashboardData | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    dashboardApi.get().then(setData).catch((e) => setError(apiError(e))).finally(() => setLoading(false));
  }, []);

  if (loading) return <Loader />;
  if (!data) return <p className="text-red-400">{error || "Could not load dashboard."}</p>;

  const difficultyData = Object.entries(data.solvedByDifficulty).map(([k, v]) => ({ name: k, solved: v }));

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-white">Dashboard</h1>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <Stat label="Problems Solved" value={data.problemsSolved} />
        <Stat label="Total Submissions" value={data.totalSubmissions} />
        <Stat label="Accuracy" value={`${data.accuracy}%`} />
        <Stat label="Rating" value={`${data.currentRating} (max ${data.maxRating})`} />
      </div>

      <div className="grid gap-4 lg:grid-cols-2">
        <div className="card">
          <h3 className="mb-3 text-sm font-semibold text-white">Solved by difficulty</h3>
          <ResponsiveContainer width="100%" height={220}>
            <BarChart data={difficultyData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
              <XAxis dataKey="name" stroke="#94a3b8" fontSize={12} />
              <YAxis stroke="#94a3b8" fontSize={12} allowDecimals={false} />
              <Tooltip contentStyle={{ background: "#0f172a", border: "1px solid #1e293b", borderRadius: 8 }} />
              <Bar dataKey="solved" fill="#3b82f6" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>

        <div className="card">
          <h3 className="mb-3 text-sm font-semibold text-white">Submission activity (90 days)</h3>
          <ResponsiveContainer width="100%" height={220}>
            <BarChart data={data.submissionActivity}>
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
              <XAxis dataKey="date" stroke="#94a3b8" fontSize={10} hide />
              <YAxis stroke="#94a3b8" fontSize={12} allowDecimals={false} />
              <Tooltip contentStyle={{ background: "#0f172a", border: "1px solid #1e293b", borderRadius: 8 }} />
              <Bar dataKey="count" fill="#10b981" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

      <div className="card">
        <div className="mb-3 flex items-center justify-between">
          <h3 className="text-sm font-semibold text-white">Recent activity</h3>
          <Link to="/submissions" className="link text-sm">View all →</Link>
        </div>
        <div className="divide-y divide-slate-800">
          {data.recentActivity.length === 0 && <p className="py-3 text-sm text-slate-400">No activity yet.</p>}
          {data.recentActivity.map((s) => (
            <div key={s.id} className="flex items-center justify-between py-2 text-sm">
              <Link to={`/submissions/${s.id}`} className="text-brand-400 hover:underline">Submission #{s.id}</Link>
              <div className="flex items-center gap-3">
                <VerdictBadge verdict={s.verdict} />
                <span className="text-slate-500">{formatDate(s.createdAt)}</span>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

function Stat({ label, value }: { label: string; value: string | number }) {
  return (
    <div className="card">
      <p className="text-xs uppercase text-slate-500">{label}</p>
      <p className="mt-1 text-2xl font-bold text-white">{value}</p>
    </div>
  );
}
