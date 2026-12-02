import { Route, Routes } from "react-router";
import "./App.css";
import Landing from "./pages/Landing";
import CallBack from "./pages/CallBack";
import Logout from "./pages/Logout";
import AppHome from "./pages/AppHome";
import RequireAuth from "./auth/RequireAuth";

function App() {
  return (
    <Routes>
      <Route path="/" element={<Landing />} />
      <Route path="/callback" element={<CallBack />} />
      <Route path="/logout" element={<Logout />} />
      <Route
        path="/app"
        element={
          <RequireAuth>
            <AppHome />
          </RequireAuth>
        }
      />
      <Route path="*" element={<Landing />} />
    </Routes>
  );
}

export default App;