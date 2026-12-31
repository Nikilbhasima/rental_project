import { useState } from "react";
import AddTenantForm from "../comopnents/AddTenantForm";
import TenantRow from "../comopnents/TenantRow";
import { useGetAllTenant } from "../features/tenants/tenantQueries";
import { useHouses } from "../features/houses/houseQueries";

function Tenants() {
  const { data: tenantList = [] } = useGetAllTenant();
  const { data: houseList = [] } = useHouses();

  // Filter by house ("home"): null = all tenants. The buttons are the owner's
  // real houses; a tenant matches a house when any room currently assigned to
  // them is in it (rooms[].houseId from GET /api/tenants). Tenants with no
  // room assigned therefore only appear under "All Tenant".
  const [filter, setFilter] = useState<number | null>(null);
  const filters: { id: number | null; name: string }[] = [
    { id: null, name: "All Tenant" },
    ...houseList.map((house) => ({ id: house.id as number | null, name: house.name })),
  ];

  const countFor = (houseId: number | null) =>
    houseId === null
      ? tenantList.length
      : tenantList.filter((tenant) => tenant.rooms?.some((room) => room.houseId === houseId)).length;

  const filteredTenants =
    filter === null
      ? tenantList
      : tenantList.filter((tenant) =>
          tenant.rooms?.some((room) => room.houseId === filter),
        );

  const activeCount = tenantList.filter((tenant) => tenant.active).length;
  const withRoomCount = tenantList.filter((tenant) => tenant.rooms?.length).length;

  return (
    <section className="space-y-8">
      <div>
        <h1 className="text-3xl font-semibold tracking-tight text-stone-900">Tenants</h1>
        <p className="mt-1 text-sm text-stone-500">
          Tenant accounts, house filter and room assignments in one place.
        </p>
        <dl className="mt-4 flex flex-wrap gap-x-6 gap-y-2 text-sm">
          <div>
            <dt className="sr-only">Total tenants</dt>
            <dd>
              <strong className="font-semibold text-stone-900">{tenantList.length}</strong>{" "}
              <span className="text-stone-500">tenants</span>
            </dd>
          </div>
          <div>
            <dt className="sr-only">Active</dt>
            <dd>
              <strong className="font-semibold text-stone-900">{activeCount}</strong>{" "}
              <span className="text-stone-500">active</span>
            </dd>
          </div>
          <div>
            <dt className="sr-only">With a room</dt>
            <dd>
              <strong className="font-semibold text-stone-900">{withRoomCount}</strong>{" "}
              <span className="text-stone-500">with a room</span>
            </dd>
          </div>
        </dl>
      </div>

      <AddTenantForm />

      <div>
        <div className="mb-3 flex flex-wrap items-baseline gap-x-3">
          <h2 className="text-xl font-semibold text-stone-900">Tenant list</h2>
          <p className="text-sm text-stone-500">
            Showing {filteredTenants.length} of {tenantList.length}
          </p>
        </div>

        <p className="mb-2 text-sm font-medium text-stone-700">Filter by house</p>
        <div className="mb-5 flex flex-wrap gap-2" role="group" aria-label="Filter tenants by house">
          {filters.map((data) => {
            const active = filter === data.id;
            return (
              <button
                onClick={() => setFilter(data.id)}
                key={data.id ?? "all"}
                aria-pressed={active}
                className={`inline-flex items-center rounded-full border px-3.5 py-1.5 text-sm font-medium shadow-sm transition focus-visible:outline-2 focus-visible:outline-teal-700 ${
                  active
                    ? "border-teal-700 bg-teal-700 text-white"
                    : "border-stone-300 bg-white text-stone-700 hover:border-teal-600 hover:text-teal-800"
                }`}
              >
                {data?.name}
                <span
                  className={`ml-1.5 rounded-full px-1.5 py-px text-xs font-semibold ${
                    active ? "bg-white/20 text-white" : "bg-stone-100 text-stone-600"
                  }`}
                >
                  {countFor(data.id)}
                </span>
              </button>
            );
          })}
        </div>

        {filteredTenants.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-stone-300 bg-white/60 px-6 py-10 text-center">
            <p className="font-medium text-stone-800">
              {tenantList.length === 0 ? "No tenants yet" : "No tenants in this house"}
            </p>
            <p className="mx-auto mt-1 max-w-md text-sm text-stone-500">
              {tenantList.length === 0
                ? "Add a tenant account above, then assign them a room from the Assign rooms page."
                : "No tenant is assigned to a room in this house. Choose All Tenant or another house to see everyone else."}
            </p>
          </div>
        ) : (
          <ul className="space-y-4">
            {filteredTenants.map((data) => {
              return <TenantRow key={data.id} tenant={data} />;
            })}
          </ul>
        )}
      </div>
    </section>
  );
}

export default Tenants;
