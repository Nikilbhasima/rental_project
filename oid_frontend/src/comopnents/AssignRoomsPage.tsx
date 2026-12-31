import { useEffect, useState, type ChangeEvent } from "react";
import { useHouses, useUnassignRoomList } from "../features/houses/houseQueries";
import { useAssignTenant, useGetAllTenant } from "../features/tenants/tenantQueries";
import { card, field, pageSubtitle, pageTitle, primaryBtn, sectionTitle } from "../lib/ui";
import type { AddTenant } from "../features/houses/houseTypes";
import toast from "react-hot-toast";
import { useParams } from "react-router";

function AssignRoomsPage() {
  const { tenantId = 0 } = useParams();
  const { data: houseList = [] } = useHouses();
  const { data: tenantList = [] } = useGetAllTenant();

  const [selectHouse, setSelectHouse] = useState<number>(0);
  const [tenant, setTenant] = useState<number | "">("");

  const [addTenant, setAddTenant] = useState<AddTenant>({
    startDate: "",
    items: [],
  });

  useEffect(() => {
    setTenant(tenantId ? Number(tenantId) : "");
  }, [tenantId]);
  const { data: roomList = [] } = useUnassignRoomList(selectHouse);

  // Handle move-in date
  const handleDateChange = (e: ChangeEvent<HTMLInputElement>) => {
    setAddTenant((prev) => ({
      ...prev,
      startDate: e.target.value,
    }));
  };

  // Handle room checkbox selection
  const handleRoomChange = (roomId: number, checked: boolean) => {
    setAddTenant((prev) => ({
      ...prev,
      items: checked
        ? [...prev.items, { roomId, advancePaid: 0 }]
        : prev.items.filter((room) => room.roomId !== roomId),
    }));
  };

  const handleAdvanceChange = (roomId: number, advancePaid: number) => {
    const cleanAdvance = Math.max(0, Math.trunc(advancePaid) || 0);
    setAddTenant((prev) => ({
      ...prev,
      items: prev.items.map((room) =>
        room.roomId === roomId ? { ...room, advancePaid: cleanAdvance } : room,
      ),
    }));
  };

  const addTenatMutation = useAssignTenant();

  const assignTenantRoom = () => {
    if (tenant === "") {
      toast.error("Please select a tenant");
      return;
    }
    if (!addTenant.startDate) {
      toast.error("Please choose a move-in date");
      return;
    }

    addTenatMutation.mutate(
      {
        tenantId: Number(tenant),
        payload: addTenant,
      },
      {
        onSuccess: () => {
          toast.success("Tenant assigned successfully");
        },
        onError: (error) => {
          toast.error(error.response?.data?.message ?? "Could not assign rooms. Please try again.");
        },
      },
    );
  };

  return (
    <section className="space-y-6">
      <div>
        <h1 className={pageTitle}>Assign rooms</h1>

        <p className={`${pageSubtitle} max-w-2xl`}>
          Choose a house, then a tenant, then tick one or more vacant rooms. One tenant can have
          many rooms, all in one house.
        </p>
      </div>

      {/* Owned properties */}
      <div className={`${card} p-6`}>
        <h2 className={`${sectionTitle} mb-4`}>Owned properties</h2>

        {houseList.length === 0 ? (
          <p className="text-sm text-stone-500">No houses yet — add a house from the Add property page first.</p>
        ) : (
        <div className="flex gap-3 flex-wrap">
          {houseList.map((house) => {
            const availableRooms = house.roomCount - house.rentedRoomCount;
            return (
              <div
                key={house.id}
                onClick={() => {
                  setSelectHouse(house.id);
                  setAddTenant((prev) => ({
                    ...prev,
                    items: [],
                  }));
                }}
                className={`cursor-pointer rounded-xl border p-4 transition ${
                  selectHouse === house.id
                    ? "border-teal-600 bg-teal-50 ring-1 ring-teal-600/30"
                    : "border-stone-300 bg-white hover:border-teal-500"
                }`}
              >
                <p className="font-semibold text-stone-900">{house.name}</p>

                <p className="mt-1 text-sm text-stone-500">
                  <strong className="font-semibold text-stone-700">{availableRooms}</strong> rooms available
                </p>
              </div>
            );
          })}
        </div>
        )}
      </div>

      {/* Tenant selection */}
      <div className={`${card} p-6`}>
        <h2 className={sectionTitle}>Tenant</h2>

        <div className="mt-3 w-full max-w-md">
          <label>
            Tenant List
            <select
              className={field}
              value={tenant}
              onChange={(e) => setTenant(e.target.value === "" ? "" : Number(e.target.value))}
              name="tenant"
            >
              <option value="" disabled>
                Choose a Tenant
              </option>

              {tenantList.map((tenant) => (
                <option key={tenant.id} value={tenant.id}>
                  {tenant.fullName}, {tenant.email}
                </option>
              ))}
            </select>
          </label>
        </div>
      </div>

      {/* Rooms in selected house */}
      <div className={`${card} p-6`}>
        <h2 className={sectionTitle}>Rooms in selected house</h2>

        {/* Move-in date */}
        <div className="mt-3 w-full max-w-md">
          <label>
            Move-in date (same for all selected rooms)
            <input
              type="date"
              className={field}
              value={addTenant.startDate}
              onChange={handleDateChange}
            />
          </label>
        </div>

        {/* Flat and room list */}
        {roomList.map((data) => (
          <ul key={data.id} className="mt-4 rounded-xl border border-stone-200 bg-stone-50/50 p-4">
            <h3 className="font-semibold text-stone-900">{data.name}</h3>

            <hr className="border-stone-200 my-3" />

            {data.rooms.length === 0 ? (
              <p className="text-sm text-stone-500">No vacant rooms in this flat.</p>
            ) : (
              data.rooms.map((room) => {
                const selectedRoom = addTenant.items.find(
                  (selected) => selected.roomId === room.id,
                );

                return (
                  <li
                    key={room.id}
                    className={`flex flex-wrap items-center gap-3 rounded-lg border-b border-stone-100 px-3 py-3 last:border-b-0 ${
                      selectedRoom ? "bg-teal-50" : ""
                    }`}
                  >
                    <label className="flex min-w-48 flex-1 cursor-pointer items-center gap-3">
                      <input
                        type="checkbox"
                        className="h-4 w-4 accent-teal-700"
                        checked={!!selectedRoom}
                        onChange={(e) => handleRoomChange(room.id, e.target.checked)}
                      />

                      <span>{room.name}</span>

                      <span className="text-sm text-stone-500">
                        Rs. {room.monthlyRent} per month
                      </span>
                    </label>

                    {/* Advance payment */}
                    {selectedRoom && (
                      <label className="flex items-center gap-2 text-sm">
                        Advance (Rs., optional)
                        <input
                          type="number"
                          min="0"
                          step="1"
                          inputMode="decimal"
                          value={selectedRoom.advancePaid}
                          onChange={(e) => handleAdvanceChange(room.id, Number(e.target.value))}
                          className="w-32 rounded-lg border border-stone-300 bg-white px-3 py-1.5 text-sm shadow-sm focus:border-teal-600 focus:outline-none focus-visible:ring-2 focus-visible:ring-teal-600/25"
                        />
                      </label>
                    )}
                  </li>
                );
              })
            )}
          </ul>
        ))}
        <button
          className={`${primaryBtn} mt-5`}
          disabled={addTenant.items.length == 0 || addTenatMutation.isPending}
          onClick={() => addTenant.items.length != 0 && assignTenantRoom()}
        >
          {addTenatMutation.isPending
            ? "Assigning..."
            : addTenant.items.length == 0
              ? "Choose a tenant first"
              : "Assign tenant"}
        </button>
      </div>
    </section>
  );
}

export default AssignRoomsPage;
