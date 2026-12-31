import { useState, type ChangeEvent, type FormEvent } from "react";
import toast from "react-hot-toast";
import { field, primaryBtn, secondaryBtn } from "../lib/ui";
import PhotoPicker from "./PhotoPicker";
import { useUpdateRoom } from "../features/houses/houseQueries";
import type { RoomList } from "../features/houses/houseTypes";

// Inline edit form for one room: PUT /api/room/{roomId} (multipart).
// A changed monthly price is recorded in Price history exactly like the
// room modal's "Change Price" (future months, plus this month if unpaid).
// Photos: picking new ones replaces all existing photos; picking none
// keeps the current photos.
function EditRoomForm({
  room,
  onCancel,
}: {
  room: Pick<RoomList, "id" | "name" | "description" | "monthlyRent">;
  onCancel: () => void;
}) {
  const [formData, setFormData] = useState({
    roomName: room.name,
    roomPrice: room.monthlyRent as number | "",
    description: room.description ?? "",
  });
  const [photos, setPhotos] = useState<File[]>([]);
  const updateRoomMutation = useUpdateRoom();

  const handleChange = (
    e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>,
  ) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: name === "roomPrice" ? (value === "" ? "" : Number(value)) : value,
    }));
  };

  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    updateRoomMutation.mutate(
      {
        roomId: room.id,
        payload: {
          name: formData.roomName,
          monthlyRent: Number(formData.roomPrice),
          description: formData.description,
          photos,
        },
      },
      {
        onSuccess: () => {
          toast.success("Room updated successfully");
          onCancel();
        },
        onError: (error) => {
          toast.error(error.response?.data?.message ?? "Could not update room. Please try again.");
        },
      },
    );
  };

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-3">
      <div className="grid gap-3 sm:grid-cols-2">
        <label className="block text-sm">
          Room Name
          <input
            type="text"
            className={`${field} mt-1`}
            placeholder="Enter room name"
            required
            name="roomName"
            value={formData.roomName}
            onChange={handleChange}
          />
        </label>

        <label className="block text-sm">
          Monthly Price (Rs)
          <input
            type="number"
            className={`${field} mt-1`}
            placeholder="Enter monthly price"
            required
            min="1"
            name="roomPrice"
            value={formData.roomPrice}
            onChange={handleChange}
          />
        </label>
      </div>

      <label className="block text-sm">
        Room Details (optional)
        <textarea
          className={`${field} mt-1`}
          placeholder="Enter room details"
          name="description"
          value={formData.description}
          onChange={handleChange}
        />
      </label>

      <div>
        <p className="block text-sm">
          Photos (optional). Leave empty to keep the current photos; new
          photos replace all existing ones, the first is the cover.
        </p>
        <PhotoPicker files={photos} onChange={setPhotos} />
      </div>

      <p className="text-xs text-stone-500">
        Changing the price records it in Price history and applies like
        “Change Price”: future months, and this month if nothing is paid on it yet.
      </p>

      <div className="flex gap-3">
        <button
          type="submit"
          className={primaryBtn}
          disabled={updateRoomMutation.isPending}
        >
          {updateRoomMutation.isPending ? "Saving..." : "Save Changes"}
        </button>
        <button type="button" className={secondaryBtn} onClick={onCancel}>
          Cancel
        </button>
      </div>
    </form>
  );
}

export default EditRoomForm;
