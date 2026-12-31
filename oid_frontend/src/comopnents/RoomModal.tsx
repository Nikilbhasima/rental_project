import { useState } from "react";
import StatusBadge from "./StatusBadge"
import PaymentsTab from "./PaymentsTab";
import DetailModal from "./DetailModal";
import PaymentHistoryModal from "./PaymentHistoryModal";
import TenantHistoryModal from "./TenantHistoryModal";
import PriceHistoryModal from "./PriceHistoryModal";

type Tab = "details" | "payments" | "roomPayments" | "prices" | "history";

type RoomModalProps = {
    handleModalOpenClose: () => void;
    roomId: number;
};


function RoomModal({
    handleModalOpenClose,
    roomId
}: RoomModalProps) {
    const tab:{id:Tab,label:string,show:boolean}[]=[{
        id:"details",
        label:"Details",
        show:true
    },
    {
        id:"payments",
        label:"Current Payment",
        show:true
    },
    {
        id:"prices",
        label:"Price History",
        show:true
    },
    {
        id:"history",
        label:"Past tenants",
        show:true
    },
    {
        id:"roomPayments",
        label:"Payment history",
        show:true
    }]

    const [tabNav,setTabNav]=useState<Tab>("details")
  return (
    <div role="dialog"  className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-4">
        <div className="bg-white rounded-lg p-4 w-[800px] h-[90vh] overflow-y-auto relative">  
            <div className="flex justify-between mb-3 sticky top-0 bg-white pb-1">
                <div className="flex items-center">
                    <h1 className="mr-3">Room 101</h1>
                      <StatusBadge status={"rented"}/>   
                </div>
            <button 
            onClick={handleModalOpenClose} 
            className="text-sm text-stone-600 hover:text-stone-900">Close</button>
            </div>   
             <div className="flex gap-3 mb-4">
            {tab.map((data,index)=>(<p key={index} 
            onClick={()=>setTabNav(data.id)} 
            className={`text-sm ${tabNav==data.id && "font-semibold underline"}`}>{data.label}</p> ))}
            </div> 
            {tabNav == "details" && <DetailModal roomId={roomId}/>}   
            {tabNav == "payments" && <PaymentsTab roomId={roomId}/>}   
            {tabNav == "roomPayments" && <PaymentHistoryModal/>}   
            {tabNav == "prices" && <PriceHistoryModal roomId={roomId}/>}   
            {tabNav == "history" && <TenantHistoryModal roomId={roomId}/>}   
        </div>
    </div>
  )
}

export default RoomModal




