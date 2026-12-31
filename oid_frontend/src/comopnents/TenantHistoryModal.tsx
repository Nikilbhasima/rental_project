import { useState } from "react"
import { RentBadge } from "./RentBadge"
import { useFetchPastTenant } from "../features/houses/houseQueries"
import type { PastTenant } from "../features/houses/houseTypes"
import { useCurrentPaymentSummary } from "../features/payments/paymentQueries"

function TenantHistoryModal({roomId}:{roomId:number}) {
    const {data:pastTenantList=[]}=useFetchPastTenant(roomId)
  return (
    <div className="flex gap-4 flex-col">
        {pastTenantList.map((data)=>(
            <PastTenant pastTenant={data} roomId={roomId}/>
        ))}
    </div>
  )
}

function PastTenant({pastTenant,roomId}:{pastTenant:PastTenant,roomId:number}){
    const [pastBill,setPastBill]=useState<boolean>(false)

    
    return(
        <div className="border border-stone-300 rounded-lg p-3" key={pastTenant.id}>
        <div className=" flex justify-between">
        <div>
            <h1 className="font-semibold">{pastTenant.tenantName}</h1>
            <p className="text-sm text-stone-500 mt-2">{pastTenant.phone}, {pastTenant.email}</p>
            <span className="mt-4 "><button className="text-sm text-stone-500 hover:underline hover:text-[blue]"  onClick={()=>setPastBill(!pastBill)}>View Payments</button></span>
        </div>
        <div><p className="font-light text-sm">{pastTenant.startDate} to {pastTenant.endDate!=null?pastTenant.endDate:"-"}</p></div>
        </div>
        { pastBill && (<PastTenantBills roomId={roomId}/>)}
        </div>
    )
}

function PastTenantBills({roomId}:{roomId:number}){

      const { data} = useCurrentPaymentSummary(roomId);
      console.log("detaila:",data)
    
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
                    <td className="px-3 py-2">Rent</td>
                    <td className="px-3 py-2 text-right">Rs {data?.rent?.totalBilled}</td>
                    <td className="px-3 py-2 text-right">Rs {data?.rent?.paid}</td>
                    <td className="px-3 py-2 text-right">Rs {data?.rent?.pending}</td>
                </tr>
                <tr>
                    <td className="px-3 py-2">Electricity</td>
                    <td className="px-3 py-2 text-right">Rs {data?.electricity?.totalBilled}</td>
                    <td className="px-3 py-2 text-right">Rs {data?.electricity?.paid}</td>
                    <td className="px-3 py-2 text-right">Rs {data?.electricity?.pending}</td>
                </tr>
                 <tr>
                    <td className="px-3 py-2">Water</td>
                    <td className="px-3 py-2 text-right">Rs {data?.water?.totalBilled}</td>
                    <td className="px-3 py-2 text-right">Rs {data?.water?.paid}</td>
                    <td className="px-3 py-2 text-right">Rs {data?.water?.pending}</td>
                </tr>
                <tr>
                    <td className="px-3 py-2">Total</td>
                    <td className="px-3 py-2 text-right">Rs {data?.total?.totalBilled}</td>
                    <td className="px-3 py-2 text-right">Rs {data?.total?.paid}</td>
                    <td className="px-3 py-2 text-right">Rs {data?.total?.pending}</td>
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
                {data?.monthlyRent?.map((data)=>(
                <tr key={data.id}>
                    <td className="px-3 py-2">{data.month}</td>
                    <td className="px-3 py-2 text-right">Rs {data.rentDue}</td>
                    <td className="px-3 py-2 text-right">Rs {data.paid}</td>
                    <td className="px-3 py-2 text-right">Rs {data.pending}</td>
                    <td className="px-3 py-2 text-right"><RentBadge due={data.rentDue} paid={data.paid}/></td>
                </tr>
                ))}
              
        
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
                {data?.payments?.map((data)=>{
                const totalBill=(data?.electricity!=null?Number(data?.electricity?.amount):0)+(data?.water!=null?Number(data?.water?.amount):0);
                const totalPaidAmount=(data?.electricity!=null?Number(data?.electricity?.paidAmount):0)+(data?.water!=null?Number(data?.water?.paidAmount):0);
                const pendingAmout=totalBill-totalPaidAmount;
                return(
                    <tr key={data.id}>
                        <td className="px-3 py-2">{data.month}</td>
                        <td className="px-3 py-2 text-right">{data?.electricity!=null? `Rs ${data?.electricity?.amount}`:"-"}  </td>
                        <td className="px-3 py-2 text-right">{data?.water!=null?`Rs ${data?.water?.amount}`:"-"}  </td>
                        <td className="px-3 py-2 text-right">Rs {totalBill}</td>
                        <td className="px-3 py-2 text-right">Rs {totalPaidAmount}</td>
                        <td className="px-3 py-2 text-right">Rs {pendingAmout}</td>
                    </tr>
                )}    
              )}
            </tbody>
        </table>
        </div>
    </div>
    )
}

export default TenantHistoryModal