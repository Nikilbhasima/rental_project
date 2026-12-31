import { useState, type Dispatch, type SetStateAction } from "react";
import type { RoomList } from "../features/houses/houseTypes"
import StatusBadge from "./StatusBadge"
import EditRoomForm from "./EditRoomForm";
import { money } from "../lib/format";
import { secondaryBtn } from "../lib/ui";

function RoomCard({handleModalOpenClose,roomList,setRoomId}: { handleModalOpenClose: () => void,roomList:RoomList,setRoomId: Dispatch<SetStateAction<number>> }) {
  const [editing, setEditing] = useState(false);

  if (editing) {
    return (
      <div className="rounded-2xl border border-teal-200 bg-teal-50/40 p-4 shadow-sm">
        <EditRoomForm room={roomList} onCancel={() => setEditing(false)} />
      </div>
    );
  }

  return (
    <div onClick={()=>{
        handleModalOpenClose()
        setRoomId(roomList.id)}} className="cursor-pointer overflow-hidden rounded-2xl border border-stone-200 bg-white shadow-sm transition hover:shadow-md focus-visible:outline-2 focus-visible:outline-teal-700" key={roomList.id}>
        <div className="relative bg-stone-100">
          {roomList?.photos?.[0] ? (
            <img src={roomList.photos[0]} alt={`${roomList.name} photo`} className="h-44 w-full object-cover"/>
          ) : (
            <div className="flex h-44 items-center justify-center text-sm text-stone-400">No photo</div>
          )}
          <div className="absolute right-3 top-3">
            <StatusBadge status={roomList.status}/>
          </div>
        </div>
        <div className="p-4">
            <h3 className="font-semibold text-stone-900">{roomList.name}</h3>
            <p className="mt-1">
              <span className="font-semibold text-teal-800">{money(roomList?.monthlyRent ?? 0)}</span>{" "}
              <span className="text-sm text-stone-500">per month</span>
            </p>
            <div className="mt-3 flex items-end justify-between gap-3 border-t border-stone-100 pt-3">
              <p className="text-sm text-stone-600">
                {roomList.tenant ? (
                  <>
                    <span className="text-stone-400">Tenant </span>
                    <span className="font-medium text-stone-800">{roomList.tenant.fullName}</span>
                  </>
                ) : (
                  <span className="text-stone-400">No tenant yet</span>
                )}
              </p>
              <button
                type="button"
                className={secondaryBtn}
                onClick={(e) => {
                  // The card opens the room modal on click; Edit must not.
                  e.stopPropagation();
                  setEditing(true);
                }}
              >
                Edit
              </button>
            </div>
        </div>
        </div>
  )
}

export default RoomCard
