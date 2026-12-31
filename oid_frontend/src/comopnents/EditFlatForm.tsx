import { useState, type FormEvent } from "react";
import toast from "react-hot-toast";
import { field, primaryBtn, secondaryBtn } from "../lib/ui";
import { useUpdateFlat } from "../features/houses/houseQueries";
import type { Flat } from "../features/houses/houseTypes";

// Inline edit form for one flat: PUT /api/flat/{flatId}.
// Rendered in place of the flat row while editing; onCancel closes it
// (also called after a successful save).
function EditFlatForm({
  flat,
  onCancel,
}: {
  flat: Pick<Flat, "id" | "name">;
  onCancel: () => void;
}) {
  const [name, setName] = useState(flat.name);
  const updateFlatMutation = useUpdateFlat();

  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    updateFlatMutation.mutate(
      { id: flat.id, name },
      {
        onSuccess: () => {
          toast.success("Flat updated successfully");
          onCancel();
        },
        onError: (error) => {
          toast.error(error.response?.data?.message ?? "Could not update flat. Please try again.");
        },
      },
    );
  };

  return (
    <form onSubmit={handleSubmit} className="flex flex-wrap items-end gap-3">
      <label className="block text-sm">
        Flat Name
        <input
          type="text"
          name="name"
          required
          className={field}
          value={name}
          onChange={(e) => setName(e.target.value)}
        />
      </label>
      <button type="submit" className={primaryBtn} disabled={updateFlatMutation.isPending}>
        {updateFlatMutation.isPending ? "Saving..." : "Save Changes"}
      </button>
      <button type="button" className={secondaryBtn} onClick={onCancel}>
        Cancel
      </button>
    </form>
  );
}

export default EditFlatForm;
