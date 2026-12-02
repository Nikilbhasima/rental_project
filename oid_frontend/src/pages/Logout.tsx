import { useEffect, useRef } from "react";
import { useNavigate } from "react-router";
import { logout } from "../auth/apiCall";

function Logout() {
  const navigate = useNavigate();
  const ran = useRef(false);

  useEffect(() => {
    if (ran.current) return;
    ran.current = true;
    logout().finally(() => navigate("/", { replace: true }));
  }, []);

  return <div>Signing out...</div>;
}

export default Logout;