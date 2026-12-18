
import { useState, type ChangeEvent, type FormEvent } from "react";
import { field, primaryBtn } from "../lib/ui";
import PhotoPicker from "./PhotoPicker";
import { useCreateRoom, useHouseWithFlat } from "../features/houses/houseQueries";
import toast from "react-hot-toast";

interface AddRoom {
    flatId: number | "";
    roomName: string;
    roomPrice: number | "";
    description: string;
}

function AddRoomForm() {

    const [photos, setPhotos] = useState<File[]>([]);

    const [addRoom, setAddRoom] = useState<AddRoom>({
        flatId: "",
        roomName: "",
        roomPrice: "",
        description: ""
    });

    const {data:houseWithFlat=[]}=useHouseWithFlat()

    const createRoomMutation = useCreateRoom();

    // Handle input, select and textarea changes
    const handleChange = (
        e: ChangeEvent<
            HTMLInputElement |
            HTMLSelectElement |
            HTMLTextAreaElement
        >
    ) => {
        const { name, value } = e.target;

        setAddRoom((prev) => ({
            ...prev,
            [name]:
                name === "flatId" || name === "roomPrice"
                    ? value === "" ? "" : Number(value)
                    : value
        }));
    };

    // Handle form submission
    const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();

        if (addRoom.flatId === "") {
            toast.error("Please select a flat first.");
            return;
        }

        // Create FormData only when submitting
        const formData = new FormData();

        formData.append("flatId", String(addRoom.flatId));
        formData.append("roomName", addRoom.roomName);
        formData.append("roomPrice", String(addRoom.roomPrice));
        formData.append("description", addRoom.description);

        // Append selected documents only during submission
        photos.forEach((photo) => {
            formData.append("files", photo);
        });

        createRoomMutation.mutate(formData, {
            // Created room (bare Room, no envelope) isn't displayed here, so
            // toast a fixed string; houses query is invalidated in useCreateRoom.
            onSuccess: () => {
                toast.success("Room added successfully");
                setAddRoom({
                    flatId: "",
                    roomName: "",
                    roomPrice: "",
                    description: ""
                });
                setPhotos([]);
            },
            // error is AxiosError-typed via useCreateRoom's generics; backend
            // validation/conflict messages arrive as error.response.data.message.
            onError: (error) => {
                toast.error(error.response?.data?.message ?? "Could not add room. Please try again.");
            }
        });
    };

    return (
        <div className="p-4 border border-stone-200 rounded-lg">

            <h1 className="text-lg font-bold mb-3">
                Add a Room
            </h1>

            <form
                onSubmit={handleSubmit}
                className="flex flex-col gap-3"
            >

                <div className="grid gap-3 sm:grid-cols-3">

                    {/* Flat selection */}
                    <label className="block text-sm">
                        Flat

                        <select
                            className={field}
                            value={addRoom.flatId}
                            onChange={handleChange}
                            required
                            name="flatId"
                        >
                            <option value="" disabled>
                                Choose a Flat
                            </option>


                            {houseWithFlat.map((data)=>(<optgroup key={data.id} label={data.houseName}>
                                {data.flats.map((flat)=>(<option key={flat.id} value={flat.id}>{flat.flatName}</option>))}
                            </optgroup>))}
                        </select>
                    </label>

                    {/* Room name */}
                    <label className="block text-sm">
                        Room Name

                        <input
                            type="text"
                            className={field}
                            placeholder="Enter room name"
                            required
                            name="roomName"
                            value={addRoom.roomName}
                            onChange={handleChange}
                        />
                    </label>

                    {/* Monthly price */}
                    <label className="block text-sm">
                        Monthly Price (Rs)

                        <input
                            type="number"
                            className={field}
                            placeholder="Enter monthly price"
                            required
                            min="1"
                            name="roomPrice"
                            value={addRoom.roomPrice}
                            onChange={handleChange}
                        />
                    </label>

                </div>

                {/* Room description */}
                <div>
                    <label className="block text-sm">
                        Room Details (optional)

                        <textarea
                            className={field}
                            placeholder="Enter room details"
                            name="description"
                            value={addRoom.description}
                            onChange={handleChange}
                        />
                    </label>
                </div>

                {/* Photos / Documents */}
                <div>
                    <label className="block text-sm">
                        Photos (optional). The first photo is the cover
                        on the room card.

                        <PhotoPicker
                            files={photos}
                            onChange={setPhotos}
                        />
                    </label>
                </div>

                {/* Submit */}
                <div>
                    <button
                        type="submit"
                        className={primaryBtn}
                        disabled={createRoomMutation.isPending}
                    >
                        {createRoomMutation.isPending ? "Adding..." : "Add Room"}
                    </button>
                </div>

            </form>
        </div>
    );
}

export default AddRoomForm;
