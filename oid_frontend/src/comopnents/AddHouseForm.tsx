import { useState, type ChangeEvent } from "react";
import { card, field, primaryBtn, secondaryBtn, sectionTitle } from "../lib/ui";
import type { CreateHouse } from "../features/houses/houseTypes";
import { useCreateHouse, useHouses } from "../features/houses/houseQueries";
import EditHouseForm from "./EditHouseForm";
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
    const [editingId,setEditingId]=useState<number|null>(null)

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
    <div className={`${card} p-6`}>
        <h2 className={`${sectionTitle} mb-4`}>Add a house</h2>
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
        <hr className="my-5 border-stone-200"/>
        <div>
            <h2 className="text-lg font-semibold text-stone-900">Your houses <span className="font-normal text-stone-500">({propertyList.length})</span></h2>
            {propertyList.length==0?<p className="mt-2 text-sm text-stone-500">No houses yet — add your first house above.</p>:
               <ul className="mt-3 space-y-2">
                {propertyList.map((data,index)=>(
                    <li key={data?.id ?? index} className="text-sm">
                    {editingId===data?.id ? (
                        <div className="rounded-xl border border-teal-200 bg-teal-50/40 p-4">
                            <EditHouseForm house={data} onCancel={()=>setEditingId(null)}/>
                        </div>
                    ):(
                        <div className="flex flex-wrap justify-between items-center gap-x-4 gap-y-2 rounded-xl border border-stone-200 bg-stone-50/60 px-4 py-3">
                            <span><span className="font-medium text-stone-900">{data?.name}</span>
                            <span className="ml-2 text-stone-500">{data?.address}</span></span>
                            <span className="flex items-center gap-3">
                                <span className="text-stone-500">{data?.flatCount} flats, {data?.roomCount} rooms</span>
                                <button type="button" className={secondaryBtn} onClick={()=>setEditingId(data.id)}>Edit</button>
                            </span>
                        </div>
                    )}
                </li>))}
               </ul>
            }
        </div>
    </div>
  )
}

export default AddHouseForm