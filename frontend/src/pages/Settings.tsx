import { FormEvent, useEffect, useState } from "react";
import { userApi } from "../api/endpoints";
import { useAuth } from "../context/AuthContext";
import { apiError } from "../api/client";

export default function Settings() {
  const { user, refreshUser } = useAuth();
  const [profile, setProfile] = useState({ fullName: "", bio: "", country: "", avatarUrl: "" });
  const [pwd, setPwd] = useState({ currentPassword: "", newPassword: "" });
  const [msg, setMsg] = useState("");
  const [err, setErr] = useState("");

  useEffect(() => {
    if (user) {
      setProfile({
        fullName: user.fullName ?? "",
        bio: user.bio ?? "",
        country: user.country ?? "",
        avatarUrl: user.avatarUrl ?? "",
      });
    }
  }, [user]);

  const saveProfile = async (e: FormEvent) => {
    e.preventDefault();
    setMsg(""); setErr("");
    try {
      await userApi.updateProfile(profile);
      await refreshUser();
      setMsg("Profile updated.");
    } catch (e2) {
      setErr(apiError(e2));
    }
  };

  const changePassword = async (e: FormEvent) => {
    e.preventDefault();
    setMsg(""); setErr("");
    try {
      await userApi.changePassword(pwd.currentPassword, pwd.newPassword);
      setPwd({ currentPassword: "", newPassword: "" });
      setMsg("Password changed.");
    } catch (e2) {
      setErr(apiError(e2));
    }
  };

  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <h1 className="text-2xl font-bold text-white">Settings</h1>
      {msg && <p className="rounded-lg bg-emerald-500/10 px-3 py-2 text-sm text-emerald-400">{msg}</p>}
      {err && <p className="rounded-lg bg-red-500/10 px-3 py-2 text-sm text-red-400">{err}</p>}

      <form className="card space-y-4" onSubmit={saveProfile}>
        <h2 className="text-lg font-semibold text-white">Profile</h2>
        <div>
          <label className="label">Full name</label>
          <input className="input" value={profile.fullName}
            onChange={(e) => setProfile({ ...profile, fullName: e.target.value })} />
        </div>
        <div>
          <label className="label">Bio</label>
          <textarea className="input" rows={3} value={profile.bio}
            onChange={(e) => setProfile({ ...profile, bio: e.target.value })} />
        </div>
        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className="label">Country</label>
            <input className="input" value={profile.country}
              onChange={(e) => setProfile({ ...profile, country: e.target.value })} />
          </div>
          <div>
            <label className="label">Avatar URL</label>
            <input className="input" value={profile.avatarUrl}
              onChange={(e) => setProfile({ ...profile, avatarUrl: e.target.value })} />
          </div>
        </div>
        <button className="btn-primary">Save profile</button>
      </form>

      <form className="card space-y-4" onSubmit={changePassword}>
        <h2 className="text-lg font-semibold text-white">Change password</h2>
        <div>
          <label className="label">Current password</label>
          <input className="input" type="password" value={pwd.currentPassword}
            onChange={(e) => setPwd({ ...pwd, currentPassword: e.target.value })} required />
        </div>
        <div>
          <label className="label">New password</label>
          <input className="input" type="password" value={pwd.newPassword}
            onChange={(e) => setPwd({ ...pwd, newPassword: e.target.value })} required minLength={8} />
        </div>
        <button className="btn-secondary">Update password</button>
      </form>
    </div>
  );
}
