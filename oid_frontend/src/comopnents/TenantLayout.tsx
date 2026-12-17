import { NavLink, Outlet, useSearchParams } from "react-router";
import { useAuth } from "../auth/AuthContext";
import NotificationBell from "./NotificationBell";
import ProfileMenu from "./ProfileMenu";
import type { MyRoom, RentReminder, TenantOutletContext } from "../api/types";
const navClass = ({ isActive }: { isActive: boolean }) =>
  isActive ? "font-medium text-teal-800" : "text-stone-600 hover:text-stone-900";

export default function TenantLayout() {
  const { session, logout } = useAuth();
  const [params, setParams] = useSearchParams();

  const tenantId = session?.userId ?? ""; // JWT `sub`
  const locked = false; // TODO: needs a backend source (e.g. /api/me -> mustChangePassword)

  // TODO: replace each stub with an axios call once the endpoints exist
  const reminders: RentReminder[] = [];
  const roomList: MyRoom[] = [];
  const reviewRules = false;

  const selected = roomList.find((r) => String(r.tenancyId) === params.get("room")) ?? roomList[0];
  // Keeps the chosen room when moving between My room and Payments.
  const search = roomList.length > 1 && selected ? `?room=${selected.tenancyId}` : "";

  const context: TenantOutletContext = {
    tenantId,
    rooms: roomList,
    roomsLoading: false,
    roomsError: undefined,
    selectedRoom: selected,
    selectRoom: (id) => setParams({ room: id }, { replace: true }),
    refreshRules: async () => {},
  };

  return (
    <div className="min-h-screen bg-stone-50 text-stone-900">
      <header className="border-b border-stone-200 bg-white">
        <div className="mx-auto flex max-w-4xl flex-wrap items-center justify-between gap-x-6 gap-y-2 px-4 py-2">
          <span className="font-semibold text-teal-800">Rental Manager</span>

          {!locked && (
            <nav className="flex items-center gap-x-5 text-sm">
              <NavLink to={{ pathname: "/tenant", search }} end className={navClass}>
                {roomList.length > 1 ? "My rooms" : "My room"}
              </NavLink>
              <NavLink to={{ pathname: "/tenant/payments", search }} className={navClass}>
                Payments
              </NavLink>
              <NavLink to="/tenant/members" className={navClass}>Members</NavLink>
              <NavLink to="/tenant/complaints" className={navClass}>Complaints</NavLink>
              <NavLink to="/tenant/rules" className={navClass}>
                Rules
                {reviewRules && (
                  <span className="ml-1.5 rounded-full bg-red-700 px-2 py-0.5 text-xs font-medium text-white">
                    Review
                  </span>
                )}
              </NavLink>
            </nav>
          )}

          <div className="flex items-center gap-2">
            {!locked && <NotificationBell reminders={reminders} loading={false} />}
            <ProfileMenu
              name={session?.displayName ?? "Tenant"}
              subtitle="Tenant account"
              locked={locked}
              onLogout={logout}
            />
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-4xl px-4 py-8">
        <Outlet context={context} />
      </main>
    </div>
  );
}