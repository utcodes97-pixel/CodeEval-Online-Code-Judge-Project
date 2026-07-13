import type { Difficulty, Verdict } from "../types";

export function formatDate(iso?: string): string {
  if (!iso) return "-";
  return new Date(iso).toLocaleString(undefined, {
    year: "numeric", month: "short", day: "numeric", hour: "2-digit", minute: "2-digit",
  });
}

export function formatDateOnly(iso?: string): string {
  if (!iso) return "-";
  return new Date(iso).toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" });
}

export function difficultyClass(d: Difficulty): string {
  switch (d) {
    case "EASY": return "bg-emerald-500/15 text-emerald-400";
    case "MEDIUM": return "bg-amber-500/15 text-amber-400";
    case "HARD": return "bg-red-500/15 text-red-400";
    default: return "bg-slate-500/15 text-slate-300";
  }
}

const ACCEPTED: Verdict[] = ["ACCEPTED"];
const PENDING: Verdict[] = ["PENDING", "JUDGING"];

export function verdictClass(v: Verdict): string {
  if (ACCEPTED.includes(v)) return "bg-emerald-500/15 text-emerald-400";
  if (PENDING.includes(v)) return "bg-slate-500/15 text-slate-300 animate-pulse";
  return "bg-red-500/15 text-red-400";
}

export function verdictLabel(v: Verdict): string {
  return v.replace(/_/g, " ");
}

export function friendlyTime(ms?: number): string {
  if (ms === undefined || ms === null) return "-";
  return `${ms} ms`;
}

export function friendlyMemory(kb?: number): string {
  if (kb === undefined || kb === null || kb === 0) return "-";
  return kb >= 1024 ? `${(kb / 1024).toFixed(1)} MB` : `${kb} KB`;
}
