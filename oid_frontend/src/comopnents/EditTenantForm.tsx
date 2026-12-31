import { useState, type ChangeEvent, type FormEvent } from "react";
import toast from "react-hot-toast";
import { field } from "../lib/ui";
import { useUpdateTenant } from "../features/tenants/tenantQueries";
import type { Tenant, UpdateTenant } from "../api/types";

// Local to the Tenants page cards (shared lib/ui button styles stay unchanged).
const saveBtn =
  "rounded-lg bg-teal-700 px-4 py-2 text-sm font-medium text-white shadow-sm transition hover:bg-teal-800 focus-visible:outline-2 focus-visible:outline-teal-700 disabled:opacity-60";
const cancelBtn =
  "rounded-lg border border-stone-300 bg-white px-3.5 py-2 text-sm font-medium text-stone-700 shadow-sm transition hover:border-teal-600 hover:text-teal-800 focus-visible:outline-2 focus-visible:outline-teal-700 disabled:opacity-60";

// Inline edit form for one tenant: PUT /api/tenants/{id} (multipart).
// Mirrors AddTenantForm's fields; the citizenship photo is optional — leaving
// it empty keeps the tenant's current photo. Login username does not change.
function EditTenantForm({
  tenant,
  onCancel,
}: {
  tenant: Tenant;
  onCancel: () => void;
}) {
  const [formData, setFormData] = useState<UpdateTenant>({
    phone: tenant.phone || "",
    email: tenant.email || "",
    fullName: tenant.fullName || "",
    image: null,
  });
  const updateTenantMutation = useUpdateTenant();

  const handleChange = (e: ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleImageChange = (e: ChangeEvent<HTMLInputElement>) => {
    setFormData((prev) => ({ ...prev, image: e.target.files?.[0] ?? null }));
  };

  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    updateTenantMutation.mutate(
      { tenantId: tenant.id, payload: formData },
      {
        onSuccess: () => {
          toast.success("Tenant updated successfully");
          onCancel();
        },
        onError: (error) => {
          toast.error(error.response?.data?.message ?? "Could not update tenant. Please try again.");
        },
      },
    );
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="rounded-2xl border border-teal-200 bg-teal-50/40 p-5 shadow-sm"
    >
      <div className="grid gap-4 sm:grid-cols-2">
        <label className="block text-sm font-medium text-stone-700">
          Phone number
          <input
            type="tel"
            name="phone"
            required
            value={formData.phone}
            onChange={handleChange}
            placeholder="Enter phone number"
            className={`${field} mt-1`}
          />
        </label>

        <label className="block text-sm font-medium text-stone-700">
          Email (Gmail)
          <input
            type="email"
            name="email"
            required
            value={formData.email}
            onChange={handleChange}
            placeholder="Enter email address"
            className={`${field} mt-1`}
          />
        </label>

        <label className="block text-sm font-medium text-stone-700">
          Full Name
          <input
            type="text"
            name="fullName"
            value={formData.fullName}
            onChange={handleChange}
            placeholder="Enter full name"
            className={`${field} mt-1`}
          />
        </label>

        <label className="block text-sm font-medium text-stone-700">
          New citizenship card photo
          <input
            type="file"
            accept="image/*"
            onChange={handleImageChange}
            className={`${field} mt-1 cursor-pointer`}
          />
          <span className="mt-1 block text-xs font-normal text-stone-500">
            {formData.image
              ? `Selected: ${formData.image.name}`
              : "Leave empty to keep the current photo."}
          </span>
        </label>
      </div>

      <div className="mt-4 flex gap-3">
        <button
          type="submit"
          disabled={updateTenantMutation.isPending}
          className={saveBtn}
        >
          {updateTenantMutation.isPending ? "Saving..." : "Save Changes"}
        </button>
        <button type="button" className={cancelBtn} onClick={onCancel}>
          Cancel
        </button>
      </div>
    </form>
  );
}

export default EditTenantForm;
