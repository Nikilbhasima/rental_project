
import { useState, type ChangeEvent, type FormEvent } from "react";
import { field, primaryBtn } from "../lib/ui";
import { useAddFlat, useFlats, useHouses } from "../features/houses/houseQueries";
import type { AddFlat } from "../features/houses/houseTypes";
import toast from "react-hot-toast";

function AddFlatForm() {

    const {data:propertyList =[]}=useHouses()

    const addNewFlat=useAddFlat()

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

    return (
        <div className="border border-stone-200 rounded-lg p-5">
            <h1 className="font-semibold text-lg mb-3">Add a flat</h1>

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

            <hr className="border-stone-300 my-3"/>

            <div className="mt-5 pt-4">
              <h1 className="font-semibold text-sm text-lg">Flats in Lake Side House</h1>
              {flatList.length==0?<p className="text-sm text-stone-500">This house has no flats yet.</p>:
              <ul>
                {flatList.map((data,index)=>(
                    <li key={index} className="flex justify-between p-3 text-sm">
                        <span>{data.name}</span> <span className="text-sm text-stone-500">{data.roomCount} room, {data.rentedRoomCount} tenant</span> 
                    </li>))}
              </ul>}
              
            </div>
        </div>
    );
}

export default AddFlatForm;
