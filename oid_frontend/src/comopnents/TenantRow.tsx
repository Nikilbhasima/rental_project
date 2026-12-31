import { useState } from "react";
import type { Tenant } from "../api/types";
import { useNavigate } from "react-router";
import toast from "react-hot-toast";
import EditTenantForm from "./EditTenantForm";
import ConfirmModal from "./ConfirmModal";
import { useSetTenantActive } from "../features/tenants/tenantQueries";

// Local button styles for this page's cards (the shared lib/ui buttons are
// intentionally left unchanged — this redesign is scoped to Tenants).
const actionBtn =
  "rounded-lg border border-stone-300 bg-white px-3.5 py-2 text-sm font-medium text-stone-700 shadow-sm transition hover:border-teal-600 hover:text-teal-800 focus-visible:outline-2 focus-visible:outline-teal-700 disabled:opacity-60";
const dangerBtn =
  "rounded-lg border border-rose-200 bg-rose-50 px-3.5 py-2 text-sm font-medium text-rose-700 shadow-sm transition hover:bg-rose-100 focus-visible:outline-2 focus-visible:outline-rose-600";
const reactivateBtn =
  "rounded-lg border border-teal-700 bg-teal-700 px-3.5 py-2 text-sm font-medium text-white shadow-sm transition hover:bg-teal-800 focus-visible:outline-2 focus-visible:outline-teal-700";

function TenantRow({ tenant }: { tenant: Tenant }) {
  const [displayCitizenship, setDisplayCitizenship] = useState(false);
  const [editing, setEditing] = useState(false);
  const [confirming, setConfirming] = useState(false);
  const navigate = useNavigate();
  const setActiveMutation = useSetTenantActive();

  const displayName = tenant.fullName || "Name not added yet";
  const initials =
    (tenant.fullName || tenant.email || "?")
      .trim()
      .split(/\s+/)
      .slice(0, 2)
      .map((part) => part[0]?.toUpperCase())
      .join("") || "?";

  const handleConfirmToggleActive = () => {
    const nextActive = !tenant.active;
    setActiveMutation.mutate(
      { tenantId: tenant.id, active: nextActive },
      {
        onSuccess: () => {
          toast.success(nextActive ? "Tenant reactivated successfully" : "Tenant deactivated successfully");
          setConfirming(false);
        },
        onError: (error) => {
          toast.error(error.response?.data?.message ?? "Could not update tenant status. Please try again.");
        },
      },
    );
  };

  const roomNames = tenant.rooms?.map((room) => room.name).join(", ");

  return (
    <li
      className={`rounded-2xl border border-stone-200 border-l-4 bg-white p-5 shadow-sm transition-shadow hover:shadow-md ${
        tenant.active ? "border-l-teal-600" : "border-l-stone-300 bg-stone-50"
      }`}
    >
      <div className="flex flex-wrap justify-between gap-4">
        <div className="flex gap-4">
          <div
            aria-hidden="true"
            className={`flex h-12 w-12 shrink-0 items-center justify-center rounded-full text-base font-semibold text-white ${
              tenant.active ? "bg-teal-700" : "bg-stone-400"
            }`}
          >
            {initials}
          </div>
          <div>
            <div className="flex flex-wrap items-center gap-2.5">
              <h2 className="text-lg font-semibold text-stone-900">{displayName}</h2>
              <span
                className={`inline-flex items-center gap-1.5 rounded-full px-2.5 py-0.5 text-xs font-medium ring-1 ${
                  tenant.active
                    ? "bg-emerald-50 text-emerald-700 ring-emerald-600/20"
                    : "bg-rose-50 text-rose-700 ring-rose-600/20"
                }`}
              >
                <span aria-hidden="true" className="h-1.5 w-1.5 rounded-full bg-current" />
                {tenant.active ? "Active" : "Inactive"}
              </span>
            </div>
            <div className="mt-1 space-y-0.5 text-sm text-stone-700">
              <p>
                <span className="text-stone-400">Phone </span>
                {tenant.phone}
              </p>
              <p>
                <span className="text-stone-400">Email </span>
                {tenant.email}
              </p>
            </div>
          </div>
        </div>

        <div className="flex flex-wrap items-start gap-2">
          <button
            onClick={() => {
              navigate(`/assign/${tenant.id}`);
            }}
            className={actionBtn}
          >
            {tenant.rooms?.length ? "Assign more rooms" : "Assign rooms"}
          </button>
          <button className={actionBtn} onClick={() => setEditing((v) => !v)}>
            {editing ? "Close Edit" : "Edit"}
          </button>
          <button
            className={tenant.active ? dangerBtn : reactivateBtn}
            onClick={() => setConfirming(true)}
          >
            {tenant.active ? "Deactivate" : "Reactivate"}
          </button>
        </div>
      </div>

      <div className="mt-4 border-t border-stone-100 pt-3">
        <p className="text-sm font-medium text-stone-500">Assigned rooms</p>
        {!tenant.rooms?.length ? (
          <p className="mt-1.5 text-sm text-stone-500">No room assigned yet.</p>
        ) : (
          <ul className="mt-1.5 flex flex-wrap gap-1.5">
            {tenant.rooms.map((room) => (
              <li
                key={room.id}
                className="rounded-full bg-teal-50 px-2.5 py-1 text-xs font-medium text-teal-900 ring-1 ring-teal-600/20"
              >
                {room.houseName}, {room.flatName}, {room.name}
              </li>
            ))}
          </ul>
        )}
        <p className="mt-2.5 text-sm">
          {tenant.citizenshipCardUrl != null ? (
            <button
              className="font-medium text-teal-800 hover:underline"
              onClick={() => setDisplayCitizenship(!displayCitizenship)}
            >
              {displayCitizenship ? "Hide citizenship card" : "View citizenship card"}
            </button>
          ) : (
            <span className="text-stone-400">No citizenship card uploaded</span>
          )}
        </p>
      </div>

      {editing && (
        <div className="mt-4">
          <EditTenantForm tenant={tenant} onCancel={() => setEditing(false)} />
        </div>
      )}
      {displayCitizenship && tenant.image && (
        <div className="mt-4 overflow-hidden">
          <img src={tenant.image} alt={`Citizenship card of ${displayName}`} className="max-h-[20vh] rounded-lg" />
        </div>
      )}

      {confirming && (
        <ConfirmModal
          title={tenant.active ? "Deactivate this tenant?" : "Reactivate this tenant?"}
          message={
            tenant.active ? (
              <>
                <p>
                  <strong className="font-medium text-stone-900">{displayName}</strong>{" "}
                  {roomNames ? (
                    <>
                      will be removed from the assigned room{tenant.rooms.length > 1 ? "s" : ""} ({roomNames})
                      and the room{tenant.rooms.length > 1 ? "s will become" : " will become"} vacant and
                      available to assign again.
                    </>
                  ) : (
                    <>has no room assigned right now, so no room will be freed.</>
                  )}
                </p>
                <p className="mt-2">
                  Their login will be disabled. Nothing is deleted — you can reactivate them later and
                  assign rooms again.
                </p>
              </>
            ) : (
              <p>
                <strong className="font-medium text-stone-900">{displayName}</strong> will be able to log
                in again. Rooms are not assigned automatically — use Assign rooms when they move in again.
              </p>
            )
          }
          confirmLabel={tenant.active ? "Deactivate tenant" : "Reactivate tenant"}
          danger={tenant.active}
          busy={setActiveMutation.isPending}
          onConfirm={handleConfirmToggleActive}
          onCancel={() => setConfirming(false)}
        />
      )}
    </li>
  );
}

export default TenantRow;
