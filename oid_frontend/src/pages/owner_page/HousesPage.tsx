import { useNavigate } from "react-router";

interface HouseDetail{
    id:number;
    name:string;
    address:string;
    flat:number;
    rooms:number;
    tenants:number;
}

const listOfHouse:HouseDetail[]=[
    {
        id:1,
        name:"Green View House",
        address:"Baneshwor, Kathmandu",
        flat:3,
        rooms:5,
        tenants:2
    },
        {
        id:2,
        name:"Lake Side House",
        address:"Lakeside, Pokhara",
        flat:2,
        rooms:2,
        tenants:1
    }
]

function HousesPage() {
    const navigate=useNavigate()


  return (
   <section>
    <h1 className="font-semibold mb-6 text-2xl">Your houses</h1>
    <ul className="space-y-3">
        {listOfHouse.map((data)=>(       
        <li key={data.id}>
        <div 
        onClick={()=>navigate(`/houses/${1}`)}
        className="border border-stone-200 rounded-lg p-4 flex justify-between items-center hover:border-teal-600 focus-visible:outline-2 focus-visible:outline-teal-700"> 
        <div>
             <h2 className="text-lg font-medium">{data.name}</h2>
            <p className="text-sm text-stone-600">{data.address}</p>
        </div>

         <p className="text-right text-sm text-stone-600">
            {data.flat} flats, {data.rooms} rooms,<br/> {data.tenants} rented
        </p>
        </div>
        </li>))}

    </ul>
   </section>
  )
}

export default HousesPage