import { beginLogin } from "../auth/apiCall";

export default function Landing() {
  return (
    <div className="page">
      <div className="card">
        <h1>Welcome</h1>
        <p className="subtitle">Sign in to continue to the app.</p>
        <button className="btn" onClick={() => void beginLogin("/")}>
          Sign in
        </button>
      </div>
    </div>
  );
}