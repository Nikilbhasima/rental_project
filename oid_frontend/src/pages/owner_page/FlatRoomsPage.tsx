import { useNavigate, useParams } from "react-router"
import RoomCard from "../../comopnents/RoomCard";
import RoomModal from "../../comopnents/RoomModal";
import { useState } from "react";
import { useFetchRoomList } from "../../features/houses/houseQueries";
import type { RoomList } from "../../features/houses/houseTypes";
import { money } from "../../lib/format";
import { pageTitle } from "../../lib/ui";

function FlatRoomsPage() {
    const navigate=useNavigate();
    const [roomId,setRoomId]=useState<number>(0)
    const [open,setOpen]=useState<boolean>(false)
    const handleModalOpenClose=()=>{
        setOpen(!open)
    }
    const useParam=useParams()
    const {data:listData=[]}=useFetchRoomList(Number(useParam.flatId))

    const rentedCount = listData.filter((room) => room.status === "rented").length
    const monthlyTotal = listData.reduce((sum, room) => sum + (room.monthlyRent ?? 0), 0)

  return (
    <section>
        <button
          type="button"
          onClick={()=> navigate(-1)}
          className="text-sm font-medium text-teal-800 hover:underline focus-visible:outline-2 focus-visible:outline-teal-700"
        >
          Back to flats
        </button>
        <h1 className={`${pageTitle} mt-2`}>{useParam.flatName}</h1>
        <dl className="mt-4 flex flex-wrap gap-x-6 gap-y-2 text-sm">
          <div>
            <dt className="sr-only">Rooms</dt>
            <dd><strong className="font-semibold text-stone-900">{listData.length}</strong> <span className="text-stone-500">rooms</span></dd>
          </div>
          <div>
            <dt className="sr-only">Rented</dt>
            <dd><strong className="font-semibold text-stone-900">{rentedCount}</strong> <span className="text-stone-500">rented</span></dd>
          </div>
          <div>
            <dt className="sr-only">Vacant</dt>
            <dd><strong className="font-semibold text-stone-900">{listData.length - rentedCount}</strong> <span className="text-stone-500">vacant</span></dd>
          </div>
          <div>
            <dt className="sr-only">Monthly rent if all rented</dt>
            <dd><strong className="font-semibold text-stone-900">{money(monthlyTotal)}</strong> <span className="text-stone-500">per month if all rented</span></dd>
          </div>
        </dl>

        {listData.length === 0 ? (
          <div className="mt-8 rounded-2xl border border-dashed border-stone-300 bg-white/60 px-6 py-10 text-center">
            <p className="font-medium text-stone-800">No rooms in this flat yet</p>
            <p className="mx-auto mt-1 max-w-md text-sm text-stone-500">
              Add a room from the Add property page, then assign a tenant to it.
            </p>
          </div>
        ) : (
          <div className="mt-6 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
            {listData.map((payload:RoomList)=>(
              <RoomCard key={payload.id} handleModalOpenClose={handleModalOpenClose} roomList={payload} setRoomId={setRoomId}/>
          ))}
          </div>
        )}
      {open && <RoomModal handleModalOpenClose={handleModalOpenClose} roomId={roomId}/>}
    </section>
  )
}

export default FlatRoomsPage
