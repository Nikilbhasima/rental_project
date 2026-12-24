import axiosInstance from "../../auth/axiosInstance";
import type { ApiResponse, CreateTenant, CreatedTenant, Tenant } from "../../api/types";

export async function registerTenant(tenant: CreateTenant): Promise<CreatedTenant> {
  const formData = new FormData();
  formData.append("phone", tenant.phone);
  formData.append("username", tenant.username);
  formData.append("email", tenant.email);
  if (tenant.image) {
    formData.append("image", tenant.image);
  }

  // Backend wraps the response in the { message, data } envelope
  // (@MessageParameter); unwrap to CreatedTenant for callers.
  const response = await axiosInstance.post<ApiResponse<CreatedTenant>>(
    "/user/register-client",
    formData
  );

  return response.data.data;
}


export async function fetchAllTenant(){
    const response=await axiosInstance.get<ApiResponse<Tenant[]>>("/api/tenants")
    return response.data.data;
}
