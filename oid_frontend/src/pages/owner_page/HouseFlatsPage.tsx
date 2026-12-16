import { useNavigate, useParams } from "react-router"

interface Flat{
  id:number;
  name:string;
  rooms:number;
  tenants:number
}

const flatDetail:Flat[]=[{
  id:1,
  name:"Flat 1",
  rooms:2,
  tenants:1
},
{
  id:2,
  name:"Flat 2",
  rooms:2,
  tenants:2
}]
function HouseFlatsPage() {
  const navigate = useNavigate()
  const useParam=useParams()
  console.log("path variable data:",useParam.houseId)
  return (
    <div>
        <p className="text-sm mb-2 hover:underline" onClick={()=>navigate(-1)}>Back to houses</p>
        <h1 className="text-2xl mb-1 font-semibold">Green View House</h1>
        <p className="text-sm text-stone-500 mb-2">Baneshwor, Kathmandu</p>

        <ul  className="space-y-3">
          {flatDetail.map((data)=>(
            <li 
            onClick={()=>navigate(`/houses/:houseId/flats/1`)}
            className="border border-stone-400 rounded-lg p-4 flex justify-between" key={data.id}>
           <p>{data.name}</p> 
           <p className="text-stone-400 text-sm">2 rooms, 1 rented</p>
            </li>))}
        </ul>

    </div>
  )
}

export default HouseFlatsPage