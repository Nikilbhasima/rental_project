
import { useState, type ChangeEvent, type FormEvent } from "react";
import { field, primaryBtn } from "../lib/ui";
import PhotoPicker from "./PhotoPicker";

interface HouseDetail {
    id: number;
    houseName: string;
    flats: FlatDetail[];
}

interface FlatDetail {
    id: number;
    flatName: string;
}

const houseDetailData: HouseDetail[] = [
    {
        id: 1,
        houseName: "Green House",
        flats: [
            { id: 1, flatName: "Flat 1" },
            { id: 2, flatName: "Flat 2" }
        ]
    },
    {
        id: 2,
        houseName: "Lake Side View",
        flats: [
            { id: 3, flatName: "Flat 1" },
            { id: 4, flatName: "Flat 2" },
            { id: 5, flatName: "Flat 3" }
        ]
    }
];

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

                            {houseDetailData.map((house) => (
                                <optgroup
                                    key={house.id}
                                    label={house.houseName}
                                >
                                    {house.flats.map((flat) => (
                                        <option
                                            key={flat.id}
                                            value={flat.id}
                                        >
                                            {flat.flatName}
                                        </option>
                                    ))}
                                </optgroup>
                            ))}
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
                    >
                        Add Room
                    </button>
                </div>

            </form>
        </div>
    );
}

export default AddRoomForm;
