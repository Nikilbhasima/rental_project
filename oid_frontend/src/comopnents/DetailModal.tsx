import { useEffect, useState } from "react"
import { field, primaryBtn, secondaryBtn } from "../lib/ui"
import { useFetchRoomById, useUpdateRoomPrice } from "../features/houses/houseQueries"
import toast from "react-hot-toast"


function DetailModal({roomId}:{roomId:number}) {
    const [rentPrice,setRentPrice]=useState<number>(0)
    const [editRent,setEditRent]=useState<boolean>(false)
    const [showCitizenship,setShowCitizehnship]=useState<boolean>(false)
    const {data:roomData}=useFetchRoomById(roomId)
    
    const [imageUrl,setImageUrl]=useState<string>("")
    useEffect(() => {
    if (roomData?.photos?.length) {
        setImageUrl(roomData?.photos[0])
        setRentPrice(roomData?.monthlyRent)
    }
    }, [roomData])

    const priceUpdateMutation=useUpdateRoomPrice()

    const handlePriceUpdate=()=>{
        priceUpdateMutation.mutate({rentPrice,roomId}, {
        onSuccess: () => {
        toast.success("Room price updated successfully");
        setEditRent(false);
        },
        onError: (error) => {
         toast.error(error.response?.data?.message ?? "Could not add house. Please try again.");
        },
        });
    }

    return (
        <section>
            {/* pricing part */}
            <div className="border border-stone-300 rounded-lg p-3 bg-stone-50 mb-4">
                    <div className="flex justify-between mb-2">
                        <div>
                            <p className="font-semi-bold">Monthly room price</p>
                            <p className="text-2xl font-semibold">Rs {roomData?.monthlyRent}</p>
                        </div>
                        <div>
                        {!editRent && (<button className={secondaryBtn} onClick={()=>setEditRent(!editRent)}>Change Price</button>
)}
                        </div>
                    </div>
                    {editRent && (          
                        <div className="mt-3 flex flex-wrap items-end gap-3">
                        <label>New Price (Rs)
                        <input type="number" className={field} value={rentPrice} name="rentPrice" onChange={(e)=>setRentPrice(Number(e.target.value))}/>
                        </label>
                        <button className={primaryBtn} onClick={handlePriceUpdate}>Save Price</button>
                        <button className={secondaryBtn} onClick={()=>setEditRent(!editRent)}>Cancel</button>
                    </div>)}

                    <p className=" mt-2 text-stone-500 text-xs">Rent due each month is created from this price. A new price applies to future months, and to this month if nothing has been paid on it yet. Past months do not change. Every change is saved in the Price history tab.</p>
            </div>
            <div>
                <div>
                    <img className="w-full rounded-lg object-fit object-center h-[40vh]" src={imageUrl} alt="room" />
                </div>
                <div className="flex gap-4 mt-4">
                    {roomData?.photos?.map((data)=>(<img
                    className={`w-[150px] rounded-lg ${imageUrl==data && " scale-115"} `}
                    src={data}
                    alt="room" 
                    onClick={()=>setImageUrl(data)}/>))} 
                </div>
            </div>
            <hr className="my-4 border-stone-300" />

            {roomData?.tenant!=null && (<>
                <div >
                <h1 className="font-semibold text-lg">Current Tenant</h1>
                <div className="grid grid-cols-2 gap-2 mt-3">
                <div>
                    <dt className="text-stone-500">Full Name</dt>
                    <dd className="font-medium">{roomData?.tenant?.fullName}</dd>
                </div>
                <div>
                    <dt className="text-stone-500">Phone</dt>
                    <dd className="font-medium">{roomData?.tenant?.phone}</dd>
                </div>
                <div>
                    <dt className="text-stone-500">Email</dt>
                    <dd className="font-medium">{roomData?.tenant?.email}</dd>
                </div>
                <div>
                    <dt className="text-stone-500">Moved In</dt>
                    <dd className="font-medium">{roomData?.tenant?.moveInDate}</dd>
                </div>
                <div>
                    <dt className="text-stone-500">Monthy rent</dt>
                    <dd className="font-medium">Rs {roomData?.monthlyRent}</dd>
                </div>
                <div>
                    <dt className="text-stone-500">Advance paid</dt>
                    <dd className="font-medium">Rs {roomData?.tenant?.advancePaid}</dd>
                </div>
                </div>
             
            </div>

            <p 
            className="my-3 text-stone-500 text-sm hover:underline"
            onClick={()=>setShowCitizehnship(!showCitizenship)}
            >Show Citizenship Card</p>
           {showCitizenship && (         
            <img 
            src={roomData?.tenant?.citizenshipCardUrl ?? undefined}
            alt="room"
            className="w-full rounded-lg h-[15rem] object-contain" />)}
            </>)}
        

        </section>
)
}


export default DetailModal