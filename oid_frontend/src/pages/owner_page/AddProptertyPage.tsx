import AddFlatForm from "../../comopnents/AddFlatForm"
import AddHouseForm from "../../comopnents/AddHouseForm"
import AddRoomForm from "../../comopnents/AddRoomForm"

function AddProptertyPage() {
  return (
    <section className="space-y-6">
        <h1 className="font-semibold text-2xl">Add house, flat or room</h1>
        <AddHouseForm/>
        <AddFlatForm/> 
        <AddRoomForm/>
        
    </section>
  )
}

export default AddProptertyPage