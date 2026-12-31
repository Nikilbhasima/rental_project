import axiosInstance from "../../auth/axiosInstance";
import type { ApiResponse, CreateTenant, CreatedTenant, Tenant, TenantAccount, UpdateTenant } from "../../api/types";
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

// PUT /api/tenants/{id} (multipart, like register). Only sends the edited
// fields + a new citizenship photo when one was picked, so profile details
// the tenant set themselves are not wiped.
export async function updateTenant({
  tenantId,
  payload,
}: {
  tenantId: number;
  payload: UpdateTenant;
}): Promise<TenantAccount> {
  const formData = new FormData();
  formData.append("phone", payload.phone);
  formData.append("email", payload.email);
  formData.append("fullName", payload.fullName);
  if (payload.image) {
    formData.append("image", payload.image);
  }
  const response = await axiosInstance.put<ApiResponse<TenantAccount>>(
    `/api/tenants/${tenantId}`,
    formData,
  );
  return response.data.data;
}

// PATCH /api/tenants/{id}/active { active } — deactivate (false) / reactivate (true). Returns 204.
export async function setTenantActive({
  tenantId,
  active,
}: {
  tenantId: number;
  active: boolean;
}): Promise<void> {
  await axiosInstance.patch(`/api/tenants/${tenantId}/active`, { active });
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
