
export type Role = "super_admin" | "owner" | "tenant";


export interface ApiResponse<T> {
  message: string;
  data: T;
}


export interface Session {
  role: Role;
  token: string;
  tenantId?: string;
  displayName: string;
  mustChangePassword: boolean;
}

export interface TenantOutletContext {
  tenantId: string;
  rooms: MyRoom[];
  roomsLoading: boolean;
  roomsError?: string;
  selectedRoom?: MyRoom;
  selectRoom: (tenancyId: string) => void;
  refreshRules: () => Promise<void>;
}

export interface MyRoom {
  tenancyId: number;
  roomId: number;
  roomName: string;
  flatName: string;
  houseName: string;
  houseAddress: string;
  description?: string;
  photos: string[];
  monthlyRent: number;
  startDate: string;
  advancePaid: number;
}

export interface RentReminder {
  id: number;
  tenancyId: number;
  level: "overdue" | "due";
  month: string; // "2026-11"
  dueDate: string; // ISO date
  pending: number;
  roomName: string;
  houseName: string;
}


export interface CreateTenant {
    phone: string;
    username: string;
    email: string;
    image: File | null;
}

// Body of PUT /api/tenants/{id}. Unlike CreateTenant.username (which the create
// form uses for the full name), this carries the full name explicitly; image is
// an optional replacement citizenship photo (null = keep the current one).
export interface UpdateTenant {
    phone: string;
    email: string;
    fullName: string;
    image: File | null;
}

export interface TenantDetail {
    id:number;
    phone: string;
    username: string;
    email: string;
    image: string | null;
    isActive: boolean;
}

// ---- Rental domain (mirrors rental_backend DTOs) ----

export type RoomStatus = "vacant" | "rented";

export interface House {
  id: number;
  name: string;
  address: string;
}

export interface HouseSummary extends House {
  flatCount: number;
  roomCount: number;
  rentedCount: number;
}

export interface HouseDetail extends HouseSummary {}

export interface Flat {
  id: number;
  houseId: number;
  name: string;
}

export interface FlatSummary extends Flat {
  roomCount: number;
  rentedCount: number;
}

export interface FlatOption extends Flat {
  houseName: string;
}

export interface RoomTenant {
  id: number;
  fullName: string;
  phone: string;
  email: string;
  moveInDate: string;
  advancePaid: number;
  citizenshipCardUrl: string | null;
}

export interface Room {
  id: number;
  flatId: number;
  name: string;
  description?: string;
  monthlyRent: number;
  status: RoomStatus;
  photos: string[];
  tenant: RoomTenant | null;
}

export interface RoomOverview extends Room {
  houseId: number;
  houseName: string;
  flatName: string;
}

export interface PriceChange {
  id: number | null;
  roomId: number;
  date: string; // ISO date
  oldPrice: number | null;
  newPrice: number;
}

export interface TenantAccount {
  id: number;
  phone: string;
  email: string;
  username: string;
  fullName: string | null;
  citizenshipCardUrl: string | null;
  image: string | null;
  active: boolean;
  mustChangePassword: boolean;
  dateOfBirth?: string | null;
  address?: string | null;
  occupation?: string | null;
  emergencyName?: string | null;
  emergencyPhone?: string | null;
  citizenshipNumber?: string | null;
}

export interface CreatedTenant {
  tenant: TenantAccount;
  defaultPassword: string;
}

export interface RoomRef {
  id: number;
  houseId: number;
  name: string;
  flatName: string;
  houseName: string;
}

export interface TenantListItem extends TenantAccount {
  rooms: RoomRef[];
}

export interface Tenancy {
  id: number;
  roomId: number;
  tenantId: number;
  tenantName: string;
  phone: string;
  email: string;
  startDate: string;
  endDate: string | null;
}

export type BillType = "electricity" | "water";

export interface Bill {
  amount: number;
  paid: boolean;
  paidAmount?: number; // amount paid so far (equals amount when paid is true)
}

export interface RentRecord {
  amount: number;
  paidAmount: number;
}

export interface Payment {
  id: number;
  tenancyId: number;
  month: string; // "2026-11"
  rent: RentRecord | null;
  electricity: Bill | null;
  water: Bill | null;
}

export interface RoomPaymentRow {
  id: number;
  month: string;
  tenancyId: number;
  tenantName: string;
  tenantPhone: string;
  rent: RentRecord | null;
  electricity: Bill | null;
  water: Bill | null;
}

export type MemberType = "family" | "friend";

export interface Member {
  id: number;
  tenantId: number;
  fullName: string;
  type: MemberType;
  relationship: string | null;
  phone: string | null;
  dateOfBirth: string | null;
  occupation: string | null;
}

export interface MemberInput {
  fullName: string;
  type: MemberType;
  relationship: string;
  phone: string;
  dateOfBirth: string; // "" when not given
  occupation: string;
}

export type ComplaintStatus = "pending" | "in_progress" | "completed";
export type ComplaintCategory = "plumbing" | "electrical" | "water" | "cleaning" | "noise" | "other";

export interface ComplaintUpdate {
  id: number;
  status: ComplaintStatus;
  note: string | null;
  date: string;
}

export interface Complaint {
  id: number;
  tenantId: number;
  tenancyId: number;
  category: ComplaintCategory;
  title: string;
  description: string;
  status: ComplaintStatus;
  createdAt: string;
  updates: ComplaintUpdate[];
}

export interface ComplaintView extends Complaint {
  tenantName: string;
  tenantPhone: string;
  roomName: string;
  flatName: string;
  houseName: string;
}

export interface ComplaintInput {
  tenancyId: number;
  category: ComplaintCategory;
  title: string;
  description: string;
}

export interface OwnerNotification {
  id: string;
  kind: "complaint" | "rent";
  title: string;
  detail: string;
  link: string;
}

export interface MeInfo {
  id: number;
  tenantId: string; // public id (JWT sub)
  username: string;
  email: string;
  fullName: string | null;
  role: string;
  mustChangePassword: boolean;
}


// tenant interface

export interface Tenant{
  id:number;
  phone:string;
  email:string;
  fullName:string;
  citizenshipCardUrl:string;
  image:string;
  active:boolean;
  mustChangePassword:true;
  dateOfBirth:string;
  // GET /api/tenants returns the tenant's current rooms as RoomRef objects
  // ({id, houseId, name, flatName, houseName}), not strings — houseId is what
  // the tenant list's "filter by house" matches on.
  rooms:RoomRef[]
}