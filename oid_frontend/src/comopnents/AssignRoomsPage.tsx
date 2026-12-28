import { useEffect, useState, type ChangeEvent } from "react";
import { useHouses, useUnassignRoomList } from "../features/houses/houseQueries";
import { useAssignTenant, useGetAllTenant } from "../features/tenants/tenantQueries";
import { field, primaryBtn } from "../lib/ui";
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
    <>
      <div>
        <h1 className="text-2xl font-semibold">Assign Rooms</h1>

        <p>
          Choose a house, then a tenant, then tick one or more vacant rooms. One tenant can have
          many rooms, all in one house.
        </p>
      </div>

      {/* Owned properties */}
      <div className="border border-stone-300 rounded-lg p-4 mt-5 bg-white">
        <h1 className="text-xl font-semibold mb-4">Owned Properties</h1>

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
                className={`rounded-lg border p-3 cursor-pointer ${
                  selectHouse === house.id ? "border-stone-500" : "border-stone-300"
                }`}
              >
                <h1 className="font-semibold">{house.name}</h1>

                <p className="text-stone-400 text-sm">
                  <span className="font-semibold text-[black]">Available Room:</span>{" "}
                  {availableRooms} Rooms
                </p>
              </div>
            );
          })}
        </div>
      </div>

      {/* Tenant selection */}
      <div className="border border-stone-300 rounded-lg mt-4 p-4 bg-white">
        <h1 className="text-xl font-semibold">Tenant</h1>

        <div className="mt-3 w-[40%]">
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
      <div className="border border-stone-300 rounded-lg mt-4 p-4 bg-white">
        <h1 className="text-xl font-semibold">Rooms in Selected House</h1>

        {/* Move-in date */}
        <div className="w-[40%] mt-3">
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
          <ul key={data.id} className="border border-stone-400 rounded-lg p-4 mt-4">
            <h1 className="font-semibold text-lg">{data.name}</h1>

            <hr className="border border-stone-300 my-3" />

            {data.rooms.length === 0 ? (
              <p>No room assigned yet</p>
            ) : (
              data.rooms.map((room) => {
                const selectedRoom = addTenant.items.find(
                  (selected) => selected.roomId === room.id,
                );

                return (
                  <li
                    key={room.id}
                    className="flex flex-wrap items-center gap-3 border-b border-stone-100 px-4 py-3 last:border-b-0"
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
                          className="w-32 rounded-md border border-stone-300 px-3 py-1.5 text-sm focus:border-teal-700 focus:outline-none"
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
          className={`${primaryBtn} mt-4`}
          onClick={() => addTenant.items.length != 0 && assignTenantRoom()}
        >
          {addTenant.items.length == 0 ? "Choose a tenant first" : "Add Tenant"}
        </button>
      </div>
    </>
  );
}

export default AssignRoomsPage;
