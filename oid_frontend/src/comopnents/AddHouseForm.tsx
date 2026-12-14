import { useState, type ChangeEvent } from "react";
import { field, primaryBtn } from "../lib/ui";

interface addHome{
    houseName:string;
    address:string;
}

interface HouseDetail{
    id:number;
    houseName:string;
    address:string;
    flatN:number;
    roomN:number;
}

const houseDetailData:HouseDetail[]=[
    {
    id:1,
    houseName:"Green House",
    address:"Baneshwor, Kathmandu",
    flatN:2,
    roomN:5
    },
    {
    id:2,
    houseName:"Green House",
    address:"Baneshwor, Kathmandu",
    flatN:2,
    roomN:5
    }
]

function AddHouseForm() {
    const [addHome,setHome]=useState<addHome>({
            houseName: "",
            address: "",
    })

    const handleFormChange=(e:ChangeEvent<HTMLInputElement>)=>{
        const {name,value}=e.target;
        setHome((prev)=>({...prev,[name]:value}))
    }

    const handleFormSubmit=()=>{
        console.log("display home data:",addHome)
        setTimeout(() => {
            setHome({
                houseName: "",
                address: "",
            });
        }, 1500);
    }

    const numberOfFlat=[1,2];
    // const numberOfFlat=[];

    
  return (
    <div className="border rounded-lg border-stone-200 p-5">
        <h2 className="font-semibold text-lg mb-3">Add a house</h2>
        <div className="flex flex-wrap items-end gap-3">
            <div>
            <label>House Name</label>
            <input type="text" name="houseName" className={field} value={addHome.houseName} onChange={handleFormChange}/>
            </div>
          <div>
            <label>House Name</label>
            <input type="text" name="address" className={field} value={addHome.address} onChange={handleFormChange}/>
            </div>
            <button className={primaryBtn} onClick={handleFormSubmit}>Add Home</button>
        </div>
        <hr className="my-3 border-stone-200"/>
        <div>
            <h1 className="font-semibold text-lg">Your Houses({houseDetailData.length})</h1>
            {numberOfFlat.length==0?<p className="text-sm text-stone-500">You have not added any room yet.</p>:
               <ul>
                {houseDetailData.map((data,index)=>( 
                    <li key={index} className="flex flex-wrap justify-between items-baseline  gap-x-4 py-2 text-sm"><span>{data?.houseName} 
                    <span className=" ml-2 text-stone-500">{data?.address}</span></span>
                    <span className="text-stone-600">{data?.flatN} flats, {data?.roomN} rooms</span>
                </li>))}
               </ul>
            }
        </div>
    </div>
  )
}

export default AddHouseForm