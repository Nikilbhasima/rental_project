import { useNavigate, useParams } from "react-router"
import { useFlats } from "../../features/houses/houseQueries";

function HouseFlatsPage() {
  const navigate = useNavigate()
  const useParam=useParams()
  console.log("path variable data:",useParam.houseId)

  const {data:flatList=[]}=useFlats(Number(useParam.houseId))
  return (
    <div>
        <p className="text-sm mb-2 hover:underline" onClick={()=>navigate(-1)}>Back to houses</p>
        <h1 className="text-2xl mb-1 font-semibold">{useParam?.houseName}</h1>
        <p className="text-sm text-stone-500 mb-2">{useParam?.location}</p>

        <ul  className="space-y-3">
          {flatList.map((data)=>(
            <li 
            onClick={()=>navigate(`/houses/houseId/flats/${data.id}/${data.name}`)}
            className="border border-stone-400 rounded-lg p-4 flex justify-between" key={data.id}>
           <p>{data.name}</p> 
           <p className="text-stone-400 text-sm">{data.roomCount?data.roomCount:0} rooms, {data.rentedRoomCount?data.rentedRoomCount:0} rented</p>
            </li>))}
        </ul>

    </div>
  )
}

export default HouseFlatsPage