import { useCallback, useEffect, useState } from "react";
import { adminApi } from "../../api/endpoints";
import type { AdminUser } from "../../types";
import Loader from "../../components/Loader";
import Pagination from "../../components/Pagination";
import { formatDateOnly } from "../../utils/format";
import { apiError } from "../../api/client";

export default function AdminUsers() {
  const [users, setUsers] = useState<AdminUser[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const res = await adminApi.listUsers({ search: search || undefined, page, size: 20 });
      setUsers(res.content);
      setTotalPages(res.totalPages);
    } catch (e) {
      setError(apiError(e));
    } finally {
      setLoading(false);
    }
  }, [search, page]);

  useEffect(() => { load(); }, [load]);

  const toggleRole = async (u: AdminUser) => {
    try {
      await adminApi.updateRole(u.id, u.role === "ADMIN" ? "USER" : "ADMIN");
      await load();
    } catch (e) { setError(apiError(e)); }
  };

  const toggleEnabled = async (u: AdminUser) => {
    try {
      await adminApi.setEnabled(u.id, !u.enabled);
      await load();
    } catch (e) { setError(apiError(e)); }
  };

  const remove = async (u: AdminUser) => {
    if (!confirm(`Delete user ${u.username}?`)) return;
    try {
      await adminApi.deleteUser(u.id);
      await load();
    } catch (e) { setError(apiError(e)); }
  };

  return (
    <div className="space-y-4">
      <input className="input max-w-sm" placeholder="Search users..." value={search}
        onChange={(e) => { setPage(0); setSearch(e.target.value); }} />
      {error && <p className="rounded-lg bg-red-500/10 px-3 py-2 text-sm text-red-400">{error}</p>}
      {loading ? <Loader /> : (
        <div className="overflow-x-auto rounded-xl border border-slate-800">
          <table className="min-w-full divide-y divide-slate-800">
            <thead className="bg-slate-900/60 text-left text-xs uppercase tracking-wide text-slate-400">
              <tr>
                <th className="table-cell">User</th>
                <th className="table-cell">Email</th>
                <th className="table-cell">Role</th>
                <th className="table-cell">Status</th>
                <th className="table-cell">Joined</th>
                <th className="table-cell text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {users.map((u) => (
                <tr key={u.id} className="hover:bg-slate-900/40">
                  <td className="table-cell font-medium text-white">{u.username}</td>
                  <td className="table-cell text-slate-300">{u.email}</td>
                  <td className="table-cell">
                    <span className={`badge ${u.role === "ADMIN" ? "bg-brand-500/15 text-brand-300" : "bg-slate-800 text-slate-300"}`}>
                      {u.role}
                    </span>
                  </td>
                  <td className="table-cell">
                    <span className={`badge ${u.enabled ? "bg-emerald-500/15 text-emerald-400" : "bg-red-500/15 text-red-400"}`}>
                      {u.enabled ? "Active" : "Disabled"}
                    </span>
                  </td>
                  <td className="table-cell text-slate-400">{formatDateOnly(u.createdAt)}</td>
                  <td className="table-cell">
                    <div className="flex justify-end gap-2">
                      <button className="btn-ghost" onClick={() => toggleRole(u)}>
                        {u.role === "ADMIN" ? "Demote" : "Promote"}
                      </button>
                      <button className="btn-ghost" onClick={() => toggleEnabled(u)}>
                        {u.enabled ? "Disable" : "Enable"}
                      </button>
                      <button className="btn-danger" onClick={() => remove(u)}>Delete</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <Pagination page={page} totalPages={totalPages} onChange={setPage} />
    </div>
  );
}
