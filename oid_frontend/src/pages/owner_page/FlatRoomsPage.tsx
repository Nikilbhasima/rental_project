import { useNavigate } from "react-router"
import RoomCard from "../../comopnents/RoomCard";
import RoomModal from "../../comopnents/RoomModal";
import { useState } from "react";

function FlatRoomsPage() {
    const navigate=useNavigate();
    const [open,setOpen]=useState<boolean>(false)
    const handleModalOpenClose=()=>{
        setOpen(!open)
    }
  return (
    <div>
        <p 
        onClick={()=> navigate(-1)}
        className="text-sm mb-3 hover:underline"
        >Go Back to Green View House</p>
        <h1 className="text-2xl font-semibold mb-3">Flat 1</h1>
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            <RoomCard handleModalOpenClose={handleModalOpenClose}/>
            <RoomCard handleModalOpenClose={handleModalOpenClose}/>
            <RoomCard handleModalOpenClose={handleModalOpenClose}/>
            <RoomCard handleModalOpenClose={handleModalOpenClose}/>
            <RoomCard handleModalOpenClose={handleModalOpenClose}/>
            <RoomCard handleModalOpenClose={handleModalOpenClose}/>
        </div>
      {open && <RoomModal handleModalOpenClose={handleModalOpenClose}/>} 
    </div>
  )
}

export default FlatRoomsPage