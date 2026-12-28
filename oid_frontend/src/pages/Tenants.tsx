import { useState } from "react";
import AddTenantForm from "../comopnents/AddTenantForm";
import TenantRow from "../comopnents/TenantRow";
import { useGetAllTenant } from "../features/tenants/tenantQueries";

function Tenants() {
  const filters = [
    { id: 1, name: "All Tenant" },
    { id: 2, name: "Bahkha House" },
    { id: 3, name: "Bappa House" },
  ];
  const [filter, setFilter] = useState<number>(1);

  const { data: tenantList = [] } = useGetAllTenant();

  return (
    <section className="space-y-6">
      <h1 className="text-2xl font-semibold">Tenants</h1>
      <AddTenantForm />
      <div>
        <h1 className="font-semibold text-2xl mb-3">Tenant List</h1>
        <div className="flex gap-[10px] mb-3">
          {filters.map((data, index) => {
            const active = filter === data.id;
            return (
              <button
                onClick={() => setFilter(data?.id)}
                key={index}
                aria-pressed={active}
                className={`rounded-md border px-3 py-1.5 text-sm ${active ? "border-teal-700 bg-teal-50 font-medium text-teal-900" : "border-stone-300 bg-white hover:bg-stone-100"}`}
              >
                {data?.name}
              </button>
            );
          })}
        </div>

        <ul className="space-y-3">
          {tenantList.map((data, index) => {
            return <TenantRow key={index} tenant={data} />;
          })}
        </ul>
      </div>
    </section>
  );
}

export default Tenants;
