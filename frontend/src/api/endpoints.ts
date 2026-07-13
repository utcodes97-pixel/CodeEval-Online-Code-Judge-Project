import { api } from "./client";
import type {
  ApiResponse, AuthResponse, PagedResponse, ProblemSummary, ProblemDetail, Tag,
  Language, Submission, SubmissionDetail, UserProfile, UserStats, ContestSummary,
  ContestDetail, LeaderboardRow, DashboardData, AdminUser, PlatformStats, TestCase,
} from "../types";

const unwrap = <T>(p: Promise<{ data: ApiResponse<T> }>) => p.then((r) => r.data.data);

// ---- Auth ----
export const authApi = {
  signup: (body: { username: string; email: string; password: string; fullName?: string }) =>
    unwrap<AuthResponse>(api.post("/auth/signup", body)),
  login: (body: { usernameOrEmail: string; password: string }) =>
    unwrap<AuthResponse>(api.post("/auth/login", body)),
  refresh: (refreshToken: string) =>
    unwrap<AuthResponse>(api.post("/auth/refresh", { refreshToken })),
  logout: (refreshToken: string) => api.post("/auth/logout", { refreshToken }),
  forgotPassword: (email: string) =>
    unwrap<{ resetToken?: string }>(api.post("/auth/forgot-password", { email })),
  resetPassword: (token: string, newPassword: string) =>
    api.post("/auth/reset-password", { token, newPassword }),
};

// ---- Users ----
export const userApi = {
  me: () => unwrap<UserProfile>(api.get("/users/me")),
  updateProfile: (body: Partial<UserProfile>) => unwrap<UserProfile>(api.put("/users/me", body)),
  changePassword: (currentPassword: string, newPassword: string) =>
    api.post("/users/me/change-password", { currentPassword, newPassword }),
  myStats: () => unwrap<UserStats>(api.get("/users/me/stats")),
  publicProfile: (username: string) => unwrap<UserProfile>(api.get(`/users/${username}`)),
};

// ---- Problems ----
export const problemApi = {
  list: (params: Record<string, string | number | undefined>) =>
    unwrap<PagedResponse<ProblemSummary>>(api.get("/problems", { params })),
  get: (slug: string) => unwrap<ProblemDetail>(api.get(`/problems/${slug}`)),
  tags: () => unwrap<Tag[]>(api.get("/problems/tags/all")),
};

// ---- Languages ----
export const languageApi = {
  list: () => unwrap<Language[]>(api.get("/languages")),
};

// ---- Submissions ----
export const submissionApi = {
  submit: (body: { problemId: number; languageId: number; contestId?: number; sourceCode: string }) =>
    unwrap<Submission>(api.post("/submissions", body)),
  status: (id: number) => unwrap<Submission>(api.get(`/submissions/${id}/status`)),
  detail: (id: number) => unwrap<SubmissionDetail>(api.get(`/submissions/${id}`)),
  mine: (params: Record<string, string | number | undefined>) =>
    unwrap<PagedResponse<Submission>>(api.get("/submissions/me", { params })),
  byProblem: (problemId: number, params: Record<string, string | number | undefined>) =>
    unwrap<PagedResponse<Submission>>(api.get(`/submissions/problem/${problemId}`, { params })),
};

// ---- Contests ----
export const contestApi = {
  list: (params: Record<string, string | number | undefined>) =>
    unwrap<PagedResponse<ContestSummary>>(api.get("/contests", { params })),
  get: (slug: string) => unwrap<ContestDetail>(api.get(`/contests/${slug}`)),
  register: (id: number) => api.post(`/contests/${id}/register`),
};

// ---- Leaderboard ----
export const leaderboardApi = {
  contest: (contestId: number, params: Record<string, string | number | undefined>) =>
    unwrap<PagedResponse<LeaderboardRow>>(api.get(`/leaderboard/contest/${contestId}`, { params })),
};

// ---- Dashboard ----
export const dashboardApi = {
  get: () => unwrap<DashboardData>(api.get("/dashboard")),
};

// ---- Admin ----
export const adminApi = {
  listUsers: (params: Record<string, string | number | undefined>) =>
    unwrap<PagedResponse<AdminUser>>(api.get("/admin/users", { params })),
  updateRole: (id: number, role: string) =>
    unwrap<AdminUser>(api.put(`/admin/users/${id}/role`, { role })),
  setEnabled: (id: number, enabled: boolean) =>
    unwrap<AdminUser>(api.patch(`/admin/users/${id}/enabled`, null, { params: { enabled } })),
  deleteUser: (id: number) => api.delete(`/admin/users/${id}`),
  stats: () => unwrap<PlatformStats>(api.get("/admin/analytics")),

  createProblem: (body: unknown) => unwrap<ProblemDetail>(api.post("/admin/problems", body)),
  updateProblem: (id: number, body: unknown) => unwrap<ProblemDetail>(api.put(`/admin/problems/${id}`, body)),
  deleteProblem: (id: number) => api.delete(`/admin/problems/${id}`),
  listTestCases: (id: number) => unwrap<TestCase[]>(api.get(`/admin/problems/${id}/test-cases`)),
  addTestCase: (id: number, body: TestCase) =>
    unwrap<TestCase>(api.post(`/admin/problems/${id}/test-cases`, body)),
  deleteTestCase: (id: number, tcId: number) =>
    api.delete(`/admin/problems/${id}/test-cases/${tcId}`),
  uploadTestCases: (id: number, file: File, replaceExisting: boolean) => {
    const form = new FormData();
    form.append("file", file);
    return api.post(`/admin/problems/${id}/test-cases/upload`, form, {
      params: { replaceExisting },
      headers: { "Content-Type": "multipart/form-data" },
    });
  },

  createContest: (body: unknown) => unwrap<ContestDetail>(api.post("/admin/contests", body)),
  updateContest: (id: number, body: unknown) => unwrap<ContestDetail>(api.put(`/admin/contests/${id}`, body)),
  deleteContest: (id: number) => api.delete(`/admin/contests/${id}`),
  addContestProblem: (id: number, body: { problemId: number; label: string; points: number }) =>
    api.post(`/admin/contests/${id}/problems`, body),
  removeContestProblem: (id: number, problemId: number) =>
    api.delete(`/admin/contests/${id}/problems/${problemId}`),
};
