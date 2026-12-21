
import axiosInstance from "../auth/axiosInstance";
import type { CreateTenant } from "../comopnents/AddTenantForm";


export async function registerTenant(tenant: CreateTenant) {
    const formData = new FormData();

    // Send user details as a JSON part
    const userRequestDto = {
        phone: tenant.phone,
        username: tenant.username,
        email: tenant.email
    };

    formData.append(
        "userRequestDto",
        new Blob(
            [JSON.stringify(userRequestDto)],
            { type: "application/json" }
        )
    );

    // Send image as a separate file part
    if (tenant.image) {
        formData.append("image", tenant.image);
    }

    const response = await axiosInstance.post(
        "/user/register-client",
        formData
    );

    return response.data;
}
