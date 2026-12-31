import { useState } from "react";
import type { AxiosError } from "axios";
import { useRoomPaymentHistory } from "../features/payments/paymentQueries";
import type { Bill, RoomPaymentRow } from "../api/types";
import { formatDate, money } from "../lib/format";

// "Payment history" tab for one room. All rows come from
// GET /api/room/{roomId}/payment-history (see features/payments) — every
// monthly row for this room across all tenants who ever rented it, newest
// month first. Totals are summed here from those rows, per selected year.
const billedOf = (r: RoomPaymentRow) =>
  (r.rent?.amount ?? 0) + (r.electricity?.amount ?? 0) + (r.water?.amount ?? 0);

// Backend always sends paidAmount on bills (partial utility payments included);
// fall back to the paid flag for older payloads without it.
const billPaidOf = (bill: Bill | null) =>
  bill ? (bill.paidAmount ?? (bill.paid ? bill.amount : 0)) : 0;

const paidOf = (r: RoomPaymentRow) =>
  (r.rent?.paidAmount ?? 0) + billPaidOf(r.electricity) + billPaidOf(r.water);

const sum = (rows: RoomPaymentRow[], pick: (r: RoomPaymentRow) => number) =>
  rows.reduce((total, r) => total + pick(r), 0);

const monthsIn = (rows: RoomPaymentRow[]) => new Set(rows.map((r) => r.month)).size;

function StatCard({
  label,
  value,
  tone,
}: {
  label: string;
  value: string;
  tone?: "red" | "green";
}) {
  return (
    <div className="border border-stone-400 rounded-lg p-3 flex flex-col gap-1">
      <p className="text-xs text-stone-500">{label}</p>
      <p
        className={`text-xl font-semibold ${
          tone === "red" ? "text-red-700" : tone === "green" ? "text-teal-700" : ""
        }`}
      >
        {value}
      </p>
    </div>
  );
}

function BillCell({ bill }: { bill: Bill | null }) {
  if (!bill) return <span className="text-stone-400">-</span>;
  return (
    <span className={billPaidOf(bill) < bill.amount ? "font-medium text-red-700" : ""}>
      {money(bill.amount)}
    </span>
  );
}

function PaymentHistoryModal({ roomId }: { roomId: number }) {
  const { data: rows, isLoading, error } = useRoomPaymentHistory(roomId);
  const [selectedYear, setSelectedYear] = useState<string | null>(null);

  if (isLoading) {
    return <p className="text-sm text-stone-500">Loading payment history...</p>;
  }

  if (error) {
    const axiosError = error as AxiosError<{ message: string }>;
    return (
      <p role="alert" className="text-sm text-red-700">
        {axiosError.response?.data?.message ?? "Could not load payment history. Please try again."}
      </p>
    );
  }

  if (!rows || rows.length === 0) {
    return <p className="text-sm text-stone-500">No payments have been recorded for this room yet.</p>;
  }

  const years = [...new Set(rows.map((r) => r.month.slice(0, 4)))].sort().reverse();
  const year = selectedYear && years.includes(selectedYear) ? selectedYear : years[0];
  const yearRows = rows.filter((r) => r.month.startsWith(year));

  const yearBilled = sum(yearRows, billedOf);
  const yearPaid = sum(yearRows, paidOf);
  const yearPending = yearBilled - yearPaid;
  const rentTotal = sum(yearRows, (r) => r.rent?.amount ?? 0);
  const electricityTotal = sum(yearRows, (r) => r.electricity?.amount ?? 0);
  const waterTotal = sum(yearRows, (r) => r.water?.amount ?? 0);

  return (
    <div className="mt-4">
      <div className="border border-stone-300 rounded-lg p-3 flex flex-col gap-1">
        <p className="text-medium text-stone-500">Total paid in this room</p>
        <p className="font-semibold text-3xl">{money(sum(rows, paidOf))}</p>
        <span className="text-sm">All years, all tenants</span>
      </div>

      <div role="group" aria-label="Filter by year" className="flex gap-4 mt-4">
        {years.map((y) => {
          const active = y === year;
          const count = monthsIn(rows.filter((r) => r.month.startsWith(y)));
          return (
            <button
              key={y}
              type="button"
              onClick={() => setSelectedYear(y)}
              aria-pressed={active}
              className={`border rounded-lg p-2 text-sm hover:border-stone-500 ${
                active
                  ? "border-stone-800 bg-stone-100 font-medium"
                  : "border-stone-300"
              }`}
            >
              {y} ({count} {count === 1 ? "month" : "months"})
            </button>
          );
        })}
      </div>

      <div className="flex gap-4 mt-4 grid grid-cols-4">
        <StatCard label={`Billed in ${year}`} value={money(yearBilled)} />
        <StatCard label={`Paid in ${year}`} value={money(yearPaid)} tone="green" />
        <StatCard
          label="Pending"
          value={money(yearPending)}
          tone={yearPending > 0 ? "red" : "green"}
        />
        <StatCard label="Months rented" value={String(monthsIn(yearRows))} />
      </div>

      <div className="mt-4 overflow-x-auto">
        <table className="w-full min-w-[720px] text-sm">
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
            {yearRows.map((r) => {
              const pending = billedOf(r) - paidOf(r);
              return (
                <tr key={r.id} className="border-t border-stone-200">
                  <td className="px-3 py-2">{formatDate(`${r.month}-01`)}</td>
                  <td className="px-3 py-2 text-right">
                    <p className="font-semibold text-sm">{r.tenantName}</p>
                    {r.tenantPhone && (
                      <p className="text-xs text-stone-400">{r.tenantPhone}</p>
                    )}
                  </td>
                  <td className="px-3 py-2 text-right">
                    {r.rent ? money(r.rent.amount) : <span className="text-stone-400">-</span>}
                  </td>
                  <td className="px-3 py-2 text-right">
                    <BillCell bill={r.electricity} />
                  </td>
                  <td className="px-3 py-2 text-right">
                    <BillCell bill={r.water} />
                  </td>
                  <td className="px-3 py-2 text-right font-medium">{money(billedOf(r))}</td>
                  <td className="px-3 py-2 text-right">{money(paidOf(r))}</td>
                  <td
                    className={`px-3 py-2 text-right font-medium ${
                      pending > 0 ? "text-red-700" : "text-teal-700"
                    }`}
                  >
                    {money(pending)}
                  </td>
                </tr>
              );
            })}
          </tbody>
          <tfoot className="border-t-2 border-stone-300 bg-stone-50 font-semibold">
            <tr>
              <td className="px-3 py-2" colSpan={2}>
                Total for {year}
              </td>
              <td className="px-3 py-2 text-right">{money(rentTotal)}</td>
              <td className="px-3 py-2 text-right">{money(electricityTotal)}</td>
              <td className="px-3 py-2 text-right">{money(waterTotal)}</td>
              <td className="px-3 py-2 text-right">{money(yearBilled)}</td>
              <td className="px-3 py-2 text-right">{money(yearPaid)}</td>
              <td
                className={`px-3 py-2 text-right ${
                  yearPending > 0 ? "text-red-700" : "text-teal-700"
                }`}
              >
                {money(yearPending)}
              </td>
            </tr>
          </tfoot>
        </table>
      </div>
    </div>
  );
}

export default PaymentHistoryModal;
