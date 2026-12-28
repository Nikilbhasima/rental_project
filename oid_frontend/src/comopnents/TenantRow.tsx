import { useState } from "react";
import type { Tenant } from "../api/types";
import { secondaryBtn } from "../lib/ui";
import { useNavigate } from "react-router";

function TenantRow({ key, tenant }: { key: number; tenant: Tenant }) {
  const roomList = [
    { flat: "flat 1", room: "Room 1" },
    { flat: "flat 2", room: "Room 2" },
  ];
  const [displayCitizenship, setDisplayCitizenship] = useState(false);
  const navigate = useNavigate();
  console.log(tenant);
  return (
    <li key={key} className="rounded-lg border border-stone-200 bg-white p-4">
      <div className="flex justify-between">
        {/* left part */}
        <div className="flex flex-col gap-1">
          <div className="flex gap-3 items-center">
            <h1 className="font-medium">{tenant?.fullName}</h1>
            <span
              className={`rounded-full px-2.5 py-0.5 text-xs font-medium bg-teal-100 text-teal-800`}
            >
              {tenant.active ? "Active" : "Inactive"}
            </span>
          </div>
          <p className="text-sm text-stone-600">
            {tenant?.phone},{tenant?.email}
          </p>
          {tenant?.rooms?.length == 0 ? (
            <p className="text-sm text-stone-600">No room assigned</p>
          ) : (
            <ul>
              {roomList.map((data, index) => {
                return (
                  <li className="text-sm text-stone-600" key={index}>
                    {data?.flat},{data?.room}
                  </li>
                );
              })}
            </ul>
          )}
          <p className="text-xs text-stone-500">
            Citizenship Card:{" "}
            {tenant?.citizenshipCardUrl != null ? (
              <button onClick={() => setDisplayCitizenship(!displayCitizenship)}>Uploaded</button>
            ) : (
              "No Uploaded"
            )}
          </p>
        </div>
        {/* right part    */}
        <div>
          <div className="flex gap-3">
            <button
              onClick={() => {
                navigate(`/assign/${tenant.id}`);
              }}
              className={secondaryBtn}
            >
              Assign more rooms
            </button>
            <button className={secondaryBtn}>Deactivate</button>
          </div>
        </div>
      </div>
      {displayCitizenship && (
        <div className="mt-4 overflow-hidden">
          <img src={tenant?.image} className="max-h-[20vh] rounded-lg " />
        </div>
      )}
    </li>
  );
}

export default TenantRow;
