import { useState } from "react";
import { useNavigate, useParams } from "react-router"
import { useFlats } from "../../features/houses/houseQueries";
import EditFlatForm from "../../comopnents/EditFlatForm";
import { pageSubtitle, pageTitle, secondaryBtn } from "../../lib/ui";

function HouseFlatsPage() {
  const navigate = useNavigate()
  const useParam=useParams()
  const [editingId, setEditingId] = useState<number | null>(null)

  const {data:flatList=[]}=useFlats(Number(useParam.houseId))
  const totalRooms = flatList.reduce((sum, flat) => sum + (flat.roomCount ?? 0), 0)
  const totalRented = flatList.reduce((sum, flat) => sum + (flat.rentedRoomCount ?? 0), 0)

  return (
    <section>
        <button
          type="button"
          onClick={()=>navigate(-1)}
          className="text-sm font-medium text-teal-800 hover:underline focus-visible:outline-2 focus-visible:outline-teal-700"
        >
          Back to houses
        </button>
        <h1 className={`${pageTitle} mt-2`}>{useParam?.houseName}</h1>
        <p className={pageSubtitle}>{useParam?.location}</p>
        <dl className="mt-4 flex flex-wrap gap-x-6 gap-y-2 text-sm">
          <div>
            <dt className="sr-only">Flats</dt>
            <dd><strong className="font-semibold text-stone-900">{flatList.length}</strong> <span className="text-stone-500">flats</span></dd>
          </div>
          <div>
            <dt className="sr-only">Rooms</dt>
            <dd><strong className="font-semibold text-stone-900">{totalRooms}</strong> <span className="text-stone-500">rooms</span></dd>
          </div>
          <div>
            <dt className="sr-only">Rented</dt>
            <dd><strong className="font-semibold text-stone-900">{totalRented}</strong> <span className="text-stone-500">rented</span></dd>
          </div>
        </dl>

        {flatList.length === 0 ? (
          <div className="mt-8 rounded-2xl border border-dashed border-stone-300 bg-white/60 px-6 py-10 text-center">
            <p className="font-medium text-stone-800">No flats in this house yet</p>
            <p className="mx-auto mt-1 max-w-md text-sm text-stone-500">
              Add a flat from the Add property page, then add rooms inside it.
            </p>
          </div>
        ) : (
        <ul className="mt-6 space-y-4">
          {flatList.map((data)=>(
            editingId === data.id ? (
              // No onClick on this li: clicking an input must not navigate away.
              <li className="rounded-2xl border border-teal-200 bg-teal-50/40 p-5 shadow-sm" key={data.id}>
                <EditFlatForm flat={data} onCancel={() => setEditingId(null)} />
              </li>
            ) : (
            <li
            onClick={()=>navigate(`/houses/houseId/flats/${data.id}/${data.name}`)}
            className="cursor-pointer rounded-2xl border border-stone-200 border-l-4 border-l-teal-600 bg-white p-5 shadow-sm transition hover:shadow-md" key={data.id}>
              <div className="flex flex-wrap items-center justify-between gap-4">
                <h2 className="text-lg font-semibold text-stone-900">{data.name}</h2>
                <div className="flex items-center gap-5">
                  <dl className="flex gap-5 text-right text-sm">
                    <div>
                      <dt className="sr-only">Rooms</dt>
                      <dd className="font-semibold text-stone-900">{data.roomCount ?? 0}</dd>
                      <dd className="text-xs text-stone-500">rooms</dd>
                    </div>
                    <div>
                      <dt className="sr-only">Rented</dt>
                      <dd className="font-semibold text-teal-800">{data.rentedRoomCount ?? 0}</dd>
                      <dd className="text-xs text-stone-500">rented</dd>
                    </div>
                  </dl>
                  <button
                    type="button"
                    className={secondaryBtn}
                    onClick={(e) => {
                      // The row navigates on click; Edit must not follow it.
                      e.stopPropagation()
                      setEditingId(data.id)
                    }}
                  >
                    Edit
                  </button>
                </div>
              </div>
            </li>)))}
        </ul>
        )}
    </section>
  )
}

export default HouseFlatsPage
