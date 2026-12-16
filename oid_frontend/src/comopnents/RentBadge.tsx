export function RentBadge({ due, paid }: { due: number; paid: number }) {
  const [label, style] =
    paid >= due
      ? ["Paid", "bg-teal-100 text-teal-800"]
      : paid > 0
        ? ["Partly paid", "bg-amber-100 text-amber-800"]
        : ["Unpaid", "bg-red-100 text-red-800"];
  return <span className={`rounded-full px-2.5 py-0.5 text-xs font-medium ${style}`}>{label}</span>;
}