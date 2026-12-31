import { useState, type ChangeEvent, type FormEvent } from "react";
import toast from "react-hot-toast";
import { field, primaryBtn, secondaryBtn } from "../lib/ui";
import { useUpdateHouse } from "../features/houses/houseQueries";
import type { House } from "../features/houses/houseTypes";

// Inline edit form for one house (property): PUT /api/house/{id}.
// Rendered in place of the house row while editing; onSaved/onCancel close it.
function EditHouseForm({
  house,
  onCancel,
}: {
  house: Pick<House, "id" | "name" | "address">;
  onCancel: () => void;
}) {
  const [formData, setFormData] = useState({ name: house.name, address: house.address });
  const updateHouseMutation = useUpdateHouse();

  const handleChange = (e: ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    updateHouseMutation.mutate(
      { id: house.id, name: formData.name, address: formData.address },
      {
        onSuccess: () => {
          toast.success("House updated successfully");
          onCancel();
        },
        onError: (error) => {
          toast.error(error.response?.data?.message ?? "Could not update house. Please try again.");
        },
      },
    );
  };

  return (
    <form onSubmit={handleSubmit}>
      <div className="flex flex-wrap items-end gap-3">
        <div>
          <label>House Name</label>
          <input
            type="text"
            name="name"
            required
            className={field}
            value={formData.name}
            onChange={handleChange}
          />
        </div>
        <div>
          <label>Address</label>
          <input
            type="text"
            name="address"
            required
            className={field}
            value={formData.address}
            onChange={handleChange}
          />
        </div>
        <button
          type="submit"
          className={primaryBtn}
          disabled={updateHouseMutation.isPending}
        >
          {updateHouseMutation.isPending ? "Saving..." : "Save Changes"}
        </button>
        <button type="button" className={secondaryBtn} onClick={onCancel}>
          Cancel
        </button>
      </div>
    </form>
  );
}

export default EditHouseForm;
