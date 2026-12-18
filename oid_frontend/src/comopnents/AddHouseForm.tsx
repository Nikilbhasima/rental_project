import { useState, type ChangeEvent } from "react";
import { field, primaryBtn } from "../lib/ui";
import type { CreateHouse } from "../features/houses/houseTypes";
import { useCreateHouse, useHouses } from "../features/houses/houseQueries";
import toast from "react-hot-toast";


function AddHouseForm() {
    const [addHome,setHome]=useState<CreateHouse>({
            name: "",
            address: "",
    })

    const handleFormChange=(e:ChangeEvent<HTMLInputElement>)=>{
        const {name,value}=e.target;
        setHome((prev)=>({...prev,[name]:value}))
    }

    const createHouseMutation = useCreateHouse();

    const { data: propertyList=[] } = useHouses();

    const handleFormSubmit = () => {
        createHouseMutation.mutate(addHome, {
        // response is CreatedHouse (envelope unwrapped in houseApi), so toast
        // a fixed string; error is AxiosError-typed via useCreateHouse generics.
        onSuccess: () => {
            toast.success("House added successfully");
            setHome({
            name: "",
            address: "",
            });
        },
        onError: (error) => {
         toast.error(error.response?.data?.message ?? "Could not add house. Please try again.");
        },
        });

    };

    
  return (
    <div className="border rounded-lg border-stone-200 p-5">
        <h2 className="font-semibold text-lg mb-3">Add a house</h2>
        <div className="flex flex-wrap items-end gap-3">
            <div>
            <label>House Name</label>
            <input type="text" name="name" className={field} value={addHome.name} onChange={handleFormChange}/>
            </div>
          <div>
            <label>Address</label>
            <input type="text" name="address" className={field} value={addHome.address} onChange={handleFormChange}/>
            </div>
            <button className={primaryBtn} onClick={handleFormSubmit}>Add Home</button>
        </div>
        <hr className="my-3 border-stone-200"/>
        <div>
            <h1 className="font-semibold text-lg">Your Houses({propertyList.length})</h1>
            {propertyList.length==0?<p className="text-sm text-stone-500">You have not added any room yet.</p>:
               <ul>
                {propertyList.map((data,index)=>( 
                    <li key={index} className="flex flex-wrap justify-between items-baseline  gap-x-4 py-2 text-sm"><span>{data?.name} 
                    <span className=" ml-2 text-stone-500">{data?.address}</span></span>
                    <span className="text-stone-600">{data?.flatCount} flats, {data?.roomCount} rooms</span>
                </li>))}
               </ul>
            }
        </div>
    </div>
  )
}

export default AddHouseForm