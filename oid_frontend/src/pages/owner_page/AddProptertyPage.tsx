import AddFlatForm from "../../comopnents/AddFlatForm"
import AddHouseForm from "../../comopnents/AddHouseForm"
import AddRoomForm from "../../comopnents/AddRoomForm"
import { pageSubtitle, pageTitle } from "../../lib/ui";

function AddProptertyPage() {
  return (
    <section className="space-y-6">
        <div>
          <h1 className={pageTitle}>Add property</h1>
          <p className={pageSubtitle}>Add a house first, then its flats, then rooms inside those flats.</p>
        </div>
        <AddHouseForm/>
        <AddFlatForm/>
        <AddRoomForm/>
    </section>
  )
}

export default AddProptertyPage
