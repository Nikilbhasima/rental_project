import type { RoomStatus } from "../lib/config";


export default function StatusBadge({ status }: { status: RoomStatus }) {
  const style = status === "rented"
    ? "bg-emerald-50 text-emerald-700 ring-emerald-600/20"
    : "bg-amber-50 text-amber-800 ring-amber-600/25";
  return (
    <span className={`inline-flex items-center gap-1.5 rounded-full px-2.5 py-0.5 text-xs font-medium ring-1 ${style}`}>
      <span aria-hidden="true" className="h-1.5 w-1.5 rounded-full bg-current" />
      {status === "rented" ? "Rented" : "Vacant"}
    </span>
  );
}
