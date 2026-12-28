import { useNavigate } from "react-router";
import { useHouses } from "../../features/houses/houseQueries";

function HousesPage() {
  const navigate = useNavigate();

  const { data: houseList = [] } = useHouses();

  return (
    <section>
      <h1 className="font-semibold mb-6 text-2xl">Your houses</h1>
      <ul className="space-y-3">
        {houseList.map((payload) => (
          <li key={payload.id}>
            <div
              onClick={() => navigate(`/houses/${payload?.id}/${payload?.name}/${payload.address}`)}
              className="border border-stone-200 rounded-lg p-4 flex justify-between items-center hover:border-teal-600 focus-visible:outline-2 focus-visible:outline-teal-700"
            >
              <div>
                <h2 className="text-lg font-medium">{payload.name}</h2>
                <p className="text-sm text-stone-600">{payload.address}</p>
              </div>
              <p className="text-right text-sm text-stone-600">
                {payload.flatCount ? payload.flatCount : 0} flats,
                {payload.roomCount ? payload.roomCount : 0} rooms,
                <br /> {payload?.rentedRoomCount ? payload?.rentedRoomCount : 0} rented
              </p>
            </div>
          </li>
        ))}
      </ul>
    </section>
  );
}

export default HousesPage;
