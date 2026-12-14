
export type Role = "super_admin" | "owner" | "tenant";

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
  tenancyId: string;
  roomId: string;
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
  id: string;
  tenancyId: string;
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

export interface TenantDetail {
    id:number;
    phone: string;
    username: string;
    email: string;
    image: File | null;
    isActive: boolean;
}

export interface HouseDetail{
    id:number;
}