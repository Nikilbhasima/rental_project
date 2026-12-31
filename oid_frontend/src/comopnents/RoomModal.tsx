import { useState } from "react";
import StatusBadge from "./StatusBadge"
import PaymentsTab from "./PaymentsTab";
import DetailModal from "./DetailModal";
import PaymentHistoryModal from "./PaymentHistoryModal";
import TenantHistoryModal from "./TenantHistoryModal";
import PriceHistoryModal from "./PriceHistoryModal";
import { useFetchRoomById } from "../features/houses/houseQueries";

type Tab = "details" | "payments" | "roomPayments" | "prices" | "history";

type RoomModalProps = {
    handleModalOpenClose: () => void;
    roomId: number;
};


function RoomModal({
    handleModalOpenClose,
    roomId
}: RoomModalProps) {
    const { data: roomData } = useFetchRoomById(roomId);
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
    <div role="dialog" aria-modal="true" aria-label={`${roomData?.name ?? "Room"} details`} className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4" onClick={handleModalOpenClose}>
        <div className="relative flex max-h-[90vh] w-full max-w-3xl flex-col overflow-hidden rounded-2xl bg-white shadow-xl" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between gap-3 border-b border-stone-200 px-5 py-4">
                <div className="flex items-center gap-3">
                    <h2 className="text-xl font-semibold text-stone-900">{roomData?.name ?? "Room"}</h2>
                      <StatusBadge status={roomData?.status ?? "vacant"}/>
                </div>
            <button
            type="button"
            onClick={handleModalOpenClose}
            className="rounded-lg border border-stone-300 bg-white px-3 py-1.5 text-sm font-medium text-stone-700 shadow-sm transition hover:border-teal-600 hover:text-teal-800 focus-visible:outline-2 focus-visible:outline-teal-700">Close</button>
            </div>
            <div className="overflow-y-auto px-5 py-4">
             <div role="tablist" aria-label="Room sections" className="mb-5 flex flex-wrap gap-2">
            {tab.map((data,index)=>{
                const active = tabNav === data.id;
                return (
                <button key={index}
                type="button"
                role="tab"
                aria-selected={active}
                onClick={()=>setTabNav(data.id)}
                className={`rounded-full border px-3.5 py-1.5 text-sm font-medium shadow-sm transition focus-visible:outline-2 focus-visible:outline-teal-700 ${
                    active
                        ? "border-teal-700 bg-teal-700 text-white"
                        : "border-stone-300 bg-white text-stone-700 hover:border-teal-600 hover:text-teal-800"
                }`}>{data.label}</button>
                );
            })}
            </div>
            {tabNav == "details" && <DetailModal roomId={roomId}/>}
            {tabNav == "payments" && <PaymentsTab roomId={roomId}/>}
            {tabNav == "roomPayments" && <PaymentHistoryModal roomId={roomId}/>}
            {tabNav == "prices" && <PriceHistoryModal roomId={roomId}/>}
            {tabNav == "history" && <TenantHistoryModal roomId={roomId}/>}
            </div>
        </div>
    </div>
  )
}

export default RoomModal
