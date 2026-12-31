import { Navigate, Route, Routes } from "react-router";
import { homePath, useAuth } from "./auth/AuthContext";
import Landing from "./pages/Landing";
import CallBack from "./pages/CallBack";
import RoleRoute from "./comopnents/RoleRoute";
import Layout from "./comopnents/Layout";
import TenantLayout from "./comopnents/TenantLayout";
import "./index.css";
import AutoLogin from "./comopnents/AutoLogin";
import Tenants from "./pages/Tenants";
import AddProptertyPage from "./pages/owner_page/AddProptertyPage";
import HousesPage from "./pages/owner_page/HousesPage";
import HouseFlatsPage from "./pages/owner_page/HouseFlatsPage";
import FlatRoomsPage from "./pages/owner_page/FlatRoomsPage";
import AssignRoomsPage from "./comopnents/AssignRoomsPage";

const Blank = ({ title }: { title: string }) => (
  <section>
    <h1 className="text-3xl font-semibold tracking-tight text-stone-900">{title}</h1>
    <div className="mt-8 rounded-2xl border border-dashed border-stone-300 bg-white/60 px-6 py-10 text-center">
      <p className="font-medium text-stone-800">This section is being prepared</p>
      <p className="mx-auto mt-1 max-w-md text-sm text-stone-500">
        {title} will appear here soon. Houses, flats, rooms and tenants are ready to use in the meantime.
      </p>
    </div>
  </section>
);

function Home() {
  const { session, booting } = useAuth();
  if (booting) return <div>Loading...</div>;
  return session ? <Navigate to={homePath(session)} replace /> : <AutoLogin />;
}

function Unsupported() {
  const { logout } = useAuth();
  return (
    <div className="p-8">
      <p>This role has no screens yet.</p>
      <button onClick={() => void logout()}>Sign out</button>
    </div>
  );
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/callback" element={<CallBack />} />
      <Route path="/unsupported" element={<Unsupported />} />

      <Route element={<RoleRoute role="owner" />}>
        <Route element={<Layout />}>
          <Route path="/houses" element={<HousesPage />} />
          <Route path="/houses/:houseId/:houseName/:location" element={<HouseFlatsPage />} />
          <Route path="/houses/houseId/flats/:flatId/:flatName" element={<FlatRoomsPage />} />
          <Route path="/add" element={<AddProptertyPage />} />
          <Route path="/prices" element={<Blank title="Room prices" />} />
          <Route path="/assign/:tenantId?" element={<AssignRoomsPage />} />
          <Route path="/tenants" element={<Tenants />} />
          <Route path="/complaints" element={<Blank title="Complaints" />} />
          <Route path="/rules" element={<Blank title="Rule book" />} />
          <Route path="/signed-out" element={<Landing />} />
        </Route>
      </Route>

      <Route element={<RoleRoute role="tenant" />}>
        <Route element={<TenantLayout />}>
          <Route path="/tenant" element={<Blank title="My room" />} />
          <Route path="/tenant/payments" element={<Blank title="Payments" />} />
          <Route path="/tenant/members" element={<Tenants />} />
          <Route path="/tenant/complaints" element={<Blank title="Complaints" />} />
          <Route path="/tenant/rules" element={<Blank title="Rules" />} />
          <Route path="/tenant/profile" element={<Blank title="Profile" />} />
          <Route path="/tenant/password" element={<Blank title="Change password" />} />
          <Route path="/signed-out" element={<Landing />} />
        </Route>
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
