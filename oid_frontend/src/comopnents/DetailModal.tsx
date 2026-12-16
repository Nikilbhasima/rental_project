import { useState } from "react"
import { field, primaryBtn, secondaryBtn } from "../lib/ui"


function DetailModal() {
    const [rentPrice,setRentPrice]=useState<number>(0)
    const [editRent,setEditRent]=useState<boolean>(false)
    const [showCitizenship,setShowCitizehnship]=useState<boolean>(false)
    return (
        <section>
            {/* pricing part */}
            <div className="border border-stone-300 rounded-lg p-3 bg-stone-50 mb-4">
                    <div className="flex justify-between mb-2">
                        <div>
                            <p className="font-semi-bold">Monthly room price</p>
                            <p className="text-2xl font-semibold">Rs 12,000</p>
                        </div>
                        <div>
                        {!editRent && (<button className={secondaryBtn} onClick={()=>setEditRent(!editRent)}>Change Price</button>
)}
                        </div>
                    </div>
                    {editRent && (          
                        <form className="mt-3 flex flex-wrap items-end gap-3">
                        <label>New Price (Rs)
                        <input type="number" className={field} value={rentPrice} name="rentPrice" onChange={(e)=>setRentPrice(Number(e.target.value))}/>
                        </label>
                        <button className={primaryBtn}>Save Price</button>
                        <button className={secondaryBtn} onClick={()=>setEditRent(!editRent)}>Cancel</button>
                    </form>)}

                    <p className=" mt-2 text-stone-500 text-xs">Rent due each month is created from this price. A new price applies to future months, and to this month if nothing has been paid on it yet. Past months do not change. Every change is saved in the Price history tab.</p>
            </div>
            <div>
                <div>
                    <img className="w-full rounded-lg object-fit object-center" src="/room.png" alt="room" />
                </div>
                <div className="flex gap-4 mt-4">
                    <img className="w-[150px] rounded-lg" src="/room.png" alt="room" />
                    <img className="w-[150px] rounded-lg" src="/room.png" alt="room" />
                </div>
            </div>
            <hr className="my-4 border-stone-300" />
            <div >
                <h1 className="font-semibold text-lg">Current Tenant</h1>
                <div className="grid grid-cols-2 gap-2 mt-3">
                <div>
                    <dt className="text-stone-500">Full Name</dt>
                    <dd className="font-medium">Ram Sharma</dd>
                </div>
                <div>
                    <dt className="text-stone-500">Phone</dt>
                    <dd className="font-medium">9841000001</dd>
                </div>
                <div>
                    <dt className="text-stone-500">Email</dt>
                    <dd className="font-medium">ram.sharma@gmail.com</dd>
                </div>
                <div>
                    <dt className="text-stone-500">Moved In</dt>
                    <dd className="font-medium">1 Mar 2026</dd>
                </div>
                <div>
                    <dt className="text-stone-500">Monthy rent</dt>
                    <dd className="font-medium">Rs 12,000</dd>
                </div>
                <div>
                    <dt className="text-stone-500">Advance paid</dt>
                    <dd className="font-medium">Rs 24000</dd>
                </div>
                </div>
             
            </div>

            <p 
            className="my-3 text-stone-500 text-sm hover:underline"
            onClick={()=>setShowCitizehnship(!showCitizenship)}
            >Show Citizenship Card</p>
           {showCitizenship && (         
            <img 
            src="/room.png" 
            alt="room"
            className="w-full rounded-lg" />)}

        </section>
)
}


export default DetailModal