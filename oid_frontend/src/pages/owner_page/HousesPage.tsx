import { useState } from "react";
import { useNavigate } from "react-router";
import { useHouses } from "../../features/houses/houseQueries";
import EditHouseForm from "../../comopnents/EditHouseForm";
import { pageSubtitle, pageTitle, primaryBtn, secondaryBtn } from "../../lib/ui";

function HousesPage() {
  const navigate = useNavigate();

  const { data: houseList = [] } = useHouses();
  const [editingId, setEditingId] = useState<number | null>(null);

  const totalFlats = houseList.reduce((sum, house) => sum + (house.flatCount ?? 0), 0);
  const totalRooms = houseList.reduce((sum, house) => sum + (house.roomCount ?? 0), 0);
  const totalRented = houseList.reduce((sum, house) => sum + (house.rentedRoomCount ?? 0), 0);

  return (
    <section>
      <h1 className={pageTitle}>Your houses</h1>
      <p className={pageSubtitle}>Every property you manage, from flats down to rented rooms.</p>
      <dl className="mt-4 flex flex-wrap gap-x-6 gap-y-2 text-sm">
        <div>
          <dt className="sr-only">Houses</dt>
          <dd><strong className="font-semibold text-stone-900">{houseList.length}</strong> <span className="text-stone-500">houses</span></dd>
        </div>
        <div>
          <dt className="sr-only">Flats</dt>
          <dd><strong className="font-semibold text-stone-900">{totalFlats}</strong> <span className="text-stone-500">flats</span></dd>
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

      {houseList.length === 0 ? (
        <div className="mt-8 rounded-2xl border border-dashed border-stone-300 bg-white/60 px-6 py-10 text-center">
          <p className="font-medium text-stone-800">No houses yet</p>
          <p className="mx-auto mt-1 max-w-md text-sm text-stone-500">
            Start by adding your first house, then add flats and rooms inside it.
          </p>
          <button type="button" className={`${primaryBtn} mt-4`} onClick={() => navigate("/add")}>
            Add a house
          </button>
        </div>
      ) : (
        <ul className="mt-6 space-y-4">
          {houseList.map((payload) => (
            <li key={payload.id}>
              {editingId === payload.id ? (
                <div className="rounded-2xl border border-teal-200 bg-teal-50/40 p-5 shadow-sm">
                  <EditHouseForm house={payload} onCancel={() => setEditingId(null)} />
                </div>
              ) : (
                <div
                  onClick={() => navigate(`/houses/${payload?.id}/${payload?.name}/${payload.address}`)}
                  className="cursor-pointer rounded-2xl border border-stone-200 border-l-4 border-l-teal-600 bg-white p-5 shadow-sm transition hover:shadow-md focus-visible:outline-2 focus-visible:outline-teal-700"
                >
                  <div className="flex flex-wrap items-center justify-between gap-4">
                    <div>
                      <h2 className="text-lg font-semibold text-stone-900">{payload.name}</h2>
                      <p className="mt-0.5 text-sm text-stone-500">{payload.address}</p>
                    </div>
                    <div className="flex items-center gap-5">
                      <dl className="flex gap-5 text-right text-sm">
                        <div>
                          <dt className="sr-only">Flats</dt>
                          <dd className="font-semibold text-stone-900">{payload.flatCount ?? 0}</dd>
                          <dd className="text-xs text-stone-500">flats</dd>
                        </div>
                        <div>
                          <dt className="sr-only">Rooms</dt>
                          <dd className="font-semibold text-stone-900">{payload.roomCount ?? 0}</dd>
                          <dd className="text-xs text-stone-500">rooms</dd>
                        </div>
                        <div>
                          <dt className="sr-only">Rented</dt>
                          <dd className="font-semibold text-teal-800">{payload.rentedRoomCount ?? 0}</dd>
                          <dd className="text-xs text-stone-500">rented</dd>
                        </div>
                      </dl>
                      <button
                        type="button"
                        className={secondaryBtn}
                        onClick={(e) => {
                          // The row navigates on click; Edit must not follow it.
                          e.stopPropagation();
                          setEditingId(payload.id);
                        }}
                      >
                        Edit
                      </button>
                    </div>
                  </div>
                </div>
              )}
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}

export default HousesPage;
