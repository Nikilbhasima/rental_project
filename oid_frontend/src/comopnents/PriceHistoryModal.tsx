
function PriceHistoryModal() {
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
                <tr>
                    <td className="px-3 py-2">1 Jun 2026</td>
                    <td className="px-3 py-2 text-right">Rs 13,000</td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className={`px-3 py-2 text-right `}>+Rs 500 (+3.8)</td>
                </tr>
                <tr>
                    <td className="px-3 py-2">1 Dec 2025</td>
                    <td className="px-3 py-2 text-right">-</td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className={`px-3 py-2 text-right `}>+Rs 500 (+3.8)</td>
                </tr>
            </tbody>
        </table>
    </div>
  )
}

export default PriceHistoryModal