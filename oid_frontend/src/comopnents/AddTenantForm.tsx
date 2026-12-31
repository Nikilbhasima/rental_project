
import { useState } from "react";
import type { ChangeEvent, FormEvent } from "react";
import { field } from "../lib/ui";
import { useRegisterTenant } from "../features/tenants/tenantQueries";
import type { CreateTenant } from "../api/types";
import toast from "react-hot-toast";

// Local to the Tenants page (shared lib/ui button styles stay unchanged).
const submitBtn =
  "mt-5 rounded-lg bg-teal-700 px-4 py-2 text-sm font-medium text-white shadow-sm transition hover:bg-teal-800 focus-visible:outline-2 focus-visible:outline-teal-700 disabled:opacity-60";

function AddTenantForm() {

    const [formData, setFormData] = useState<CreateTenant>({
            phone: "",
            username: "",
        email: "",
        image: null
    });

    const handleChange = (e: ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;

        setFormData(prev => ({
            ...prev,
            [name]: value
        }));
    };

    const handleImageChange = (e: ChangeEvent<HTMLInputElement>) => {
        const file = e.target.files?.[0] ?? null;

        setFormData(prev => ({
            ...prev,
            image: file
        }));
    };

    const registerTenantMutation = useRegisterTenant();

    const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();

        // registerTenant (tenantApi) builds the multipart FormData — all
        // fields + citizenship photo in one form — from this state object.
        registerTenantMutation.mutate(formData, {
            onSuccess: (data) => {
                toast.success(`Tenant added successfully. Default password: ${data.defaultPassword}`);
                setFormData({ phone: "", username: "", email: "", image: null });
            },
            onError: (error) => {
                toast.error(error.response?.data?.message ?? "Could not add tenant. Please try again.");
            },
        });
    };

    return (
        <form
            onSubmit={handleSubmit}
            className="rounded-2xl border border-stone-200 bg-white p-6 shadow-sm"
        >
            <h2 className="text-xl font-semibold text-stone-900">
                Create Tenant Account
            </h2>

            <p className="mb-5 mt-1 text-sm text-stone-500">
                Phone and email create the login. Name and citizenship
                card are optional here, and the tenant can add them after
                logging in.
            </p>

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
                        name="username"
                        value={formData.username}
                        onChange={handleChange}
                        placeholder="Enter full name"
                        className={`${field} mt-1`}
                    />
                </label>

                <label className="block text-sm font-medium text-stone-700">
                    Citizenship card photo
                    <input
                        type="file"
                        accept="image/*"
                        onChange={handleImageChange}
                        className={`${field} mt-1 cursor-pointer`}
                    />

                    {formData.image && (
                        <p className="mt-1 text-xs text-stone-500">
                            Selected: {formData.image.name}
                        </p>
                    )}
                </label>

            </div>

            <button
                type="submit"
                disabled={registerTenantMutation.isPending}
                className={submitBtn}
            >
                {registerTenantMutation.isPending ? "Creating..." : "Create Account"}
            </button>
        </form>
    );
}

export default AddTenantForm;
