import { useState } from "react"
import { RentBadge } from "./RentBadge"

function TenantHistoryModal() {
  return (
    <div className="flex gap-4 flex-col">
        <PastTenant/>
         <PastTenant/>
        
    </div>
  )
}

function PastTenant(){
    const [pastBill,setPastBill]=useState<boolean>(false)

    
    return(
        <div className="border border-stone-300 rounded-lg p-3">
        <div className=" flex justify-between">
        <div>
            <h1 className="font-semibold">Anita KC</h1>
            <p className="text-sm text-stone-500 mt-2">9841000012, anitakc@gmail.com</p>
            <span className="mt-4 "><button className="text-sm text-stone-500 hover:underline hover:text-[blue]"  onClick={()=>setPastBill(!pastBill)}>View Payments</button></span>
        </div>
        <div><p className="font-light text-sm">1 Dec 2025 to 1 Jun 2026</p></div>
        </div>
        { pastBill && (<PastTenantBills/>)}
        </div>
    )
}

function PastTenantBills(){
    return (
    <div className="mt-3">
        {/* total bills */}
        <div>
        <h1 className=" font-semibold">Summary</h1>
        <table className="w-full min-w-[520px] text-sm mt-2">
            <thead className="bg-stone-100 text-stone-600">
                <tr>
                    <th className="px-3 py-2 text-left font-medium">Type</th>
                    <th  className="px-3 py-2 text-right font-medium">Total billed</th>
                    <th  className="px-3 py-2 text-right font-medium">Paid</th>
                    <th  className="px-3 py-2 text-right font-medium">Pending</th>
                </tr>
        
            </thead> 
                <tbody>
                <tr>
                    <td className="px-3 py-2">Electricity</td>
                    <td className="px-3 py-2 text-right">Rs 5000</td>
                    <td className="px-3 py-2 text-right">Rs 5000</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                </tr>
                <tr>
                    <td className="px-3 py-2">Water</td>
                    <td className="px-3 py-2 text-right">Rs 18,00</td>
                    <td className="px-3 py-2 text-right">Rs 18,00</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                </tr>
                <tr>
                    <td className="px-3 py-2">Total</td>
                    <td className="px-3 py-2 text-right">Rs 85,250</td>
                    <td className="px-3 py-2 text-right">Rs 85,250</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                </tr>
            </tbody>
        </table>
        </div>
        {/* room rents */}
        <div className="mt-6">
        <h1 className=" font-semibold">Room Rents</h1>
        <table className="w-full min-w-[520px] text-sm mt-2">
            <thead className="bg-stone-100 text-stone-600">
                <tr>
                    <th className="px-3 py-2 text-left font-medium">Month</th>
                    <th  className="px-3 py-2 text-right font-medium">Rent Due</th>
                    <th  className="px-3 py-2 text-right font-medium">Paid</th>
                    <th  className="px-3 py-2 text-right font-medium">Pending</th>
                    <th  className="px-3 py-2 text-right font-medium">Status</th>
                </tr>
            </thead> 
                <tbody>
                <tr>
                    <td className="px-3 py-2">Electricity</td>
                    <td className="px-3 py-2 text-right">Rs 5000</td>
                    <td className="px-3 py-2 text-right">Rs 5000</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className="px-3 py-2 text-right"><RentBadge due={100} paid={100}/></td>
                </tr>
                <tr>
                    <td className="px-3 py-2">Water</td>
                    <td className="px-3 py-2 text-right">Rs 18,00</td>
                    <td className="px-3 py-2 text-right">Rs 18,00</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className="px-3 py-2 text-right"><RentBadge due={100} paid={100}/></td>
                </tr>
                <tr>
                    <td className="px-3 py-2">Total</td>
                    <td className="px-3 py-2 text-right">Rs 85,250</td>
                    <td className="px-3 py-2 text-right">Rs 85,250</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className="px-3 py-2 text-right"><RentBadge due={100} paid={100}/></td>
                </tr>
            </tbody>
        </table>
        </div>
        {/* Electricity bills */}
        <div className="mt-6">
        <h1 className=" font-semibold">Electricity and Water Bills</h1>
        <table className="w-full min-w-[520px] text-sm mt-2">
            <thead className="bg-stone-100 text-stone-600">
                <tr>
                    <th className="px-3 py-2 text-left font-medium">Month</th>
                    <th  className="px-3 py-2 text-right font-medium">Electricity</th>
                    <th  className="px-3 py-2 text-right font-medium">Water</th>
                    <th  className="px-3 py-2 text-right font-medium">Total Billed</th>
                    <th  className="px-3 py-2 text-right font-medium">Paid</th>
                    <th  className="px-3 py-2 text-right font-medium">Pending</th>
                </tr>
            </thead> 
                <tbody>
                <tr>
                    <td className="px-3 py-2">Electricity</td>
                    <td className="px-3 py-2 text-right">Rs 5000</td>
                    <td className="px-3 py-2 text-right">Rs 5000</td>
                    <td className="px-3 py-2 text-right">Rs 5000</td>
                    <td className="px-3 py-2 text-right">Rs 5000</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                </tr>
                <tr>
                    <td className="px-3 py-2">Water</td>
                    <td className="px-3 py-2 text-right">Rs 18,00</td>
                    <td className="px-3 py-2 text-right">Rs 18,00</td>
                    <td className="px-3 py-2 text-right">Rs 5000</td>
                    <td className="px-3 py-2 text-right">Rs 5000</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                </tr>
                <tr>
                    <td className="px-3 py-2">Total</td>
                    <td className="px-3 py-2 text-right">Rs 85,250</td>
                    <td className="px-3 py-2 text-right">Rs 85,250</td>
                    <td className="px-3 py-2 text-right">Rs 5000</td>
                    <td className="px-3 py-2 text-right">Rs 5000</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                </tr>
            </tbody>
        </table>
        </div>
    </div>
    )
}

export default TenantHistoryModal