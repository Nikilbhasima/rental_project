import { useState, type ChangeEvent, type FormEvent } from "react";
import { field, primaryBtn, secondaryBtn } from "../lib/ui"
import { RentBadge } from "./RentBadge"

type UtilityType="WATER" | "ELECTRICITY";

interface updateRentDue{
    id: number | null;
    amount: number | null;
}

interface updateUtilityDue{
  utilityType:UtilityType ,
  amount: number,
  type:string,
  currentDate?:string,
}

function PaymentsTab() {

    const [paymentDue,setPaymentDue]=useState<updateRentDue>({
        id:null,
        amount:null
    })
    
    const [utilityDue,setUtilityDue]=useState<updateUtilityDue>({
      utilityType:"WATER",
      amount:0,
      type:""
    })

    const [amount,setAmount]=useState<number>(0)

    const [updateUtilityBill,setUpdateUtilityBill]=useState<boolean>(true)

    const [addBill,setAddBill]=useState<boolean>(false)

    const [currentValue,setCurrentValue]=useState<number>(0)

    const [selectedUtility,setSelectedUtility]=useState<UtilityType>()


    const handleChange = (e: ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
        const { name, value } = e.target;

        setPaymentDue((prev) => ({
            ...prev,
            [name]: value === "" ? null : Number(value)
        }));
    }

    const handleUtilityChange=(e:ChangeEvent<HTMLInputElement | HTMLSelectElement>)=>{
      const {name,value}=e.target;
      setUtilityDue((prev)=>({...prev,[name]:value}))
    }

    const handleSubmit=(e:FormEvent<HTMLFormElement>)=>{
      e.preventDefault()
      console.log(paymentDue)
    }



    const handleAddUtility=(utilityType:string,action:string="save")=>{
      const currentDate = new Date().toISOString().split("T")[0];
      console.log(currentDate);
      console.log("utility type:",utilityDue)
      setUtilityDue((prev)=>({...prev,type:utilityType,currentDate:currentDate}))
      console.log("utility type:",utilityDue)
      console.log("action type",action)
    }
    
  return (
    <>
        <section className="space-y-8">
            <div>
                <p className="text-stone-500 text-sm mb-2">Payments by Ram Sharma, since 1 Mar 2026</p>
                <div>
                    <h1 className="font-semibold text-lg mb-2">Summary</h1>
                    <div className="overflow-x-auto rounded border border-stone-200">
                <table className="w-full min-w-[480px] text-sm">
                    <thead className="bg-stone-100 text-stone-600">
                    <tr>
                        <th className="px-3 py-2 text-left font-medium">Type</th>
                        <th className="px-3 py-2 text-right font-medium">Total billed</th>
                        <th className="px-3 py-2 text-right font-medium">Paid</th>
                        <th className="px-3 py-2 text-right font-medium">Pending</th>
                    </tr>
                    </thead>
                    <tbody>
                        <tr className={`border-t border-stone-200`}>
                            <td className="px-3 py-2">Room rent</td>
                            <td className="px-3 py-2 text-right">Rs 120,000</td>
                            <td className="px-3 py-2 text-right">RS 102,000</td>
                            <td className={`px-3 py-2 text-right font-medium text-teal-700`}>Rs 18,000</td>
                        </tr>
                        <tr className={`border-t border-stone-200`}>
                            <td className="px-3 py-2">Electricity</td>
                            <td className="px-3 py-2 text-right">Rs 7,780</td>
                            <td className="px-3 py-2 text-right">RS 7000</td>
                            <td className={`px-3 py-2 text-right font-medium text-teal-700`}>Rs 780</td>
                        </tr>
                        <tr className={`border-t border-stone-200`}>
                            <td className="px-3 py-2">Water</td>
                            <td className="px-3 py-2 text-right">Rs 2,400</td>
                            <td className="px-3 py-2 text-right">RS 2,400</td>
                            <td className={`px-3 py-2 text-right font-medium text-teal-700`}>Rs 0</td>
                        </tr>
                            <tr className={`border-t border-stone-200 bg-stone-50 font-semibold`}>
                            <td className="px-3 py-2">Total</td>
                            <td className="px-3 py-2 text-right">Rs 130,180</td>
                            <td className="px-3 py-2 text-right">RS 111,400</td>
                            <td className={`px-3 py-2 text-right font-medium  text-red-700`}>Rs 18,780</td>
                        </tr>
                    </tbody>
                </table>
                </div>
                </div>
            </div>
        </section>
        {/* rent section */}
        <section >
        <h1 className="font-medium text-lg my-3">Room rent</h1>
        <div className="border border-stone-200 rounded-lg p-3 mb-4">
            <p className="text-sm font-semibold mb-2">Record rent paid bu tenant</p>
            <form className="flex gap-3 flex-wrap items-end"  onSubmit={handleSubmit}>
                <label className="block text-sm" >
                    Month
                <select
                    className={`${field} w-60`}
                    onChange={handleChange}
                    value={paymentDue.id ?? ""}
                    name="id"
                >
                    <option value="">Select month</option>
                    <option value="1">Nov 2026 (pending Rs.6000)</option>
                    <option value="2">Dec 2026 (pending Rs.12000)</option>
                </select>
                </label>
                <label className="block text-sm">
                    Amount received (Rs.)
                    <input type="number" className={field} onChange={handleChange} value={paymentDue.amount} name="amount"/>
                </label>
                <button className={primaryBtn}>Record Payment</button>
            </form>
        </div>
        <div className="overflow-x-auto rounded border border-stone-200">
          <table className="w-full min-w-[560px] text-sm">
            <thead className="bg-stone-100 text-stone-600">
              <tr>
                <th className="px-3 py-2 text-left font-medium">Month</th>
                <th className="px-3 py-2 text-right font-medium">Rent due</th>
                <th className="px-3 py-2 text-right font-medium">Paid</th>
                <th className="px-3 py-2 text-right font-medium">Pending</th>
                <th className="px-3 py-2 text-right font-medium">Status</th>
              </tr>
            </thead>
            <tbody>
                  <tr className="border-t border-stone-200">
                    <td className="px-3 py-2">Dec 2026</td>
                    <td className="px-3 py-2 text-right">Rs 12,000</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className={`px-3 py-2 text-right font-medium text-teal-700`}>Rs 12,000</td>
                    <td className="px-3 py-2 text-right"><RentBadge due={100} paid={100}/></td>
                  </tr>
                    <tr className="border-t border-stone-200">
                    <td className="px-3 py-2">Nov 2026</td>
                    <td className="px-3 py-2 text-right">Rs 12,000</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className={`px-3 py-2 text-right font-medium text-teal-700`}>Rs 12,000</td>
                    <td className="px-3 py-2 text-right"><RentBadge due={100} paid={100}/></td>
                  </tr>
                    <tr className="border-t border-stone-200">
                    <td className="px-3 py-2">Oct 2026</td>
                    <td className="px-3 py-2 text-right">Rs 12,000</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className={`px-3 py-2 text-right font-medium text-teal-700`}>Rs 12,000</td>
                    <td className="px-3 py-2 text-right"><RentBadge due={100} paid={100}/></td>
                  </tr>
                    <tr className="border-t border-stone-200">
                    <td className="px-3 py-2">Dec 2026</td>
                    <td className="px-3 py-2 text-right">Rs 12,000</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className={`px-3 py-2 text-right font-medium text-teal-700`}>Rs 12,000</td>
                    <td className="px-3 py-2 text-right"><RentBadge due={100} paid={100}/></td>
                  </tr>
                    <tr className="border-t border-stone-200">
                    <td className="px-3 py-2">Nov 2026</td>
                    <td className="px-3 py-2 text-right">Rs 12,000</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className={`px-3 py-2 text-right font-medium text-teal-700`}>Rs 12,000</td>
                    <td className="px-3 py-2 text-right"><RentBadge due={100} paid={100}/></td>
                  </tr>
                    <tr className="border-t border-stone-200">
                    <td className="px-3 py-2">Oct 2026</td>
                    <td className="px-3 py-2 text-right">Rs 12,000</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className={`px-3 py-2 text-right font-medium text-teal-700`}>Rs 12,000</td>
                    <td className="px-3 py-2 text-right"><RentBadge due={100} paid={100}/></td>
                  </tr>
            </tbody>
          </table>
        </div>
        </section>
        {/* utility section */}
        <section>
        <h1 className="font-semibold text-lg my-3">Electricity and water bills</h1>
   
         <div className="overflow-x-auto rounded border border-stone-200">
          <table className="w-full min-w-[640px] text-sm">
            <thead className="bg-stone-100 text-stone-600">
              <tr>
                <th className="px-3 py-2 text-left font-medium">Month</th>
                <th className="px-3 py-2 text-right font-medium">Electricity</th>
                <th className="px-3 py-2 text-right font-medium">Water</th>
                <th className="px-3 py-2 text-right font-medium">Total billed</th>
                <th className="px-3 py-2 text-right font-medium">Paid</th>
                <th className="px-3 py-2 text-right font-medium">Pending</th>
              </tr>
            </thead>
            <tbody>
              <tr className="border-t border-stone-200">
                <td className="px-3 py-2">Dec 2026</td>
                <td className="px-3 py-2 text-right">
                  <button
                   onClick={()=>{
                    setAddBill(!addBill)
                  }}
                    className="rounded px-1 text-teal-800 hover:bg-stone-100 hover:underline"
                    >
                    + Add
                  </button>
                </td>
                <td className="px-3 py-2 text-right">
                  <button
                    onClick={()=>{
                    setAddBill(!addBill)
                  }}
                    className="rounded px-1 text-teal-800 hover:bg-stone-100 hover:underline"
                    >
                    + Add
                  </button>
                </td>
                <td className="px-3 py-2 text-right font-medium">Rs 780</td>
                <td className="px-3 py-2 text-right" ><button onClick={()=> setUpdateUtilityBill(!updateUtilityBill)}>Rs 780</button></td>
                <td className={`px-3 py-2 text-right font-medium text-teal-700`} ><button onClick={()=> setUpdateUtilityBill(!updateUtilityBill)}>Rs 780</button></td>
              </tr>
              <tr className="border-t border-stone-200">
                <td className="px-3 py-2">Dec 2026</td>
                <td className="px-3 py-2 text-right">
                  <button onClick={()=>{
                   
                    setUpdateUtilityBill(!updateUtilityBill)
                    setSelectedUtility("WATER")
                    setCurrentValue(780)
                  } }>Rs 780</button>
                </td>
                <td className="px-3 py-2 text-right">
                <button onClick={()=> {
            
                    setUpdateUtilityBill(!updateUtilityBill)
                    setSelectedUtility("ELECTRICITY")
                     setCurrentValue(780)
                  } }>Rs 780</button>
                </td>
                <td className="px-3 py-2 text-right font-medium">Rs 780</td>
                <td className="px-3 py-2 text-right">Rs 780</td>
                <td className={`px-3 py-2 text-right font-medium text-teal-700`}>Rs 780</td>
              </tr>
                    <tr className="border-t border-stone-200">
                <td className="px-3 py-2">Dec 2026</td>
                <td className="px-3 py-2 text-right">
                  Rs 780
                </td>
                <td className="px-3 py-2 text-right">
                  Rs 780
                </td>
                <td className="px-3 py-2 text-right font-medium">Rs 780</td>
                <td className="px-3 py-2 text-right">Rs 780</td>
                <td className={`px-3 py-2 text-right font-medium text-teal-700`}>Rs 780</td>
              </tr>
            </tbody>
          </table>
        </div>
        
        {!updateUtilityBill && (
        <div className="rounded-lg border border-stone-300 mt-4 p-3">
          <h3 className="font-medium">Nov 2026,{selectedUtility} Bill (unpaid)</h3>
          <div className="flex items-end gap-3 mt-3">
            <label>
              Amount (Rs)
              <input type="number" className={field} value={currentValue} onChange={(e:ChangeEvent<HTMLInputElement>)=>(setAmount(Number(e.target.value)))}/>
            </label>
            <button className={primaryBtn}>Save Amount</button>
            <button className={secondaryBtn}>Mark Paid</button>
            <button
            onClick={()=>setUpdateUtilityBill(!updateUtilityBill)}
             className="px-2 py-2 text-sm text-stone-600 hover:text-stone-900">Close</button>
          </div>
        </div>
        )}

        {addBill && (    
           <div className="bg-white border border-stone-300 p-3 rounded-lg mb-3 mt-4">
            <p className="font-semibold mb-3">Add bill for Dec 2026</p>
            {/* this form adds current dates bills */}
            <div className="flex flex-wrap items-end gap-3">
                <label className="block text-sm">
                    Bill
                    <select className={field} value={utilityDue.utilityType} name="utilityType" onChange={handleUtilityChange}>
                        <option value="null" >Choose a Utility</option>
                        <option value="WATER">Water</option>
                        <option value="ELECTRICITY">Electricity</option>
                    </select>
                </label>
                <label className="block text-sm">
                  Amount received (Rs)
                  <input type="number" className={field} value={utilityDue.amount} name="amount" onChange={handleUtilityChange}/>
                </label>
                <button className="rounded-md bg-red-700 px-4 py-2 text-sm font-medium text-white hover:bg-red-800 disabled:opacity-60"
                onClick={()=>handleAddUtility("add","save")}>Add</button>
                <button className={primaryBtn} onClick={()=>handleAddUtility("paid","save")}>Paid</button>
                <button
                onClick={()=>setAddBill(!addBill)}
                className="px-2 py-2 text-sm text-stone-600 hover:text-stone-900">Close</button>
            </div>
        </div>)}

    </section>
    </>

  )
}

export default PaymentsTab