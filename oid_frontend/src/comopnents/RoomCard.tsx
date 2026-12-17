import StatusBadge from "./StatusBadge"

function RoomCard({handleModalOpenClose}: { handleModalOpenClose: () => void }) {
  return (
    <div onClick={handleModalOpenClose} className="border border-stone-400 rounded-lg overflow-hidden">
        <img src="/room.png" alt="" />
        <div className="p-4 flex justify-between">
            <div className="flex flex-col gap-2">
                <h3 className="font-medium">Room 101</h3>
                <p className="text-sm text-stone-400">Rs 12,000 per month</p>
                <p className="text-xm text-stone-400">Tenant: Ram Sharma</p>
            </div>
            <div>
            <StatusBadge status={"vacant"}/>
            </div>
        </div>
        </div>
  )
}

export default RoomCard