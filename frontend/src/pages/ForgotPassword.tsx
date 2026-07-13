import { FormEvent, useState } from "react";
import { Link } from "react-router-dom";
import { authApi } from "../api/endpoints";
import { apiError } from "../api/client";

export default function ForgotPassword() {
  const [email, setEmail] = useState("");
  const [token, setToken] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [resetToken, setResetToken] = useState<string | undefined>();
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const requestReset = async (e: FormEvent) => {
    e.preventDefault();
    setError(""); setMessage("");
    try {
      const res = await authApi.forgotPassword(email);
      setResetToken(res.resetToken);
      setMessage(
        res.resetToken
          ? "A reset token was generated (shown below for demo purposes)."
          : "If that email exists, a reset link has been sent."
      );
      if (res.resetToken) setToken(res.resetToken);
    } catch (err) {
      setError(apiError(err));
    }
  };

  const doReset = async (e: FormEvent) => {
    e.preventDefault();
    setError(""); setMessage("");
    try {
      await authApi.resetPassword(token, newPassword);
      setMessage("Password reset successfully. You can now log in.");
    } catch (err) {
      setError(apiError(err));
    }
  };

  return (
    <div className="mx-auto max-w-md py-10 space-y-4">
      <div className="card">
        <h1 className="text-2xl font-bold text-white">Reset password</h1>
        {message && <p className="mt-4 rounded-lg bg-emerald-500/10 px-3 py-2 text-sm text-emerald-400">{message}</p>}
        {error && <p className="mt-4 rounded-lg bg-red-500/10 px-3 py-2 text-sm text-red-400">{error}</p>}
        <form className="mt-6 space-y-4" onSubmit={requestReset}>
          <div>
            <label className="label">Email</label>
            <input className="input" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          </div>
          <button className="btn-secondary w-full">Request reset token</button>
        </form>
      </div>

      {resetToken !== undefined && (
        <div className="card">
          <h2 className="text-lg font-semibold text-white">Set a new password</h2>
          <form className="mt-4 space-y-4" onSubmit={doReset}>
            <div>
              <label className="label">Reset token</label>
              <input className="input" value={token} onChange={(e) => setToken(e.target.value)} required />
            </div>
            <div>
              <label className="label">New password</label>
              <input className="input" type="password" value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)} required minLength={8} />
            </div>
            <button className="btn-primary w-full">Reset password</button>
          </form>
        </div>
      )}
      <p className="text-center text-sm text-slate-400">
        <Link to="/login" className="link">Back to login</Link>
      </p>
    </div>
  );
}
