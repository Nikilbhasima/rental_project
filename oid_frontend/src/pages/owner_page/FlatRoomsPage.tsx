import { useNavigate, useParams } from "react-router"
import RoomCard from "../../comopnents/RoomCard";
import RoomModal from "../../comopnents/RoomModal";
import { useState } from "react";
import { useFetchRoomList } from "../../features/houses/houseQueries";
import type { RoomList } from "../../features/houses/houseTypes";

function FlatRoomsPage() {
    const navigate=useNavigate();
    const [roomId,setRoomId]=useState<number>(0)
    const [open,setOpen]=useState<boolean>(false)
    const handleModalOpenClose=()=>{
        setOpen(!open)
    }
    const useParam=useParams()
    const {data:listData=[]}=useFetchRoomList(Number(useParam.flatId))
    
  return (
    <div>
        <p 
        onClick={()=> navigate(-1)}
        className="text-sm mb-3 hover:underline"
        >Go Back</p>
        <h1 className="text-2xl font-semibold mb-3">{useParam.flatName}</h1>
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {listData.map((payload:RoomList)=>(            
            <RoomCard handleModalOpenClose={handleModalOpenClose} roomList={payload} setRoomId={setRoomId}/>
        ))}
        </div>
      {open && <RoomModal handleModalOpenClose={handleModalOpenClose} roomId={roomId}/>} 
    </div>
  )
}

export default FlatRoomsPage