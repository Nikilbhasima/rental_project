
import { useState, type ChangeEvent, type FormEvent } from "react";
import { card, field, primaryBtn, secondaryBtn, sectionTitle } from "../lib/ui";
import { useAddFlat, useFlats, useHouses } from "../features/houses/houseQueries";
import EditFlatForm from "./EditFlatForm";
import type { AddFlat } from "../features/houses/houseTypes";
import toast from "react-hot-toast";

function AddFlatForm() {

    const {data:propertyList =[]}=useHouses()

    const addNewFlat=useAddFlat()

    const [editingId, setEditingId] = useState<number | null>(null);

    const [addFlat, setAddFlat] = useState<AddFlat>({
        id: null,
        name: ""
    });

    const {data:flatList=[]}=useFlats(addFlat.id)

    const handleChange = (
        e: ChangeEvent<HTMLInputElement | HTMLSelectElement>
    ) => {
        const { name, value } = e.target;

        if (name === "id") {
            setAddFlat((prev) => ({ ...prev, id: value === "" ? null : Number(value) }));
        } else {
            setAddFlat((prev) => ({ ...prev, name: value }));
        }
    };

    const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();

        if (addFlat.id === null) {
            toast.error("Please select a house first.");
            return;
        }

        addNewFlat.mutate(addFlat,{
            // response is CreatedFlat (envelope unwrapped in houseApi), so the
            // backend's message isn't available here — toast a fixed string.
            onSuccess: () => {
                toast.success("Flat added successfully");
                setAddFlat({
                    id: null,
                    name: ""
                })
            },
            // error is typed AxiosError<{message:string}> via useAddFlat's
            // generics; ?? covers network/refresh failures with no response.
            onError: (error) => {
                toast.error(error.response?.data?.message ?? "Could not add flat. Please try again.");
            }
        })
    };

    const selectedHouseName = propertyList.find((house) => house.id === addFlat.id)?.name

    return (
        <div className={`${card} p-6`}>
            <h2 className={`${sectionTitle} mb-4`}>Add a flat</h2>

            <form
                onSubmit={handleSubmit}
                className="flex flex-wrap gap-3 items-end"
            >
                <label className="block w-60 text-sm">
                    House
                    <select
                        className={field}
                        value={addFlat.id ?? ""}
                        name="id"
                        onChange={handleChange}
                    >
                        <option value="">Select Room</option>
                        {propertyList?.map((data) => (
                            <option key={data.id} value={data.id}>
                                {data.name}
                            </option>
                        ))}
                    </select>
                </label>

                <label className="block w-60 text-sm">
                    Flat Name
                    <input
                        type="text"
                        className={field}
                        value={addFlat.name}
                        name="name"
                        onChange={handleChange}
                    />
                </label>

                <button type="submit" className={primaryBtn}>
                    Add Flat
                </button>
            </form>

            <hr className="border-stone-200 my-5"/>

            <div>
              <h2 className="text-lg font-semibold text-stone-900">{selectedHouseName ? `Flats in ${selectedHouseName}` : "Flats"}</h2>
              {flatList.length==0?<p className="mt-2 text-sm text-stone-500">{addFlat.id === null ? "Select a house above to see its flats." : "This house has no flats yet."}</p>:
              <ul className="mt-3 space-y-2">
                {flatList.map((data)=>(
                    <li key={data.id} className="text-sm">
                        {editingId === data.id ? (
                            <div className="rounded-xl border border-teal-200 bg-teal-50/40 p-4">
                                <EditFlatForm flat={data} onCancel={() => setEditingId(null)} />
                            </div>
                        ) : (
                            <div className="flex justify-between items-center gap-x-4 rounded-xl border border-stone-200 bg-stone-50/60 px-4 py-3">
                                <span className="font-medium text-stone-900">{data.name}</span>
                                <span className="flex items-center gap-3">
                                    <span className="text-sm text-stone-500">{data.roomCount} rooms, {data.rentedRoomCount} rented</span>
                                    <button type="button" className={secondaryBtn} onClick={() => setEditingId(data.id)}>Edit</button>
                                </span>
                            </div>
                        )}
                    </li>))}
              </ul>}

            </div>
        </div>
    );
}

export default AddFlatForm;
