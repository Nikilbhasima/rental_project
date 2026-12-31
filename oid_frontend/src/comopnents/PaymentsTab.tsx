import { useState, type FormEvent } from "react";
import toast from "react-hot-toast";
import type { AxiosError } from "axios";
import { field, primaryBtn, secondaryBtn } from "../lib/ui";
import { billLabels, currentMonth, formatDate, formatMonth, money, today } from "../lib/format";
import type { BillType, Payment } from "../api/types";
import {
  useAddBill,
  useCurrentPaymentSummary,
  useRecordAdvancePayment,
  useRecordBulkRentPayment,
  useRecordBulkUtilityPayment,
  useRecordRentPayment,
  useUpdateBill,
} from "../features/payments/paymentQueries";
import type { PaymentLog } from "../features/payments/paymentTypes";
import { RentBadge } from "./RentBadge";

const UTILITY_TYPES: BillType[] = ["electricity", "water"];

// Paid so far on one bill: full amount when marked paid, else the partial amount paid.
function billPaidAmount(bill: { amount: number; paid: boolean; paidAmount?: number }): number {
  if (bill.paid) return bill.amount;
  return bill.paidAmount ?? 0;
}

// Human label for one payment-log entry, e.g. "Advance applied to rent".
function paymentLogLabel(log: PaymentLog): string {
  const bill = log.billType ? billLabels[log.billType] : "Bill";
  switch (log.type) {
    case "advance_received":
      return "Advance received";
    case "advance_applied":
      return "Advance applied to rent";
    case "rent_payment":
      return "Rent payment";
    case "bill_added":
      return `${bill} added`;
    case "bill_updated":
      return `${bill} updated`;
    case "bill_payment":
      return `${bill} payment`;
    case "bill_paid":
      return `${bill} paid`;
    case "bill_unpaid":
      return `${bill} marked unpaid`;
  }
}

/**
 * How a combined payment splits across pending items: smallest pending amount is
 * paid first, ties go to the oldest month. Pure preview — the backend allocates it.
 */
function splitSmallestFirst<T extends { month: string; pending: number }>(
  items: T[],
  amount: number,
): Array<{ item: T; applied: number; remaining: number }> {
  if (!Number.isFinite(amount) || amount <= 0) return [];
  const sorted = [...items].sort(
    (a, b) => a.pending - b.pending || a.month.localeCompare(b.month),
  );
  let left = amount;
  const result: Array<{ item: T; applied: number; remaining: number }> = [];
  for (const item of sorted) {
    if (left <= 0) break;
    const applied = Math.min(item.pending, left);
    left -= applied;
    result.push({ item, applied, remaining: item.pending - applied });
  }
  return result;
}

// "Current Payment" tab for one room. All data comes from
// GET /api/room/{roomId}/current-payment-summary (TanStack Query, see
// features/payments) — totals are calculated by the backend since move-in,
// including the pro-rated first month and advance applied oldest-first.
function PaymentsTab({ roomId }: { roomId: number }) {
  const { data, isLoading, error } = useCurrentPaymentSummary(roomId);
  const recordRentMutation = useRecordRentPayment();
  const recordBulkRentMutation = useRecordBulkRentPayment();
  const recordBulkUtilityMutation = useRecordBulkUtilityPayment();
  const recordAdvanceMutation = useRecordAdvancePayment();
  const addBillMutation = useAddBill();
  const updateBillMutation = useUpdateBill();

  const [rentFormTab, setRentFormTab] = useState<"single" | "bulk" | "advance">("single");
  const [selectedMonth, setSelectedMonth] = useState("");
  const [amountOverride, setAmountOverride] = useState<string | null>(null);
  const [bulkRentInput, setBulkRentInput] = useState("");
  const [bulkUtilityInput, setBulkUtilityInput] = useState("");
  const [advanceAmount, setAdvanceAmount] = useState("");
  const [advanceDate, setAdvanceDate] = useState(today());
  const [editing, setEditing] = useState<{ paymentId: number; type: BillType } | null>(null);
  const [billAmount, setBillAmount] = useState("");
  const [billPayNow, setBillPayNow] = useState("");

  if (isLoading) {
    return <p className="text-sm text-stone-500">Loading current payment...</p>;
  }

  if (error) {
    const axiosError = error as AxiosError<{ message: string }>;
    return (
      <p role="alert" className="text-sm text-red-700">
        {axiosError.response?.status === 404
          ? "No current tenant for this room yet. Assign a tenant to see the current payment."
          : (axiosError.response?.data?.message ?? "Could not load current payment. Please try again.")}
      </p>
    );
  }

  if (!data) {
    return <p className="text-sm text-stone-500">Loading current payment...</p>;
  }

  const thisMonth = currentMonth();

  const summaryLines = [
    { label: "Room rent", line: data.rent },
    { label: "Electricity", line: data.electricity },
    { label: "Water", line: data.water },
    { label: "Total", line: data.total },
  ];

  // Months still owing rent, oldest first (the record-payment dropdown).
  const pendingMonths = data.monthlyRent
    .filter((row) => row.pending > 0)
    .sort((a, b) => a.month.localeCompare(b.month));
  const selected = pendingMonths.find((row) => row.month === selectedMonth) ?? pendingMonths[0];
  const rentAmountValue = amountOverride ?? (selected ? String(selected.pending) : "");

  const totalRentPending = pendingMonths.reduce((sum, row) => sum + row.pending, 0);
  const bulkRentAmount = Number(bulkRentInput);
  const bulkRentPreview = splitSmallestFirst(pendingMonths, bulkRentAmount);

  // All unpaid utility bills across months (pending amount per individual bill).
  const pendingUtilityBills: Array<{ month: string; type: BillType; pending: number }> = [];
  for (const row of data.payments) {
    for (const type of UTILITY_TYPES) {
      const bill = row[type];
      if (!bill) continue;
      const pending = bill.amount - billPaidAmount(bill);
      if (pending > 0) pendingUtilityBills.push({ month: row.month, type, pending });
    }
  }
  const totalUtilityPending = pendingUtilityBills.reduce((sum, b) => sum + b.pending, 0);
  const bulkUtilityAmount = Number(bulkUtilityInput);
  const bulkUtilityPreview = splitSmallestFirst(pendingUtilityBills, bulkUtilityAmount);

  const editingRow: Payment | undefined = editing
    ? data.payments.find((payment) => payment.id === editing.paymentId)
    : undefined;
  const editingBill = editing && editingRow ? editingRow[editing.type] : null;
  const editingBillPaidSoFar = editingBill ? billPaidAmount(editingBill) : 0;
  const editingBillPending = editingBill ? Math.max(0, editingBill.amount - editingBillPaidSoFar) : 0;
  const savingBill = addBillMutation.isPending || updateBillMutation.isPending;

  const handleRecordRent = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if (!selected) return;
    const amount = Number(rentAmountValue);
    if (!Number.isFinite(amount) || amount <= 0) {
      toast.error("Enter an amount greater than zero.");
      return;
    }
    recordRentMutation.mutate(
      { tenancyId: data.tenancyId, month: selected.month, amount },
      {
        onSuccess: () => {
          toast.success("Rent payment recorded successfully");
          setAmountOverride(null);
          setSelectedMonth("");
        },
        onError: (mutationError) => {
          toast.error(
            mutationError.response?.data?.message ?? "Could not record rent payment. Please try again.",
          );
        },
      },
    );
  };

  const handleRecordAdvance = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const amount = Number(advanceAmount);
    if (!Number.isFinite(amount) || amount <= 0) {
      toast.error("Enter an amount greater than zero.");
      return;
    }
    recordAdvanceMutation.mutate(
      { tenancyId: data.tenancyId, amount, date: advanceDate || undefined },
      {
        onSuccess: () => {
          toast.success("Advance recorded successfully");
          setAdvanceAmount("");
          setAdvanceDate(today());
        },
        onError: (mutationError) => {
          toast.error(
            mutationError.response?.data?.message ?? "Could not record advance. Please try again.",
          );
        },
      },
    );
  };

  const handleBulkRent = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const amount = Number(bulkRentInput);
    if (!Number.isFinite(amount) || amount <= 0) {
      toast.error("Enter an amount greater than zero.");
      return;
    }
    if (totalRentPending === 0) {
      toast.error("No rent is pending.");
      return;
    }
    recordBulkRentMutation.mutate(
      { tenancyId: data.tenancyId, amount },
      {
        onSuccess: () => {
          toast.success("Combined rent payment recorded successfully");
          setBulkRentInput("");
        },
        onError: (mutationError) => {
          toast.error(
            mutationError.response?.data?.message ?? "Could not record payment. Please try again.",
          );
        },
      },
    );
  };

  const handleBulkUtility = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const amount = Number(bulkUtilityInput);
    if (!Number.isFinite(amount) || amount <= 0) {
      toast.error("Enter an amount greater than zero.");
      return;
    }
    if (totalUtilityPending === 0) {
      toast.error("No utility bill is pending.");
      return;
    }
    recordBulkUtilityMutation.mutate(
      { tenancyId: data.tenancyId, amount },
      {
        onSuccess: () => {
          toast.success("Utility payment recorded successfully");
          setBulkUtilityInput("");
        },
        onError: (mutationError) => {
          toast.error(
            mutationError.response?.data?.message ?? "Could not record payment. Please try again.",
          );
        },
      },
    );
  };

  const handleEditBill = (row: Payment, type: BillType) => {
    setEditing({ paymentId: row.id, type });
    const bill = row[type];
    setBillAmount(bill ? String(bill.amount) : "");
    setBillPayNow(bill ? String(bill.amount - billPaidAmount(bill)) : "");
  };

  const handlePayBillPartial = () => {
    if (!editing || !editingRow || !editingBill) return;
    const payNow = Number(billPayNow);
    if (!Number.isFinite(payNow) || payNow <= 0) {
      toast.error("Enter an amount greater than zero.");
      return;
    }
    const newTotal = Number(billAmount) || editingBill.amount;
    if (editingBillPaidSoFar + payNow > newTotal) {
      toast.error(
        `Only ${money(Math.max(0, newTotal - editingBillPaidSoFar))} is pending on this bill.`,
      );
      return;
    }
    updateBillMutation.mutate(
      {
        paymentId: editingRow.id,
        type: editing.type,
        ...(Number(billAmount) !== editingBill.amount ? { amount: newTotal } : {}),
        paidAmount: payNow,
      },
      {
        onSuccess: () => {
          toast.success("Bill payment recorded");
          setEditing(null);
        },
        onError: (mutationError) => {
          toast.error(mutationError.response?.data?.message ?? "Could not record payment. Please try again.");
        },
      },
    );
  };

  const handleSaveBill = (markPaid: boolean) => {
    if (!editing || !editingRow) return;
    const amount = Number(billAmount);
    if (!Number.isFinite(amount) || amount <= 0) {
      toast.error("Enter an amount greater than zero.");
      return;
    }
    const onSuccess = () => {
      toast.success(markPaid ? "Bill marked as paid" : "Bill saved successfully");
      setEditing(null);
    };
    const onError = (mutationError: AxiosError<{ message: string }>) => {
      toast.error(mutationError.response?.data?.message ?? "Could not save bill. Please try again.");
    };
    if (!editingBill) {
      addBillMutation.mutate(
        { tenancyId: data.tenancyId, month: editingRow.month, type: editing.type, amount, paid: markPaid },
        { onSuccess, onError },
      );
    } else {
      updateBillMutation.mutate(
        { paymentId: editingRow.id, type: editing.type, amount, ...(markPaid ? { paid: true } : {}) },
        { onSuccess, onError },
      );
    }
  };

  return (
    <div className="space-y-8">
      <section>
        <p className="text-stone-500 text-sm mb-2">
          Payments by {data.tenantName}, since {formatDate(data.startDate)}
        </p>
        {data.advancePaid > 0 && (
          <p className="text-stone-500 text-sm mb-2">
            Advance paid: {money(data.advancePaid)} (applied to monthly rent)
          </p>
        )}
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
              {summaryLines.map((row, index) => (
                <tr
                  key={row.label}
                  className={`border-t border-stone-200 ${index === summaryLines.length - 1 ? "bg-stone-50 font-semibold" : ""}`}
                >
                  <td className="px-3 py-2">{row.label}</td>
                  <td className="px-3 py-2 text-right">{money(row.line.totalBilled)}</td>
                  <td className="px-3 py-2 text-right">{money(row.line.paid)}</td>
                  <td
                    className={`px-3 py-2 text-right font-medium ${row.line.pending > 0 ? "text-red-700" : "text-teal-700"}`}
                  >
                    {money(row.line.pending)}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      {/* Room rent */}
      <section>
        <h1 className="font-medium text-lg my-3">Room rent</h1>

        {/* Small navigation: show one rent form at a time */}
        <div className="inline-flex flex-wrap gap-1 rounded-lg border border-stone-200 bg-stone-50 p-1 mb-2">
          {(
            [
              { id: "single", label: "One month" },
              { id: "bulk", label: "Multiple months" },
              { id: "advance", label: "Advance" },
            ] as const
          ).map((tab) => (
            <button
              key={tab.id}
              type="button"
              onClick={() => setRentFormTab(tab.id)}
              className={`rounded-md px-3 py-1.5 text-sm transition-colors ${
                rentFormTab === tab.id
                  ? "bg-teal-700 text-white font-medium"
                  : "text-stone-600 hover:bg-stone-200"
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>

        {rentFormTab === "single" &&
          (selected ? (
            <form
              className="flex gap-3 flex-wrap items-end border border-stone-200 rounded-lg p-3 mb-4"
              onSubmit={handleRecordRent}
            >
              <p className="text-sm font-semibold w-full">Pay for one month</p>
              <label className="block text-sm">
                Month
                <select
                  className={`${field} w-60`}
                  value={selected.month}
                  onChange={(e) => {
                    setSelectedMonth(e.target.value);
                    setAmountOverride(null);
                  }}
                >
                  {pendingMonths.map((row) => (
                    <option key={row.id} value={row.month}>
                      {formatMonth(`${row.month}-01`)} (pending {money(row.pending)})
                    </option>
                  ))}
                </select>
              </label>
              <label className="block text-sm">
                Amount received (Rs.)
                <input
                  type="number"
                  required
                  min="0"
                  step="any"
                  inputMode="decimal"
                  className={field}
                  value={rentAmountValue}
                  onChange={(e) => setAmountOverride(e.target.value)}
                />
              </label>
              <button type="submit" className={primaryBtn} disabled={recordRentMutation.isPending}>
                {recordRentMutation.isPending ? "Recording..." : "Record Payment"}
              </button>
            </form>
          ) : (
            <div className="rounded border border-teal-200 bg-teal-50 p-3 text-sm text-teal-800 mb-4">
              All rent is paid up. Nothing is pending.
            </div>
          ))}

        {rentFormTab === "bulk" &&
          (selected ? (
            <form
              className="flex gap-3 flex-wrap items-end border border-stone-200 rounded-lg p-3 mb-4"
              onSubmit={handleBulkRent}
            >
              <p className="text-sm font-semibold w-full">Pay multiple months together</p>
              <label className="block text-sm">
                Total amount received (Rs.)
                <input
                  type="number"
                  required
                  min="0"
                  step="any"
                  inputMode="decimal"
                  placeholder={String(totalRentPending)}
                  className={field}
                  value={bulkRentInput}
                  onChange={(e) => setBulkRentInput(e.target.value)}
                />
              </label>
              <button
                type="button"
                className={secondaryBtn}
                onClick={() => setBulkRentInput(String(totalRentPending))}
              >
                Full pending ({money(totalRentPending)})
              </button>
              <button
                type="submit"
                className={primaryBtn}
                disabled={recordBulkRentMutation.isPending || totalRentPending === 0}
              >
                {recordBulkRentMutation.isPending ? "Recording..." : "Record Combined Rent"}
              </button>
              <p className="text-xs text-stone-500 w-full">
                One payment is spread across months — smallest pending amount paid first. To pay a single
                month, use the "One month" tab.
              </p>
              {bulkRentPreview.length > 0 && (
                <p className="text-xs text-stone-700 w-full">
                  Will apply:{" "}
                  {bulkRentPreview
                    .map(({ item, applied, remaining }) =>
                      remaining === 0
                        ? `${formatMonth(`${item.month}-01`)} paid in full (${money(applied)})`
                        : `${formatMonth(`${item.month}-01`)} ${money(applied)} paid (${money(remaining)} left)`,
                    )
                    .join(" · ")}
                  {bulkRentAmount > totalRentPending
                    ? ` — note: only ${money(totalRentPending)} rent is pending`
                    : ""}
                </p>
              )}
            </form>
          ) : (
            <div className="rounded border border-teal-200 bg-teal-50 p-3 text-sm text-teal-800 mb-4">
              All rent is paid up. Nothing is pending.
            </div>
          ))}

        {rentFormTab === "advance" && (
          <form
            className="flex gap-3 flex-wrap items-end border border-stone-200 rounded-lg p-3 mb-4"
            onSubmit={handleRecordAdvance}
          >
            <p className="text-sm font-semibold w-full">Record advance received</p>
            <label className="block text-sm">
              Amount received (Rs.)
              <input
                type="number"
                required
                min="0"
                step="any"
                inputMode="decimal"
                className={field}
                value={advanceAmount}
                onChange={(e) => setAdvanceAmount(e.target.value)}
              />
            </label>
            <label className="block text-sm">
              Date received
              <input
                type="date"
                max={today()}
                className={field}
                value={advanceDate}
                onChange={(e) => setAdvanceDate(e.target.value)}
              />
            </label>
            <button type="submit" className={secondaryBtn} disabled={recordAdvanceMutation.isPending}>
              {recordAdvanceMutation.isPending ? "Recording..." : "Record Advance"}
            </button>
            <p className="text-xs text-stone-500 w-full">
              Applied to rent oldest-first; months it covers are created and shown as paid below.
            </p>
          </form>
        )}

        {data.monthlyRent.length === 0 ? (
          <p className="text-sm text-stone-500">No rent recorded yet.</p>
        ) : (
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
                {data.monthlyRent.map((row) => (
                  <tr key={row.id} className="border-t border-stone-200">
                    <td className="px-3 py-2">{formatMonth(`${row.month}-01`)}</td>
                    <td className="px-3 py-2 text-right">{money(row.rentDue)}</td>
                    <td className="px-3 py-2 text-right">{money(row.paid)}</td>
                    <td
                      className={`px-3 py-2 text-right font-medium ${row.pending > 0 ? "text-red-700" : "text-teal-700"}`}
                    >
                      {money(row.pending)}
                    </td>
                    <td className="px-3 py-2 text-right">
                      <RentBadge due={row.rentDue} paid={row.paid} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {/* Electricity and water bills */}
      <section>
        <h1 className="font-semibold text-lg my-3">Electricity and water bills</h1>
        <p className="text-xs text-stone-500 mb-3">
          A month's electricity/water amount is calculated at the end of that month, so it can be
          added only after the month ends. Rent for the month is due from its start (often paid
          the following month).
        </p>

        <form
          className="flex gap-3 flex-wrap items-end border border-stone-200 rounded-lg p-3 mb-4"
          onSubmit={handleBulkUtility}
        >
          <p className="text-sm font-semibold w-full">Pay electricity &amp; water bills together</p>
          <label className="block text-sm">
            Total amount received (Rs.)
            <input
              type="number"
              required
              min="0"
              step="any"
              inputMode="decimal"
              placeholder={String(totalUtilityPending)}
              className={field}
              value={bulkUtilityInput}
              onChange={(e) => setBulkUtilityInput(e.target.value)}
            />
          </label>
          <button
            type="button"
            className={secondaryBtn}
            disabled={totalUtilityPending === 0}
            onClick={() => setBulkUtilityInput(String(totalUtilityPending))}
          >
            Full pending ({money(totalUtilityPending)})
          </button>
          <button
            type="submit"
            className={primaryBtn}
            disabled={recordBulkUtilityMutation.isPending || totalUtilityPending === 0}
          >
            {recordBulkUtilityMutation.isPending ? "Recording..." : "Record Combined Bills"}
          </button>
          <p className="text-xs text-stone-500 w-full">
            Smallest bill is paid first. Example: water Rs. 200 + electricity Rs. 300 paid Rs. 400 →
            water marked paid and Rs. 100 remaining for electricity. You can also click any single bill
            below to pay just that bill (full or part).
          </p>
          {bulkUtilityPreview.length > 0 && (
            <p className="text-xs text-stone-700 w-full">
              Will apply:{" "}
              {bulkUtilityPreview
                .map(
                  ({ item, applied, remaining }) =>
                    `${formatMonth(`${item.month}-01`)} ${billLabels[item.type].toLowerCase()} ${money(applied)}${
                      remaining === 0 ? " (paid in full)" : ` (${money(remaining)} left)`
                    }`,
                )
                .join(" · ")}
              {bulkUtilityAmount > totalUtilityPending
                ? ` — note: only ${money(totalUtilityPending)} bills are pending`
                : ""}
            </p>
          )}
        </form>
        {data.payments.length === 0 ? (
          <p className="text-sm text-stone-500">No bills recorded yet.</p>
        ) : (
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
                {data.payments.map((row) => {
                  const bills = UTILITY_TYPES.map((type) => row[type]).filter((bill) => bill !== null);
                  const billed = bills.reduce((total, bill) => total + bill.amount, 0);
                  const paid = bills.reduce((total, bill) => total + billPaidAmount(bill), 0);
                  return (
                    <tr key={row.id} className="border-t border-stone-200">
                      <td className="px-3 py-2">{formatMonth(`${row.month}-01`)}</td>
                      {UTILITY_TYPES.map((type) => {
                        const bill = row[type];
                        return (
                          <td key={type} className="px-3 py-2 text-right">
                            {bill ? (
                              <>
                                <button
                                  onClick={() => handleEditBill(row, type)}
                                  title="Click to update or record a payment"
                                  className={`rounded px-1 text-teal-800 hover:bg-stone-100 hover:underline ${bill.paid ? "" : "font-medium text-red-700"}`}
                                >
                                  {money(bill.amount)}
                                </button>
                                {!bill.paid && billPaidAmount(bill) > 0 && (
                                  <div className="text-xs text-stone-500">
                                    {money(billPaidAmount(bill))} paid
                                  </div>
                                )}
                              </>
                            ) : row.month < thisMonth ? (
                              <button
                                onClick={() => handleEditBill(row, type)}
                                title={`Add ${billLabels[type].toLowerCase()} for this month`}
                                className="rounded px-1 text-teal-800 hover:bg-stone-100 hover:underline"
                              >
                                + Add
                              </button>
                            ) : (
                              // Current/future month: its utility amount is not known yet.
                              <span className="text-stone-400">-</span>
                            )}
                          </td>
                        );
                      })}
                      <td className="px-3 py-2 text-right font-medium">{money(billed)}</td>
                      <td className="px-3 py-2 text-right">{money(paid)}</td>
                      <td
                        className={`px-3 py-2 text-right font-medium ${billed - paid > 0 ? "text-red-700" : "text-teal-700"}`}
                      >
                        {money(billed - paid)}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}

        {editing && editingRow && (
          <div className="rounded-lg border border-stone-300 mt-4 p-3">
            <h3 className="font-medium">
              {formatMonth(`${editingRow.month}-01`)}, {billLabels[editing.type]} (
              {editingBill === null
                ? "not added yet"
                : editingBill.paid
                  ? "paid in full"
                  : editingBillPaidSoFar > 0
                    ? `partly paid — ${money(editingBillPending)} left`
                    : "unpaid"}
              )
            </h3>
            <div className="flex items-end gap-3 mt-3 flex-wrap">
              <label className="block text-sm">
                Bill amount (Rs)
                <input
                  type="number"
                  min="0"
                  step="any"
                  inputMode="decimal"
                  autoFocus
                  className={field}
                  value={billAmount}
                  onChange={(e) => setBillAmount(e.target.value)}
                />
              </label>
              <button type="button" className={primaryBtn} disabled={savingBill} onClick={() => handleSaveBill(false)}>
                {editingBill ? "Save Amount" : "Add"}
              </button>
              {!editingBill?.paid && (
                <button type="button" className={secondaryBtn} disabled={savingBill} onClick={() => handleSaveBill(true)}>
                  {editingBill ? "Mark Full Paid" : "Paid"}
                </button>
              )}
              <button type="button" className={secondaryBtn} onClick={() => setEditing(null)}>
                Close
              </button>
            </div>
            {editingBill && !editingBill.paid && (
              <div className="flex items-end gap-3 mt-3 flex-wrap border-t border-stone-200 pt-3">
                <label className="block text-sm">
                  Amount paid now (Rs) — pending {money(editingBillPending)}
                  <input
                    type="number"
                    min="0"
                    step="any"
                    inputMode="decimal"
                    className={field}
                    value={billPayNow}
                    onChange={(e) => setBillPayNow(e.target.value)}
                  />
                </label>
                <button
                  type="button"
                  className={primaryBtn}
                  disabled={savingBill}
                  onClick={handlePayBillPartial}
                >
                  {updateBillMutation.isPending ? "Recording..." : "Record Bill Payment"}
                </button>
              </div>
            )}
          </div>
        )}
      </section>

      {/* Payment log: every receipt and how it was applied, newest first */}
      <section>
        <h1 className="font-semibold text-lg my-3">Payment log</h1>
        {data.paymentLog.length === 0 ? (
          <p className="text-sm text-stone-500">No payments recorded yet.</p>
        ) : (
          <div className="overflow-x-auto rounded border border-stone-200">
            <table className="w-full min-w-[560px] text-sm">
              <thead className="bg-stone-100 text-stone-600">
                <tr>
                  <th className="px-3 py-2 text-left font-medium">Date</th>
                  <th className="px-3 py-2 text-left font-medium">Description</th>
                  <th className="px-3 py-2 text-left font-medium">Month</th>
                  <th className="px-3 py-2 text-right font-medium">Amount</th>
                </tr>
              </thead>
              <tbody>
                {data.paymentLog.map((log) => (
                  <tr key={log.id} className="border-t border-stone-200">
                    <td className="px-3 py-2">{formatDate(log.date)}</td>
                    <td className="px-3 py-2">{paymentLogLabel(log)}</td>
                    <td className="px-3 py-2">{log.month ? formatMonth(`${log.month}-01`) : "-"}</td>
                    <td className="px-3 py-2 text-right">{money(log.amount)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}

export default PaymentsTab;
