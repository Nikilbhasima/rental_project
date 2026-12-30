import type { Dispatch, SetStateAction } from "react";
import type { RoomList } from "../features/houses/houseTypes"
import StatusBadge from "./StatusBadge"

function RoomCard({handleModalOpenClose,roomList,setRoomId}: { handleModalOpenClose: () => void,roomList:RoomList,setRoomId: Dispatch<SetStateAction<number>> }) {
  return (
    <div onClick={()=>{
        handleModalOpenClose()
        setRoomId(roomList.id)}} className="border border-stone-400 rounded-lg overflow-hidden" key={roomList.id}>
        <img src={roomList?.photos?.[0]} alt="room photo" className="w-full max-h-[30vh] object-cover"/>
        <div className="p-4 flex justify-between">
            <div className="flex flex-col gap-2">
                <h3 className="font-medium">{roomList.name}</h3>
                <p className="text-sm text-stone-400">Rs {roomList?.monthlyRent} per month</p>
                <p className="text-xm text-stone-400">
                    {roomList.tenant ? `Tenant: ${roomList.tenant.fullName}` : "No tenant yet"}
                </p>
            </div>
            <div>
            <StatusBadge status={roomList.status}/>
            </div>
        </div>
        </div>
  )
}

export default RoomCard