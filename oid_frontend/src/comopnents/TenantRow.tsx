import { secondaryBtn } from "../lib/ui"

function TenantRow({key}:{key:number}) {
    const roomList=[{flat:"flat 1",room:"Room 1"},{flat:"flat 2",room:"Room 2"}]
    // const roomList=[]
  return (
    <li key={key} className="rounded-lg border border-stone-200 bg-white p-4">
    <div className="flex justify-between">
    {/* left part */}
    <div className="flex flex-col gap-1">
    <div className="flex gap-3 items-center">
    <h1 className="font-medium">Nikil Bhasima</h1>    
    <span className={`rounded-full px-2.5 py-0.5 text-xs font-medium bg-teal-100 text-teal-800`}>Active</span>
    </div>
    <p className="text-sm text-stone-600">9808029931,nikil@yopmail.com</p>
    {roomList.length==0?<p className="text-sm text-stone-600">No room assigned</p>:
    <ul>
        {roomList.map((data,index)=>{
            return <li className="text-sm text-stone-600" key={index}>{data?.flat},{data?.room}</li>
        })}
    </ul>}
    <p className="text-xs text-stone-500">Citizenship Card: {true?"Uploaded":"No Uploaded"}</p>
    </div> 
    {/* right part    */}
    <div>
        <div  className="flex gap-3"><button className={secondaryBtn}>Assign more rooms</button>
        <button className={secondaryBtn}>Deactivate</button></div>
    </div>
    </div>
    </li>

  )
}

export default TenantRow