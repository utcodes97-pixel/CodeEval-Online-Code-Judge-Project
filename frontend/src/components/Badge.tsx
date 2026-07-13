import type { Difficulty, Verdict } from "../types";
import { difficultyClass, verdictClass, verdictLabel } from "../utils/format";

export function DifficultyBadge({ difficulty }: { difficulty: Difficulty }) {
  return <span className={`badge ${difficultyClass(difficulty)}`}>{difficulty}</span>;
}

export function VerdictBadge({ verdict }: { verdict: Verdict }) {
  return <span className={`badge ${verdictClass(verdict)}`}>{verdictLabel(verdict)}</span>;
}
