import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { userApi } from "../api/endpoints";
import type { UserProfile } from "../types";
import Loader from "../components/Loader";
import { formatDateOnly } from "../utils/format";
import { apiError } from "../api/client";
import { useAuth } from "../context/AuthContext";

export default function Profile() {
  const { username } = useParams<{ username: string }>();
  const { user: me } = useAuth();
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetch = username ? userApi.publicProfile(username) : userApi.me();
    fetch.then(setProfile).catch((e) => setError(apiError(e))).finally(() => setLoading(false));
  }, [username]);

  if (loading) return <Loader />;
  if (!profile) return <p className="text-red-400">{error || "Profile not found."}</p>;

  const isSelf = !username || username === me?.username;

  return (
    <div className="mx-auto max-w-3xl space-y-4">
      <div className="card flex flex-col items-start gap-4 sm:flex-row sm:items-center">
        <div className="grid h-20 w-20 place-items-center rounded-full bg-brand-600 text-3xl font-bold text-white">
          {profile.username.charAt(0).toUpperCase()}
        </div>
        <div className="flex-1">
          <h1 className="text-2xl font-bold text-white">{profile.username}</h1>
          {profile.fullName && <p className="text-slate-400">{profile.fullName}</p>}
          {profile.bio && <p className="mt-2 text-sm text-slate-300">{profile.bio}</p>}
          <p className="mt-2 text-xs text-slate-500">
            {profile.country ? `${profile.country} · ` : ""}Joined {formatDateOnly(profile.createdAt)}
          </p>
        </div>
      </div>

      <div className="grid gap-4 sm:grid-cols-4">
        <Stat label="Rating" value={profile.rating} />
        <Stat label="Max Rating" value={profile.maxRating} />
        <Stat label="Global Rank" value={`#${profile.rank}`} />
        <Stat label="Solved" value={profile.problemsSolved} />
      </div>

      {isSelf && (
        <p className="text-sm text-slate-400">
          Update your details in <a href="/settings" className="link">Settings</a>.
        </p>
      )}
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
