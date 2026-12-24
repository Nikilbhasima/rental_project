
import axiosInstance from "../auth/axiosInstance";
import type { CreateTenant } from "./types";


export async function registerTenant(tenant: CreateTenant) {
    const formData = new FormData();
    formData.append("phone", tenant.phone);
    formData.append("username", tenant.username);
    formData.append("email", tenant.email);
    if (tenant.image) {
        formData.append("image", tenant.image);
    }

    const response = await axiosInstance.post(
        "/user/register-client",
        formData
    );

    return response.data;
}
