import { useFetchPriceHistory } from "../features/houses/houseQueries"

function PriceHistoryModal({roomId}:{roomId:number}) {
  const {data:priceHistory=[]}=useFetchPriceHistory(roomId)
  console.log("price history:",priceHistory)
  return (
    <div className="overflow-x-auto rounded border border-stone-200">
        <table className="w-full min-w-[520px] text-sm">
        <thead className="bg-stone-100 text-stone-600">
            <tr>
              <th className="px-3 py-2 text-left font-medium">Date changed</th>
              <th className="px-3 py-2 text-right font-medium">Old price</th>
              <th className="px-3 py-2 text-right font-medium">New price</th>
              <th className="px-3 py-2 text-right font-medium">Change</th>
            </tr>
          </thead>
            <tbody>
              {priceHistory?.map((data)=>{
                const increment=data.newPrice-data.oldPrice
                const incrementPrecentage=data.oldPrice!=null? (increment/data.oldPrice)*100 : 0
                return (
                  <tr key={data.id}>
                    <td className="px-3 py-2">{data.date}</td>
                    <td className="px-3 py-2 text-right">{data?.oldPrice!=null? `Rs ${data?.oldPrice}`:""}</td>
                    <td className="px-3 py-2 text-right">{data?.newPrice!=null? `Rs ${data?.newPrice}`:""}</td>
                    <td className={`px-3 py-2 text-right `}>+Rs {increment} (+{incrementPrecentage}%)</td>
                </tr>
              )
              })}

            </tbody>
        </table>
    </div>
  )
}

export default PriceHistoryModal