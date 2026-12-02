import { beginLogin } from "../auth/apiCall";

function Landing() {
  return (
    <div className="page">
      <div className="card">
        <h1>Welcome</h1>
        <p className="subtitle">Sign in to continue to the app.</p>
        <button className="btn" onClick={() => beginLogin("/app")}>
          Sign in
        </button>
      </div>
    </div>
  );
}

export default Landing;