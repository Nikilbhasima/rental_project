import axiosInstance from "../../auth/axiosInstance";
import type { ApiResponse, CreateTenant, CreatedTenant, Tenant } from "../../api/types";
import type { AddTenant } from "../houses/houseTypes";

export async function registerTenant(tenant: CreateTenant): Promise<CreatedTenant> {
  const formData = new FormData();
  formData.append("phone", tenant.phone);
  formData.append("username", tenant.username);
  formData.append("email", tenant.email);
  if (tenant.image) {
    formData.append("image", tenant.image);
  }

  const response = await axiosInstance.post<ApiResponse<CreatedTenant>>(
    "/user/register-client",
    formData,
  );

  return response.data.data;
}

export async function fetchAllTenant() {
  const response = await axiosInstance.get<ApiResponse<Tenant[]>>("/api/tenants");
  return response.data.data;
}

export async function useAssignRoom({
  tenantId,
  payload,
}: {
  tenantId: number;
  payload: AddTenant;
}) {
  // Backend wraps AssignRoomsResponse in the envelope: data is { assigned }, not a bare number.
  const response = await axiosInstance.post<ApiResponse<{ assigned: number }>>(
    `/api/tenants/${tenantId}/assign-rooms`,
    payload,
  );
  return response?.data?.data;
}
