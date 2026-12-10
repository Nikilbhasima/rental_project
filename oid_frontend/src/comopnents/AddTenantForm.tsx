import { field, primaryBtn } from "../lib/ui"

export interface CreateTenant {
    phone: string;
    username: string;
    email: string;
    image: File;
}

function AddTenantForm() {
  return (
    <form className="rounded-lg border border-stone-200 bg-white p-5">
        <h2 className="mb-1 text-lg font-medium">Create Tenant Account</h2>
        <p className="mb-3 text-sm text-stone-600">Phone and email create the login. Name and citizenship card are optional here, and the tenant can add them after logging in.</p>
        <div className="grid gap-3 sm:grid-cols-2">
            <label className="block text-sm">
                Phone number
                <input type="text" required  className={field}/>
            </label>
             <label className="block text-sm">
                Email (Gmail)
                <input type="text" className={field} />
            </label>
             <label className="block text-sm">
                Full Name
                <input type="text" className={field}/>
            </label>
             <label className="block text-sm">
                Citizenship card photo
                <input type="text" className={field}/>
            </label>
        </div>
        <button type="submit"  className={`${primaryBtn} mt-4`}>Create Account </button>
    </form>
  )
}

export default AddTenantForm