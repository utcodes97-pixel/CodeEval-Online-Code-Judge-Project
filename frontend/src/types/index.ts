// ---- API envelopes ----
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

// ---- Auth / User ----
export type Role = "USER" | "ADMIN";

export interface UserSummary {
  id: number;
  username: string;
  email: string;
  role: Role;
  rating: number;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInMs: number;
  user: UserSummary;
}

export interface UserProfile {
  id: number;
  username: string;
  email: string;
  fullName?: string;
  bio?: string;
  country?: string;
  avatarUrl?: string;
  role: Role;
  rating: number;
  maxRating: number;
  rank: number;
  problemsSolved: number;
  createdAt: string;
}

export interface UserStats {
  totalSubmissions: number;
  acceptedSubmissions: number;
  problemsSolved: number;
  acceptanceRate: number;
  solvedByDifficulty: Record<string, number>;
  submissionsByVerdict: Record<string, number>;
}

// ---- Problems ----
export type Difficulty = "EASY" | "MEDIUM" | "HARD";

export interface ProblemSummary {
  id: number;
  slug: string;
  title: string;
  difficulty: Difficulty;
  tags: string[];
  totalSubmissions: number;
  acceptedSubmissions: number;
  acceptanceRate: number;
  published: boolean;
}

export interface Sample {
  ordering?: number;
  input: string;
  output: string;
  explanation?: string;
}

export interface ProblemDetail {
  id: number;
  slug: string;
  title: string;
  statement: string;
  inputFormat?: string;
  outputFormat?: string;
  constraints?: string;
  explanation?: string;
  difficulty: Difficulty;
  timeLimitMs: number;
  memoryLimitMb: number;
  tags: string[];
  samples: Sample[];
  totalSubmissions: number;
  acceptedSubmissions: number;
  acceptanceRate: number;
  published: boolean;
}

export interface TestCase {
  id?: number;
  ordering?: number;
  input: string;
  expectedOutput: string;
  points?: number;
  isSample?: boolean;
}

export interface Tag {
  id: number;
  name: string;
  slug: string;
}

// ---- Languages ----
export interface Language {
  id: number;
  name: string;
  code: string;
  enabled: boolean;
}

// ---- Submissions ----
export type Verdict =
  | "PENDING" | "JUDGING" | "ACCEPTED" | "WRONG_ANSWER" | "COMPILATION_ERROR"
  | "RUNTIME_ERROR" | "TIME_LIMIT_EXCEEDED" | "MEMORY_LIMIT_EXCEEDED"
  | "OUTPUT_LIMIT_EXCEEDED" | "INTERNAL_ERROR";

export interface Submission {
  id: number;
  problemId: number;
  problemTitle?: string;
  problemSlug?: string;
  contestId?: number;
  username: string;
  language?: string;
  verdict: Verdict;
  score: number;
  timeUsedMs?: number;
  memoryUsedKb?: number;
  passedTests?: number;
  totalTests?: number;
  failedTestIndex?: number;
  compileOutput?: string;
  errorMessage?: string;
  createdAt: string;
  judgedAt?: string;
}

export interface SubmissionDetail {
  submission: Submission;
  sourceCode: string;
}

// ---- Contests ----
export type ContestStatus = "UPCOMING" | "RUNNING" | "FINISHED";

export interface ContestSummary {
  id: number;
  slug: string;
  title: string;
  description?: string;
  startTime: string;
  endTime: string;
  status: ContestStatus;
  participantCount: number;
  problemCount: number;
  published: boolean;
}

export interface ContestProblem {
  problemId: number;
  slug: string;
  title: string;
  difficulty: Difficulty;
  label: string;
  points: number;
  ordering: number;
}

export interface ContestDetail {
  id: number;
  slug: string;
  title: string;
  description?: string;
  startTime: string;
  endTime: string;
  penaltyMinutes: number;
  status: ContestStatus;
  participantCount: number;
  published: boolean;
  registered: boolean;
  problems: ContestProblem[];
}

export interface LeaderboardRow {
  rank: number;
  userId: number;
  username: string;
  problemsSolved: number;
  totalScore: number;
  penaltyMinutes: number;
  lastAcceptedAt?: string;
}

// ---- Dashboard ----
export interface DashboardData {
  problemsSolved: number;
  totalSubmissions: number;
  acceptedSubmissions: number;
  accuracy: number;
  currentRating: number;
  maxRating: number;
  solvedByDifficulty: Record<string, number>;
  submissionActivity: { date: string; count: number }[];
  recentActivity: Submission[];
}

// ---- Admin ----
export interface AdminUser {
  id: number;
  username: string;
  email: string;
  fullName?: string;
  role: Role;
  rating: number;
  enabled: boolean;
  emailVerified: boolean;
  createdAt: string;
}

export interface PlatformStats {
  totalUsers: number;
  totalProblems: number;
  publishedProblems: number;
  totalContests: number;
  totalSubmissions: number;
  acceptedSubmissions: number;
  overallAcceptanceRate: number;
  submissionsByVerdict: Record<string, number>;
}
