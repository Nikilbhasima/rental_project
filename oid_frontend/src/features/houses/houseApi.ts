import axios from "axios";
import type { House, CreateHouse } from "./houseTypes";
import { BASE_URL } from "../../lib/config";
import { tokenStore } from "../../auth/tokenStore";

const API_URL = `${BASE_URL}/api/houses`;

export async function fetchHouses(): Promise<House[]> {
  const accessToken = tokenStore.getAccessToken();

  const response = await axios.get<House[]>(API_URL, {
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
    API_URL,
    house,
    {
      headers: {
        Authorization: `Bearer ${accessToken}`,
      },
    }
  );

  console.log(response)

  return response.data;
}