import type {
  House,
  CreateHouse,
  Flat,
  AddFlat,
  HouseWithFlat,
  CreatedHouse,
  CreatedFlat,
  RoomList,
  AssignTenant,
  PriceHistory,
  PastTenant,
  UpdateHouse,
  UpdateFlat,
  UpdateRoom,
} from "./houseTypes";
import { BASE_URL } from "../../lib/config";
import type { ApiResponse, Room } from "../../api/types";
import axiosInstance from "../../auth/axiosInstance";

const HOUSE_BASE_URL = `${BASE_URL}/api/house`;
const FLAT_BASE_URL = `${BASE_URL}/api/flat`;
const ROOM_BASE_URL = `${BASE_URL}/api/room`;

export async function fetchHouses(): Promise<House[]> {
  const response = await axiosInstance.get<ApiResponse<House[]>>(HOUSE_BASE_URL);

  return response?.data?.data;
}

export async function createHouse(house: CreateHouse): Promise<CreatedHouse> {
  const response = await axiosInstance.post<ApiResponse<CreatedHouse>>(HOUSE_BASE_URL, house);

  return response?.data?.data;
}

// PUT /api/house/{id} — backend wraps the updated house in { message, data }.
export async function updateHouse(house: UpdateHouse): Promise<CreatedHouse> {
  const { id, ...payload } = house;
  const response = await axiosInstance.put<ApiResponse<CreatedHouse>>(
    `${HOUSE_BASE_URL}/${id}`,
    payload,
  );
  return response?.data?.data;
}

export async function addFlat(data: AddFlat): Promise<CreatedFlat> {
  const payload = {
    name: data.name,
  };

  // Same envelope unwrapping as createHouse: backend returns { message, data: CreatedFlat }.
  const response = await axiosInstance.post<ApiResponse<CreatedFlat>>(
    `${FLAT_BASE_URL}/${data.id}`,
    payload,
  );

  return response?.data?.data;
}

export async function getFlatList(houseId: number): Promise<Flat[]> {
  const response = await axiosInstance.get<ApiResponse<Flat[]>>(
    `${FLAT_BASE_URL}/house/${houseId}`,
  );

  return response?.data?.data;
}

export async function createRoom(form: FormData): Promise<Room> {
  // Backend wraps the response in the { message, data } envelope
  // (@MessageParameter); unwrap to Room for callers.
  const response = await axiosInstance.post<ApiResponse<Room>>(ROOM_BASE_URL, form);

  return response?.data?.data;
}

export async function getHouseWithFlat(): Promise<HouseWithFlat[]> {
  // Backend route is /api/house/with-flats (house controller), not under /api/flat.
  const response = await axiosInstance.get<ApiResponse<HouseWithFlat[]>>(
    `${HOUSE_BASE_URL}/with-flats`,
  );

  return response?.data?.data;
}

export async function addRoom(): Promise<void> {
  await axiosInstance.get<ApiResponse<HouseWithFlat[]>>(`${ROOM_BASE_URL}/with-flats`);
}

// PUT /api/flat/{flatId} — backend wraps the updated flat in { message, data }.
export async function updateFlat(flat: UpdateFlat): Promise<CreatedFlat> {
  const { id, ...payload } = flat;
  const response = await axiosInstance.put<ApiResponse<CreatedFlat>>(
    `${FLAT_BASE_URL}/${id}`,
    payload,
  );
  return response?.data?.data;
}

// PUT /api/room/{roomId} (multipart, same fields as createRoom). Photos are
// only appended when the user picked new ones — sending none keeps the
// room's current photos on the backend.
export async function updateRoom({
  roomId,
  payload,
}: {
  roomId: number;
  payload: UpdateRoom;
}): Promise<Room> {
  const formData = new FormData();
  formData.append("roomName", payload.name);
  formData.append("roomPrice", String(payload.monthlyRent));
  formData.append("description", payload.description);
  payload.photos.forEach((photo) => formData.append("files", photo));

  const response = await axiosInstance.put<ApiResponse<Room>>(
    `${ROOM_BASE_URL}/${roomId}`,
    formData,
  );
  return response?.data?.data;
}

export async function fetchRoomList(flatId: number): Promise<RoomList[]> {
  const response = await axiosInstance.get<ApiResponse<RoomList[]>>(
    `${ROOM_BASE_URL}/flat/${flatId}`,
  );

  return response?.data?.data;
}

export async function fetchUnassignedRoom(houseId: number): Promise<AssignTenant[]> {
  const response = await axiosInstance.get<ApiResponse<AssignTenant[]>>(
    `${HOUSE_BASE_URL}/${houseId}/flats-with-rooms`,
  );
  const flats = response?.data?.data ?? [];
  // flats-with-rooms returns every room; the assign page can only tick vacant
  // ones (the backend rejects rented rooms with 409), so filter here.
  return flats.map((flat) => ({
    ...flat,
    rooms: flat.rooms.filter((room) => room.status === "vacant"),
  }));
}

export async function fetchRoomDetailById(roomId:number): Promise<Room>{
  const response =await axiosInstance.get<ApiResponse<Room>>(
    `${ROOM_BASE_URL}/${roomId}`,
  );
  return response?.data?.data;
}

export async function updateRoomPrice({
  rentPrice,
  roomId,
}: {
  rentPrice: number;
  roomId: number;
}): Promise<void> {
  const payload = {
    price: rentPrice,
  };
  await axiosInstance.put(
    `${ROOM_BASE_URL}/${roomId}/price`,
    payload
  );
}

export async function fetchPriceHistory(roomId:number):Promise<PriceHistory[]>{
    const response =await axiosInstance.get<ApiResponse<PriceHistory[]>>(
    `${ROOM_BASE_URL}/${roomId}/price-history`,
  );
  return response?.data?.data;
}

export async function fetchPastTenant(roomId:number):Promise<PastTenant[]>{
    const response =await axiosInstance.get<ApiResponse<PastTenant[]>>(
    `${ROOM_BASE_URL}/${roomId}/tenancies`,
  );
  return response?.data?.data;
}