import axios from "axios";
import { tokenStore } from "../auth/tokenStore";

const API_URL = "http://localhost:8081/user";

export const registerTenant = async (data: FormData) => {
    const accessToken = tokenStore.getAccessToken();

    const response = await axios.post(
        `${API_URL}/register`,
        data,
        {
            headers: {
                Authorization: `Bearer ${accessToken}`
            }
        }
    );

    return response.data;
};