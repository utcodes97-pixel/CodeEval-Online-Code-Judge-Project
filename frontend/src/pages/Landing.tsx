import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

const features = [
  { title: "Secure Sandbox", body: "Every submission runs in an isolated Docker container with strict CPU, memory and network limits." },
  { title: "Real Verdicts", body: "Accepted, Wrong Answer, TLE, MLE, RE and more — judged against hidden test cases." },
  { title: "Contests & Ratings", body: "Compete in timed contests with live ICPC-style leaderboards and penalties." },
  { title: "Rich Editor", body: "Monaco-powered editor with syntax highlighting, themes and auto-save for C++, Java and Python." },
];

export default function Landing() {
  const { isAuthenticated } = useAuth();
  return (
    <div className="space-y-16 py-8">
      <section className="text-center">
        <h1 className="mx-auto max-w-3xl text-4xl font-bold tracking-tight text-white sm:text-5xl">
          Sharpen your coding skills on a production-grade{" "}
          <span className="text-brand-400">Online Judge</span>
        </h1>
        <p className="mx-auto mt-4 max-w-2xl text-slate-400">
          Solve algorithmic problems, get instant automated verdicts, compete in contests
          and track your progress over time.
        </p>
        <div className="mt-8 flex justify-center gap-3">
          <Link to="/problems" className="btn-primary">Browse Problems</Link>
          {!isAuthenticated && <Link to="/signup" className="btn-secondary">Create an account</Link>}
          {isAuthenticated && <Link to="/dashboard" className="btn-secondary">Go to Dashboard</Link>}
        </div>
      </section>

      <section className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {features.map((f) => (
          <div key={f.title} className="card">
            <h3 className="text-lg font-semibold text-white">{f.title}</h3>
            <p className="mt-2 text-sm text-slate-400">{f.body}</p>
          </div>
        ))}
      </section>
    </div>
  );
}
