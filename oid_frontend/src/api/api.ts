import axiosInstance from "../auth/axiosInstance";
import { http } from "./http";
import type {
  BillType, ComplaintInput, ComplaintStatus, ComplaintView, CreatedTenant, Flat, FlatOption,
  FlatSummary, House, HouseSummary, MeInfo, Member, MemberInput, MyRoom, OwnerNotification,
  Payment, PriceChange, RentReminder, Room, RoomOverview, RoomPaymentRow, TenantAccount,
  TenantListItem, Tenancy,
} from "./types";

/**
 * Rental API client. All calls go through `http` (baseURL "/api", proxied by Vite to
 * http://localhost:8081) with the OIDC access token attached and refreshed on 401.
 * Ids are numbers, money is whole rupees — matching rental_backend.
 */
const data = <T>(p: Promise<{ data: T }>) => p.then((r) => r.data);

// ---- Legacy tenant registration (POST /user/register on the auth server port) ----

export const registerTenant = async (form: FormData): Promise<CreatedTenant> => {
  const response = await axiosInstance.post("/user/register", form);
  return response.data;
};

// ---- Houses / flats / rooms (owner) ----

export const getHouses = () => data<HouseSummary[]>(http.get("/houses"));
export const getHouse = (houseId: number) => data<House>(http.get(`/houses/${houseId}`));
export const addHouse = (input: { name: string; address: string }) =>
  data<House>(http.post("/houses", input));

export const getFlats = (houseId: number) => data<FlatSummary[]>(http.get(`/houses/${houseId}/flats`));
export const getFlat = (flatId: number) => data<Flat>(http.get(`/flats/${flatId}`));
export const getFlatOptions = () => data<FlatOption[]>(http.get("/flats/options"));
export const addFlat = (houseId: number, input: { name: string }) =>
  data<Flat>(http.post(`/houses/${houseId}/flats`, input));

export const getRooms = (flatId: number) => data<Room[]>(http.get(`/flats/${flatId}/rooms`));
export const getRoomsOverview = () => data<RoomOverview[]>(http.get("/rooms"));
export const getRoom = (roomId: number) => data<Room>(http.get(`/rooms/${roomId}`));
export const addRoom = (form: FormData) => data<Room>(http.post("/rooms", form));

export const updateRoomPrice = async (roomId: number, amount: number) => {
  await http.put(`/rooms/${roomId}/price`, { amount });
};
export const updateRoomPrices = (roomIds: number[], amount: number) =>
  data<{ changed: number; unchanged: number }>(http.post("/rooms/prices", { roomIds, amount }));
export const getPriceHistory = (roomId: number) =>
  data<PriceChange[]>(http.get(`/rooms/${roomId}/price-history`));

export const getTenancies = (roomId: number) => data<Tenancy[]>(http.get(`/rooms/${roomId}/tenancies`));
export const getRoomPaymentHistory = (roomId: number) =>
  data<RoomPaymentRow[]>(http.get(`/rooms/${roomId}/payment-history`));

// ---- Tenants (owner) ----

export const createTenant = (form: FormData) => data<CreatedTenant>(http.post("/tenants", form));
export const getTenants = () => data<TenantListItem[]>(http.get("/tenants"));
export const getTenant = (tenantId: number) => data<TenantAccount>(http.get(`/tenants/${tenantId}`));
export const setTenantActive = async (tenantId: number, active: boolean) => {
  await http.patch(`/tenants/${tenantId}/active`, { active });
};
export const assignRooms = (tenantId: number, startDate: string, items: { roomId: number; advancePaid: number }[]) =>
  data<{ assigned: number }>(http.post(`/tenants/${tenantId}/assign-rooms`, { startDate, items }));
export const endTenancy = (tenancyId: number, endDate?: string) =>
  data<Tenancy>(http.patch(`/tenants/tenancies/${tenancyId}/end`, { endDate: endDate ?? null }));

// ---- Payments & bills (owner) ----

export const getPayments = (tenancyId: number) =>
  data<Payment[]>(http.get(`/tenancies/${tenancyId}/payments`));
export const addBill = async (tenancyId: number, month: string, type: BillType, amount: number, paid: boolean) => {
  await http.post(`/tenancies/${tenancyId}/bills`, { month, type, amount, paid });
};
export const updateBill = (paymentId: number, type: BillType, changes: { amount?: number; paid?: boolean }) =>
  data<Payment>(http.patch(`/payments/${paymentId}/bills/${type}`, changes));
export const recordRentPayment = async (tenancyId: number, month: string, amount: number) => {
  await http.post(`/tenancies/${tenancyId}/rent-payments`, { month, amount });
};

// ---- Complaints ----

export const getMyComplaints = () => data<ComplaintView[]>(http.get("/complaints"));
export const getAllComplaints = () => data<ComplaintView[]>(http.get("/complaints"));
export const addComplaint = (input: ComplaintInput) => data<ComplaintView>(http.post("/complaints", input));
export const updateComplaintStatus = async (complaintId: number, status: ComplaintStatus, note: string) => {
  await http.patch(`/complaints/${complaintId}/status`, { status, note });
};

// ---- Owner notifications ----

export const getOwnerNotifications = () => data<OwnerNotification[]>(http.get("/owner/notifications"));

// ---- Tenant portal (/api/me) ----

export const getMe = () => data<MeInfo>(http.get("/me"));
export const getMyRooms = () => data<MyRoom[]>(http.get("/me/rooms"));
export const getMyPayments = (tenancyId: number) => data<Payment[]>(http.get("/me/payments", { params: { tenancyId } }));
export const getMyPriceHistory = (tenancyId: number) =>
  data<PriceChange[]>(http.get("/me/price-history", { params: { tenancyId } }));
export const getMyReminders = () => data<RentReminder[]>(http.get("/me/reminders"));
export const getMyProfile = () => data<TenantAccount>(http.get("/me/profile"));
export const updateMyProfile = (form: FormData) => data<TenantAccount>(http.put("/me/profile", form));
export const changePassword = async (currentPassword: string, newPassword: string) => {
  await http.post("/me/change-password", { currentPassword, newPassword });
};

// ---- Members (tenant) ----

export const getMyMembers = () => data<Member[]>(http.get("/me/members"));
export const addMember = (input: MemberInput) => data<Member>(http.post("/me/members", input));
export const updateMember = (memberId: number, input: MemberInput) =>
  data<Member>(http.put(`/me/members/${memberId}`, input));
export const removeMember = async (memberId: number) => {
  await http.delete(`/me/members/${memberId}`);
};
