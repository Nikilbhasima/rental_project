import axios from "axios";
import type { House, CreateHouse, Flat, AddFlat } from "./houseTypes";
import { BASE_URL } from "../../lib/config";
import { tokenStore } from "../../auth/tokenStore";

const HOUSE_BASE_URL = `${BASE_URL}/api/house`;
const FLAT_BASE_URL = `${BASE_URL}/api/flat`;

export async function fetchHouses(): Promise<House[]> {
  const accessToken = tokenStore.getAccessToken();

  const response = await axios.get<House[]>(HOUSE_BASE_URL, {
    headers: {
      Authorization: `Bearer ${accessToken}`,
    },
  });

  return response.data.data;
}

export async function createHouse(
  house: CreateHouse
): Promise<House> {
  const accessToken = tokenStore.getAccessToken();

  const response = await axios.post<House>(
    HOUSE_BASE_URL,
    house,
    {
      headers: {
        Authorization: `Bearer ${accessToken}`,
      },
    }
  );

  return response.data;
}

export async function addFlat(data:AddFlat):Promise<Flat>{
    const accessToken = tokenStore.getAccessToken();

    const payload={
      name:data.name
    }

    const response=await axios.post<Flat>(`${FLAT_BASE_URL}/${data.id}`,payload,{
      headers:{
        Authorization:`Bearer ${accessToken}`
      }
    })

    return response.data;

}

export async function getFlatList(houseId:number):Promise<Flat[]>{

    const accessToken = tokenStore.getAccessToken();

    const response = await axios.get<Flat[]>(`${FLAT_BASE_URL}/house/${houseId}`, {
      headers: {
        Authorization: `Bearer ${accessToken}`
      }
    })

    return response.data.data;

}