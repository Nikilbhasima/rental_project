import type { House, CreateHouse, Flat, AddFlat, HouseWithFlat, CreatedHouse, CreatedFlat } from "./houseTypes";
import { BASE_URL } from "../../lib/config";
import type { ApiResponse, Room } from "../../api/types";
import axiosInstance from "../../auth/axiosInstance";

const HOUSE_BASE_URL = `${BASE_URL}/api/house`;
const FLAT_BASE_URL = `${BASE_URL}/api/flat`;
const ROOM_BASE_URL = `${BASE_URL}/api/room`;


// NOTE: use axiosInstance (not bare axios) so every call attaches the access
// token and, on a 401 from an expired token, transparently refreshes it via
// the refresh-token cookie and retries the request once. Manual
// Authorization headers here previously bypassed that refresh path, so the
// features died 5 minutes after login until a hard page reload.

export async function fetchHouses(): Promise<House[]> {
  const response = await axiosInstance.get<ApiResponse<House[]>>(HOUSE_BASE_URL);

  return response?.data?.data;
}

export async function createHouse(
  house: CreateHouse
): Promise<CreatedHouse> {
  // Backend wraps this response as { message, data: CreatedHouse } — unwrap
  // here (like the GETs below) so callers receive the plain entity. The
  // envelope's message is not returned, so components toast a fixed string.
  const response = await axiosInstance.post<ApiResponse<CreatedHouse>>(
    HOUSE_BASE_URL,
    house
  );

  return response?.data?.data;
}

export async function addFlat(data:AddFlat):Promise<CreatedFlat>{

    const payload={
      name:data.name
    }

    // Same envelope unwrapping as createHouse: backend returns { message, data: CreatedFlat }.
    const response=await axiosInstance.post<ApiResponse<CreatedFlat>>(`${FLAT_BASE_URL}/${data.id}`,payload)

    return response?.data?.data;

}

export async function getFlatList(houseId:number):Promise<Flat[]>{

    const response = await axiosInstance.get<ApiResponse<Flat[]>>(`${FLAT_BASE_URL}/house/${houseId}`)

    return response?.data?.data;

}

// POST /api/room (multipart FormData built by AddRoomForm: flatId, roomName,
// roomPrice, description, files...). Unlike house/flat creates this endpoint
// has no {message, data} envelope — it returns the bare Room with 201.
// No explicit Content-Type header (and none on axiosInstance defaults):
// the browser must set multipart/form-data + boundary itself for FormData.
export async function createRoom(form: FormData): Promise<Room> {
  const response = await axiosInstance.post<Room>(ROOM_BASE_URL, form);

  return response?.data;
}

export async function getHouseWithFlat():Promise<HouseWithFlat[]>{

    // Backend route is /api/house/with-flats (house controller), not under /api/flat.
    const response = await axiosInstance.get<ApiResponse<HouseWithFlat[]>>(`${HOUSE_BASE_URL}/with-flats`)

    return response?.data?.data;

}


export async function addRoom():Promise<void>{
      const response = await axiosInstance.get<ApiResponse<HouseWithFlat[]>>(`${ROOM_BASE_URL}/with-flats`)
      response?.data?.data;

}