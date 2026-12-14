
import { useState, type ChangeEvent, type FormEvent } from "react";
import { field, primaryBtn } from "../lib/ui";

interface HouseDetail {
    id: number;
    flatName: string;
    noOfRoom: number;
    noOfTenant: number;
}

const flatDetailData: HouseDetail[] = [
    {
        id: 1,
        flatName: "Green House",
        noOfRoom: 2,
        noOfTenant: 1
    },
    {
        id: 2,
        flatName: "Lake Side House",
        noOfRoom: 3,
        noOfTenant: 2
    }
];

interface AddFlat {
    houseId: number;
    flatName: string;
}


function AddFlatForm() {
    const [addFlat, setAddFlat] = useState<AddFlat>({
        houseId: 1,
        flatName: ""
    });

    const handleChange = (
        e: ChangeEvent<HTMLInputElement | HTMLSelectElement>
    ) => {
        const { name, value } = e.target;

        setAddFlat((prev) => ({
            ...prev,
            [name]: name === "houseId" ? Number(value) : value
        }));
    };

    const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();

        console.log("Flat details:", addFlat);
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
                        value={addFlat.houseId}
                        name="houseId"
                        onChange={handleChange}
                    >
                        {flatDetailData.map((data) => (
                            <option key={data.id} value={data.id}>
                                {data.flatName}
                            </option>
                        ))}
                    </select>
                </label>

                <label className="block w-60 text-sm">
                    Flat Name
                    <input
                        type="text"
                        className={field}
                        value={addFlat.flatName}
                        name="flatName"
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
              {flatDetailData.length==0?<p className="text-sm text-stone-500">This house has no flats yet.</p>:
              <ul>
                {flatDetailData.map((data,index)=>(<li key={index} className="flex justify-between p-3 text-sm"><span>{data.flatName}</span> <span className="text-sm text-stone-500">{data.noOfRoom} room, {data.noOfTenant} tenant</span> </li>))}
              </ul>}
              
            </div>
        </div>
    );
}

export default AddFlatForm;
