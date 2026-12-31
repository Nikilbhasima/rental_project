import type { RoomStatus, RoomTenant } from "../../api/types";

export interface House {
  id: number;
  name: string;
  address: string;
  flatCount: number;
  roomCount: number;
  rentedRoomCount: number;
}

export interface CreateHouse {
  name: string;
  address: string;
}

export interface AddFlat {
  // Selected house id; null until the user picks a house in the dropdown.
  id: number | null;
  name: string;
}

// What POST /api/house actually returns (backend HouseResponse, envelope unwrapped in houseApi).
export interface CreatedHouse {
  id: number;
  name: string;
  address: string;
}

// What POST /api/flat/{houseId} actually returns (backend FlatResponse, envelope unwrapped in houseApi).
// Note: different shape from Flat below, which is the list/summary shape from GET endpoints.
export interface CreatedFlat {
  id: number;
  houseId: number;
  name: string;
}

export interface Flat {
  id: number;
  name: string;
  roomCount: number;
  rentedRoomCount: number;
}

// One flat inside HouseWithFlat — matches backend GET /api/house/with-flats
// exactly. Deliberately NOT AddFlat: these flats always have a real id.
export interface FlatRef {
  id: number;
  flatName: string;
}

export interface HouseWithFlat {
  id: number;
  houseName: string;
  flats: FlatRef[];
}

export interface AssignTenant {
  id: number;
  houseId: number;
  name: string;
  rooms: RoomList[] | [];
}

export interface RoomList {
  id: number;
  flatId: number;
  name: string;
  description: string | null;
  monthlyRent: number;
  status: RoomStatus;
  photos: string[];
  tenant: RoomTenant | null;
}

// Body of POST /api/tenants/{id}/assign-rooms. The backend field is `items`
// (AssignRoomsRequest) — sending `roomList` made it fail validation with
// "items: Select at least one room." even when rooms were ticked.
export interface AddTenant {
  startDate: string;
  items: TenantRoom[];
}

export interface TenantRoom {
  roomId: number;
  advancePaid: number;
}


export interface PriceHistory{
  id:number;
  roomId:number;
  date:string;
  oldPrice:number;
  newPrice:number;
}

export interface PastTenant{
  id:number;
  roomId:number;
  tenantId:number;
  tenantName:string;
  phone:string;
  email:string;
  startDate:string;
  endDate:string | null;
}