import { useState } from "react";
import AdminOverview from "./AdminOverview";
import AdminUsers from "./AdminUsers";
import AdminProblems from "./AdminProblems";
import AdminContests from "./AdminContests";

type TabKey = "overview" | "users" | "problems" | "contests";

const tabs: { key: TabKey; label: string }[] = [
  { key: "overview", label: "Overview" },
  { key: "users", label: "Users" },
  { key: "problems", label: "Problems" },
  { key: "contests", label: "Contests" },
];

export default function AdminDashboard() {
  const [tab, setTab] = useState<TabKey>("overview");
  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-bold text-white">Admin</h1>
      <div className="flex gap-1 rounded-xl border border-slate-800 bg-slate-900/60 p-1">
        {tabs.map((t) => (
          <button
            key={t.key}
            onClick={() => setTab(t.key)}
            className={`flex-1 rounded-lg px-3 py-2 text-sm font-medium transition-colors ${
              tab === t.key ? "bg-brand-600 text-white" : "text-slate-300 hover:bg-slate-800"
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>
      {tab === "overview" && <AdminOverview />}
      {tab === "users" && <AdminUsers />}
      {tab === "problems" && <AdminProblems />}
      {tab === "contests" && <AdminContests />}
    </div>
  );
}
