
function PaymentHistoryModal() {
  return (
    <div className="mt-4">
        <div className="border border-stone-300 rounded-lg p-3 flex flex-col gap-1">
            <p className="text-medium text-stone-500">Total paid in this room</p>
            <p className="font-semibold text-3xl ">Rs. 158,000</p>
            <span className="text-sm ">All years, all tenants</span>
        </div>

        <div className="flex gap-4 mt-4">
            <div className={`border border-stone-300 rounded-lg p-2 text-sm hover:border-stone-500`}> 2026( 12 months)</div>
            <div className={`border border-stone-300 rounded-lg p-2 text-sm hover:border-stone-500`}> 2025 (1 months)</div>
        </div>

        <div className="flex gap-4 mt-4 grid grid-cols-4">
          <div className="border border-stone-400 rounded-lg p-3 flex flex-col gap-1">
            <p className="text-xs text-stone-500">Billed in 2026</p>
            <p className="text-xl font-semibold">Rs. 171,000</p>
          </div>
                <div className="border border-stone-400 rounded-lg p-3 flex flex-col gap-1">
            <p className="text-xs text-stone-500">Billed in 2026</p>
            <p className="text-xl font-semibold">Rs. 171,000</p>
          </div>
                <div className="border border-stone-400 rounded-lg p-3  flex flex-col gap-1">
            <p className="text-xs text-stone-500">Billed in 2026</p>
            <p className="text-xl font-semibold">Rs. 171,000</p>
          </div>
                <div className="border border-stone-400 rounded-lg p-3 flex flex-col gap-1">
            <p className="text-xs text-stone-500">Billed in 2026</p>
            <p className="text-xl font-semibold">Rs. 171,000</p>
          </div>
        </div>
        
        <div className="mt-4">
                  <table className="w-full min-w-[520px] text-sm">
        <thead className="bg-stone-100 text-stone-600">
            <tr>
              <th className="px-3 py-2 text-left font-medium">Month</th>
              <th className="px-3 py-2 text-right font-medium">Paid By</th>
              <th className="px-3 py-2 text-right font-medium">Rent</th>
              <th className="px-3 py-2 text-right font-medium">Electricity</th>
              <th className="px-3 py-2 text-right font-medium">Water</th>
              <th className="px-3 py-2 text-right font-medium">Total Billed</th>
              <th className="px-3 py-2 text-right font-medium">Paid</th>
              <th className="px-3 py-2 text-right font-medium">Pending</th>
            </tr>
          </thead>
            <tbody>
                <tr>
                    <td className="px-3 py-2">1 Jun 2026</td>
                    <td className="px-3 py-2 text-right">
                      <p className="font-semibold text-sm">Sita Thapa</p>
                      <p className="text-xs text-stone-400">980000000</p>
                    </td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                  </tr>
                  <tr>
                    <td className="px-3 py-2">1 Jun 2026</td>
                    <td className="px-3 py-2 text-right">
                      <p className="font-semibold text-sm">Sita Thapa</p>
                      <p className="text-xs text-stone-400">980000000</p>
                    </td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                </tr>
                  <tr>
                    <td className="px-3 py-2">1 Jun 2026</td>
                    <td className="px-3 py-2 text-right">
                      <p className="font-semibold text-sm">Sita Thapa</p>
                      <p className="text-xs text-stone-400">980000000</p>
                    </td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                </tr>
                  <tr>
                    <td className="px-3 py-2">1 Jun 2026</td>
                    <td className="px-3 py-2 text-right">
                      <p className="font-semibold text-sm">Sita Thapa</p>
                      <p className="text-xs text-stone-400">980000000</p>
                    </td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                </tr>
                  <tr>
                    <td className="px-3 py-2">1 Jun 2026</td>
                    <td className="px-3 py-2 text-right">
                      <p className="font-semibold text-sm">Sita Thapa</p>
                      <p className="text-xs text-stone-400">980000000</p>
                    </td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                </tr>
                  <tr>
                    <td className="px-3 py-2">1 Jun 2026</td>
                    <td className="px-3 py-2 text-right">
                      <p className="font-semibold text-sm">Sita Thapa</p>
                      <p className="text-xs text-stone-400">980000000</p>
                    </td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                </tr>
                  <tr>
                    <td className="px-3 py-2">1 Jun 2026</td>
                    <td className="px-3 py-2 text-right">
                      <p className="font-semibold text-sm">Sita Thapa</p>
                      <p className="text-xs text-stone-400">980000000</p>
                    </td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                </tr>
                  <tr>
                    <td className="px-3 py-2">1 Jun 2026</td>
                    <td className="px-3 py-2 text-right">
                      <p className="font-semibold text-sm">Sita Thapa</p>
                      <p className="text-xs text-stone-400">980000000</p>
                    </td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className={`px-3 py-2 text-right `}>Rs 500</td>
                    <td className="px-3 py-2 text-right">Rs 13,500</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                    <td className="px-3 py-2 text-right">Rs 0</td>
                </tr>
            </tbody>
        </table>
        </div>
    </div>
  )
}

export default PaymentHistoryModal